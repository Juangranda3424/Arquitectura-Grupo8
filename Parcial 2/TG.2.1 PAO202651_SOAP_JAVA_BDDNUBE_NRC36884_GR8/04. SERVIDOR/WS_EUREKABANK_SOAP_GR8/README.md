# WS_EUREKABANK_SOAP_GR8 (TG.2.1 · SOAP Java)

Servidor JAX-WS de EurekaBank (SOA + Mashup) sobre Jakarta EE 11, con la base de datos en
Amazon RDS MySQL (`eurekabank_tg21`). Grupo 8 · Arquitectura de Software · NRC 36884.

## Requisitos

- JDK 21 en el `PATH` (Payara 7 corre sobre Java SE 21) y Maven 3.9+.
- La base `eurekabank_tg21` de la instancia RDS MySQL, creada y cargada con
  `../../03. BDD/Crea_BD.sql` y `../../03. BDD/Carga_Datos.sql`. No hay que instalar ningún
  motor local: el servidor se conecta a AWS.

No hace falta instalar Payara: el perfil `run` trae **Payara Micro 7.2026.10** como `.jar`
desde Maven Central y lo levanta con el WAR.

## Configuración (sin secretos en el repositorio)

El servidor no lleva URL, usuario ni clave escritos: los lee, en este orden, de una propiedad
de la JVM, de un archivo `.env` en la carpeta del `pom.xml` (solo local, no se versiona; hay
una plantilla `.env.example`) y, si no están ahí, de las **variables de entorno del sistema**:

| Variable | Valor |
|---|---|
| `EUREKA_DB_URL` | `jdbc:mysql://<MYSQL_HOST>:3306/eurekabank_tg21?useSSL=true&requireSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true` |
| `EUREKA_DB_USER` | `APP_USER_tg21` |
| `EUREKA_DB_PASSWORD` | `APP_PASSWORD_tg21` |

Los valores están en `Parcial 2/credenciales-aws.local` (ignorado por Git). La misma
configuración la usan las dos capas del servidor: la JDBC del SOA (`AccesoDB`) y la JPA del
Mashup (`JpaUtil`), así que ambas apuntan siempre a la misma base.

En PowerShell, para una consola:

```powershell
$env:EUREKA_DB_URL = 'jdbc:mysql://<MYSQL_HOST>:3306/eurekabank_tg21?useSSL=true&requireSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
$env:EUREKA_DB_USER = 'APP_USER_tg21'
$env:EUREKA_DB_PASSWORD = 'APP_PASSWORD_tg21'
```

> **TLS con el MySQL de AWS.** Payara arranca con `javax.net.ssl.keyStore` apuntando al almacén del
> dominio. Si no se le dice otra cosa, MySQL Connector/J usa ese almacén también como certificado
> de cliente y RDS corta el saludo TLS (`unknown_ca`) antes de autenticar. Por eso `ConfiguracionBD`
> agrega a la URL `clientCertificateKeyStoreUrl` (el almacén de autoridades del JDK, que no tiene
> claves privadas) y su clave: el driver valida el certificado del servidor y no presenta uno propio.

## Compilar y desplegar

```bash
mvn clean package     # compila, corre las pruebas y empaqueta el WAR
mvn -Prun package     # además arranca el servidor en http://localhost:8080
mvn -Prun exec:exec   # arranca sin recompilar (usa el WAR ya empaquetado)
```

El build normal (`mvn clean package`) no arranca nada y genera el WAR para un servidor completo.
El perfil `run` es opt-in: copia Payara Micro a `target/payara-micro-7.2026.10.jar` la primera
vez y lo ejecuta con el WAR del proyecto.

### Arrancar desde NetBeans

1. En la barra de herramientas elige la configuración **`run`** (el combo al lado de los botones;
   si no aparece, `Reload Project`).
2. Presiona **Run** (▶).
3. Espera en Output: `Payara Micro 7.2026.10 (build 18) ready in ...`.
4. Abre <http://localhost:8080/WS_EUREKABANK_SOAP_GR8/ServicioAutenticacion?wsdl>.

El botón Run ejecuta `package`, y el arranque del servidor cuelga justamente de esa fase — por eso
funciona. El proceso queda bloqueado mientras el servidor vive: el botón de stop del IDE (o
`Ctrl+C` en consola) lo detiene, y eso cierra el build con `Process exited with an error`
(*la parada del proceso, no un fallo de compilación*).

Payara publica el puerto unos segundos antes de terminar de desplegar: si abres el navegador
demasiado pronto vas a ver un `404`. Espera la línea `Payara Micro ... ready in` y unos segundos
más (el runtime SOAP se publica después) y ahí sí consulta.

- Otro puerto: `mvn -Prun package -Dpayara.micro.port=9090`
- Runtime y logs del servidor: `target/payara-micro/`
- Versión de Payara Micro: propiedad `payara.micro.version`

