# 🏛️ Arquitectura de Software | Grupo 8

<p align="center">
  <img src="https://img.shields.io/badge/ESPE-Arquitectura%20de%20Software-blue?style=for-the-badge" alt="ESPE - Arquitectura de Software"/>
  <img src="https://img.shields.io/badge/NRC-36884-orange?style=for-the-badge" alt="NRC 36884"/>
  <img src="https://img.shields.io/badge/Grupo-8-green?style=for-the-badge" alt="Grupo 8"/>
</p>

## 📌 Descripción

Repositorio académico del **Grupo 8**, correspondiente a la asignatura **36884 – Arquitectura de Software** de la Universidad de las Fuerzas Armadas ESPE.

Aquí se almacenan las actividades, implementaciones, documentación técnica y ejercicios desarrollados durante los parciales, enfocados en el estudio de arquitecturas de software, servicios web y comunicación entre aplicaciones.

## 👥 Integrantes

- **Kevin Asmal**
- **Josué Guallichico**
- **Juan Granda**

## 📂 Primer parcial: SINBBDD

En esta sección se encuentran las actividades relacionadas con la implementación de servicios web **SOAP y RESTful**, utilizando Java y .NET, sin conexión a una base de datos.

### 🚀 Actividades desarrolladas

| Código | Actividad | Tecnología |
|---|---|---|
| TI.1.1 | Servicios SOAP | Java |
| TI.1.2 | Servicios SOAP | .NET |
| TI.1.3 | Servicios RESTful | Java |
| TI.1.4 | Servicios RESTful | .NET |

### 📁 Organización de archivos

```text
Parcial 1/
└── SINBBDD/
    ├── TI.1.1. PAO202651_SOAP_JAVA_SINBDD_NRC36884_GR 8/
    ├── TI.1.2. PAO202651_SOAP_DONET_SINBDD_NRC36884_GR 8/
    ├── TI.1.3. PAO202651_SOAP_RESTFUL_JAVA_SINBDD_NRC36884_GR 8/
    ├── TI.1.4. PAO202651_SOAP_RESTFUL_DONET_SINBDD_NRC36884_GR 8/
    ├── Arquitectura.md
    ├── Clases.md
    ├── Errores.md
    ├── Iniciar-donet-soap.md
    ├── docker-compose.yaml
    ├── powerdesigner.png
    └── .gitignore
```

### 📚 Documentación técnica

- **Arquitectura.md:** documentación de la arquitectura de las soluciones.
- **Clases.md:** descripción de las clases utilizadas en las implementaciones.
- **Errores.md:** registro y explicación de errores encontrados.
- **Iniciar-donet-soap.md:** instrucciones para ejecutar el servicio SOAP desarrollado en .NET.
- **docker-compose.yaml:** configuración de servicios y contenedores mediante Docker Compose.
- **powerdesigner.png:** recurso gráfico relacionado con el diseño de la arquitectura.

## 🗄️ Primer parcial: CONBDD

Implementación del sistema bancario **EurekaBank** con servicios web **SOAP y RESTful** en Java y .NET, conectados a una base de datos. Cada actividad incluye un servidor y cuatro clientes (consola, escritorio, móvil y web).

| Código | Actividad | Tecnología | Base de datos |
|---|---|---|---|
| TI.2.1 | Servicios SOAP | Java | MySQL |
| TI.2.2 | Servicios SOAP | .NET | MySQL |
| TI.2.3 | Servicios RESTful | Java | MySQL |
| TI.2.4 | Servicios RESTful | .NET | SQL Server |

```text
Parcial 1/
└── CONBDD/
    └── TI.2.N. PAO202651_<TIPO>_CONBDD_NRC36884_GR 8/
        ├── 01. UML/ (01. ERS, 02. ECUD, 03. DIAGRAMAS)
        ├── 03. BDD/
        ├── 04. SERVIDOR/
        ├── 04. CLICON/
        ├── 04. CLIESC/
        ├── 04. CLIMOV/
        ├── 04. CLIWEB/
        └── 05. DOCUMENTACION/
```

### 🐳 Bases de datos (Docker)

`Parcial 1/CONBDD/docker-compose.yaml` levanta dos contenedores con recursos mínimos y crea una base por proyecto:

| Contenedor | Puerto | Bases | Usuario |
|---|---|---|---|
| MySQL 8.4 | 3306 | `eurekabank_ti21`, `eurekabank_ti22`, `eurekabank_ti23` | `MONSTER` / `MONSTER9` |
| SQL Server 2022 Express | 1433 | `eurekabank_ti24` | `MONSTER` / `MONSTER9` (`sa` / `EurekaGr8.2026` solo como administrador interno) |

```bash
cd "Parcial 1/CONBDD"
docker compose up -d      # crea y carga las bases la primera vez
docker compose down -v    # borra los datos; el siguiente up vuelve a cargarlos
```

## ☁️ Segundo parcial: BDDNUBE

EurekaBank con servicios **SOAP y RESTful** en Java y .NET, con las bases de datos en **AWS RDS**. Cada proyecto tiene un servidor y cuatro clientes (consola, escritorio, móvil y web) con una UI común del Grupo 8: índigo/violeta, modo claro/oscuro, barra lateral y tarjetas.

| Código | Actividad | Servidor | Base de datos (AWS RDS) |
|---|---|---|---|
| TG.2.1 | SOAP Java | Jakarta EE 11 · Payara Micro | MySQL `eurekabank_tg21` |
| TG.2.2 | SOAP .NET | CoreWCF · .NET 10 | SQL Server `eurekabank_tg22` |
| TG.2.3 | RESTful Java | Jakarta EE 11 · Payara Micro | MySQL `eurekabank_tg23` |
| TG.2.4 | RESTful .NET | ASP.NET Core · .NET 10 | SQL Server `eurekabank_tg24` |