Para desplegar en un Payara Server o GlassFish completo ya instalado usa `mvn clean package` y
luego `asadmin deploy target/WS_EUREKABANK_SOAP_GR8.war`. Conviene `clean`: sin él Maven puede
reutilizar el contenido del último build `run`, incluido `WEB-INF/sun-jaxws.xml`.

## Servicios

Los servicios conservan la misma URL en Payara Micro y en un servidor completo:

| Servicio | Implementación | WSDL |
|---|---|---|
| ServicioAutenticacion | `ec.edu.monster.ws.AutenticacionWS` | http://localhost:8080/WS_EUREKABANK_SOAP_GR8/ServicioAutenticacion?wsdl |
| ServicioTransaccion | `ec.edu.monster.ws.CuentaWS` | http://localhost:8080/WS_EUREKABANK_SOAP_GR8/ServicioTransaccion?wsdl |
| ServicioReporte | `ec.edu.monster.ws.MovimientoWS` | http://localhost:8080/WS_EUREKABANK_SOAP_GR8/ServicioReporte?wsdl |
| ServicioMashup | `ec.edu.monster.mashup.ws.MashupWS` | http://localhost:8080/WS_EUREKABANK_SOAP_GR8/ServicioMashup?wsdl |

### JAX-WS en Payara Micro

Payara Micro no incluye runtime JAX-WS: despliega el WAR pero los servicios responden `404`. Por
eso el perfil `run` agrega al WAR, y solo con el perfil activo:

- `com.sun.xml.ws:jaxws-rt` (Metro) como dependencia, así que el runtime viaja en `WEB-INF/lib`;
- `src/run/webapp/WEB-INF/sun-jaxws.xml`, el descriptor que le indica al RI que publique cada
  `@WebService` en su URL.

El `ServletContainerInitializer` del RI detecta ese descriptor y registra los endpoints. Como el RI
crea la instancia del endpoint (no el contenedor), el `@Inject` de los controladores no se aplica:
cada endpoint lo resuelve con `ContenedorCDI` cuando el campo llegó nulo. Sin el perfil no se
empaqueta nada de esto, así que un WAR desplegado en un Payara Server o GlassFish completo sigue
usando el runtime JAX-WS y la inyección del servidor.

## Prueba rápida

Los parámetros de cada mensaje van calificados con el namespace del servicio (`elementFormDefault`
del esquema es `qualified`). Usuario de empleado de ejemplo: `cromero` / `chicho`
(`03. BDD/Carga_Datos.sql`).

```bash
# login correcto -> estado OK con los datos del empleado 0001
curl -s -X POST http://localhost:8080/WS_EUREKABANK_SOAP_GR8/ServicioAutenticacion \
  -H 'Content-Type: text/xml;charset=UTF-8' \
  -H 'SOAPAction: "http://ws.monster.edu.ec/ServicioAutenticacion/login"' \
  --data-binary '<S:Envelope xmlns:S="http://schemas.xmlsoap.org/soap/envelope/" xmlns:w="http://ws.monster.edu.ec/"><S:Body><w:login><w:usuario>cromero</w:usuario><w:clave>chicho</w:clave></w:login></S:Body></S:Envelope>'

# movimientos de la cuenta 00200001
curl -s -X POST http://localhost:8080/WS_EUREKABANK_SOAP_GR8/ServicioReporte \
  -H 'Content-Type: text/xml;charset=UTF-8' \
  -H 'SOAPAction: "http://ws.monster.edu.ec/ServicioReporte/obtenerMovimientos"' \
  --data-binary '<S:Envelope xmlns:S="http://schemas.xmlsoap.org/soap/envelope/" xmlns:w="http://ws.monster.edu.ec/"><S:Body><w:obtenerMovimientos><w:codigoCuenta>00200001</w:codigoCuenta><w:usuarioEmpleado>cromero</w:usuarioEmpleado><w:claveEmpleado>chicho</w:claveEmpleado></w:obtenerMovimientos></S:Body></S:Envelope>'

# Mashup: inicio de sesión de un cliente (JPA/Hibernate)
curl -s -X POST http://localhost:8080/WS_EUREKABANK_SOAP_GR8/ServicioMashup \
  -H 'Content-Type: text/xml;charset=UTF-8' \
  -H 'SOAPAction: "http://ws.monster.edu.ec/ServicioMashup/mashupIniciarSesion"' \
  --data-binary '<S:Envelope xmlns:S="http://schemas.xmlsoap.org/soap/envelope/" xmlns:w="http://ws.monster.edu.ec/"><S:Body><w:mashupIniciarSesion><w:usuario>jperez</w:usuario><w:clave>Cliente123*</w:clave></w:mashupIniciarSesion></S:Body></S:Envelope>'
```

## Pruebas

```bash
mvn test
```

Las pruebas son unitarias (JUnit 5 + Mockito) y publican los endpoints en un `Endpoint` local para
verificar el contrato SOAP real: no necesitan la base de datos ni el servidor de aplicaciones.