```text
Parcial 2/
└── TG.2.N PAO202651_<TIPO>_BDDNUBE_NRC36884_GR8/
    ├── 01. UML/  02. MER/  03. BDD/
    ├── 04. SERVIDOR/  04. CLICON/  04. CLIESC/  04. CLIMOV/  04. CLIWEB/
    └── 05. DOCUMENTACIÓN/
```

### 🔐 Conexión a la base

Las credenciales **no se versionan**. Cada servidor las toma de variables de entorno (o de un `.env` / `appsettings.json` local creado desde su plantilla `.example`):

| Servidor | Variables |
|---|---|
| Java (TG.2.1, TG.2.3) | `EUREKA_DB_URL=jdbc:mysql://<host>:3306/eurekabank_tg2N?useSSL=true&requireSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true`, `EUREKA_DB_USER`, `EUREKA_DB_PASSWORD` |
| .NET (TG.2.2, TG.2.4) | `ConnectionStrings__Eurekabank=Server=<host>,1433;Database=eurekabank_tg2N;User Id=...;Password=...;Encrypt=True;TrustServerCertificate=True` |

Los scripts de `03. BDD` crean la base y su usuario de aplicación; reemplace `<CLAVE_APP>` por la clave antes de ejecutarlos.

### 🌐 URL del servidor en los clientes

Cada cliente trae un archivo versionado con la URL del servidor (sin credenciales). Por defecto apunta a `localhost`; para usar otra PC de la red solo se edita ese archivo:

| Cliente | Archivo | Clave | Valor por defecto |
|---|---|---|---|
| Java SOAP (TG.2.1 consola/escritorio/web) | `src/main/resources/config.properties` | `servidor.url` | `http://localhost:8080/WS_EUREKABANK_SOAP_GR8` |
| Java REST (TG.2.3 consola/escritorio/web) | `src/main/resources/config.properties` | `servidor.url` | `http://localhost:8080/WR_EUREKABANK_REST_GR8/api/` |
| .NET SOAP (TG.2.2 consola/escritorio/web/móvil) | `appsettings.json` | `Servidor:Url` | `http://localhost:5267` |
| .NET REST (TG.2.4 consola/escritorio/web/móvil) | `appsettings.json` | `Servidor:Url` | `http://localhost:5267/api/` (móvil: vacío = valor de la plataforma) |
| Android Java (TG.2.1 y TG.2.3) | `app/src/main/res/values/config.xml` | `url_autenticacion`, `url_transaccion`, ... (SOAP) / `url_base_api` (REST) | `10.0.2.2` (emulador) |

Prioridad: propiedad `-D...` o variable de entorno (`WS_URL`, `WS_URL_<SERVICIO>`, `API_BASE_URL`) > archivo > valor por defecto. En Java, un `config.properties` en la carpeta desde donde se ejecuta tiene prioridad sobre el empaquetado.

### ▶️ Ejecutar

- Servidores Java y clientes web Java: `mvn -Prun package` (o en NetBeans, configuración `run`). Servidor en `:8080`, cliente web en `:8081`.
- Proyectos .NET: `dotnet run` en la carpeta del proyecto; pruebas con `dotnet test` (los `nuget.config` de `Parcial 2/` añaden nuget.org).
- Android: `gradlew assembleDebug`; clientes MAUI: requieren el workload `maui-android`.
- **MAUI y rutas largas:** las carpetas de `Parcial 2` tienen nombres largos y `aapt2` de Android falla al superar 260 caracteres (`APT2098 ... failed to open file`). Compile desde una unidad virtual corta:

  ```powershell
  subst W: "<ruta>\Parcial 2\TG.2.2 PAO202651_SOAP_DOTNET_BDDNUBE_NRC36884_GR8\04. CLIMOV\CliMov_Eurekabank_dotnet_SOAP_GR8"
  cd W:\ ; dotnet build -f net10.0-android     # o abra W:\*.csproj en Visual Studio
  subst W: /D
  ```

## 🎯 Objetivos del repositorio

- Implementar y comprender servicios web SOAP y RESTful.
- Comparar soluciones desarrolladas con Java y .NET.
- Documentar la arquitectura y los componentes de las aplicaciones.
- Aplicar herramientas de control de versiones y trabajo colaborativo.
- Mantener organizadas las actividades y evidencias de cada parcial.

## 🛠️ Tecnologías y herramientas

<p>
  <img src="https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java"/>
  <img src="https://img.shields.io/badge/.NET-512BD4?style=flat-square&logo=dotnet&logoColor=white" alt=".NET"/>
  <img src="https://img.shields.io/badge/SOAP-005571?style=flat-square" alt="SOAP"/>
  <img src="https://img.shields.io/badge/RESTful-009688?style=flat-square" alt="RESTful"/>
  <img src="https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white" alt="Docker"/>
  <img src="https://img.shields.io/badge/GitHub-181717?style=flat-square&logo=github&logoColor=white" alt="GitHub"/>
</p>

## 🤝 Colaboración

El repositorio permite centralizar el código fuente, la documentación y los avances del equipo, facilitando el seguimiento de las actividades y el trabajo colaborativo.

---

<p align="center">
  <b>Universidad de las Fuerzas Armadas ESPE</b><br/>
  Asignatura: Arquitectura de Software · NRC 36884 · Grupo 8
</p>

<p align="center">
  💻 Diseñando, implementando y documentando soluciones de software.
</p>
