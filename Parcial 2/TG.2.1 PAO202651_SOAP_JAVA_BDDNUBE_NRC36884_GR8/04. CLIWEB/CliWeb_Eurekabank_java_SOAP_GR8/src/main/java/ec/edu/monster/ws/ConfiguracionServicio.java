package ec.edu.monster.ws;

import jakarta.xml.ws.BindingProvider;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;
import java.util.function.Supplier;

/**
 * Configuración genérica del proxy que genera {@code wsimport}: fija la URL completa del servicio y los timeouts.
 * No conoce el dominio: cada proyecto aporta su clase de servicio generada y su interfaz propia (ver README §4).
 *
 * <pre>
 * XCliente cliente = new XClienteWS(ConfiguracionServicio.configurar(new WSX_Service().getWSXPort()));
 * </pre>
 *
 * Convención (docs/CONVENCION_SOAP.md):
 *  - R9: la URL del servicio se recibe COMPLETA por configuración y no se asume su forma. La ruta de un servidor Java
 *        (/Contexto/Servicio) y la de uno .NET (/RutaLibre) son distintas; cambiar de servidor es cambiar solo esta URL.
 *  - R10: el puerto se pide a la clase de servicio generada, nunca por el nombre del puerto, porque lo decide la plataforma
 *        del servidor (Metro: {@code <Servicio>Port}; CoreWCF: {@code <Binding>_<Contrato>}).
 *  - El WSDL va empaquetado en el classpath ({@code wsdlLocation} del proxy): NO se descarga al crear el puerto, así que crearlo
 *        funciona con el servidor apagado; el fallo llega al llamar a una operación, como {@code WebServiceException}.
 *
 * @author: Frederick Tipán
 */
public final class ConfiguracionServicio {

    /**
     * URL COMPLETA del servicio (sin "?wsdl"). CAMBIAR, o sobrescribir sin recompilar con -Dws.url=... o la variable
     * de entorno WS_URL. Para cambiar la dirección del servidor sin tocar código: editar {@code servidor.url} en
     * {@code config.properties} (ver {@link #ARCHIVO_CONFIGURACION}). Ejemplos: Java http://localhost:8080/Contexto/Servicio · .NET http://localhost:5267/RutaServicio
     */
    public static final String URL_POR_DEFECTO = "http://localhost:8080/CAMBIAR_CONTEXTO/CAMBIAR_SERVICIO";
    private static final int TIMEOUT_MS = 10_000;

    /** Nombre del archivo editable (clave {@value #CLAVE_SERVIDOR_URL}); versionado en src/main/resources. */
    public static final String ARCHIVO_CONFIGURACION = "config.properties";
    public static final String CLAVE_SERVIDOR_URL = "servidor.url";

    /**
     * Origen del archivo de configuración; se puede sustituir en las pruebas. Por defecto: el
     * {@code config.properties} empaquetado, sobrescrito por el de la carpeta de trabajo si existe.
     */
    static Supplier<Properties> fuenteArchivo = ConfiguracionServicio::cargarArchivo;

    private ConfiguracionServicio() {
    }

    /**
     * Propiedad {@code ws.url}, si no la variable {@code WS_URL}, si no {@code servidor.url} de config.properties
     * (se toma como URL completa), si no {@link #URL_POR_DEFECTO}.
     */
    public static String urlConfigurada() {
        String url = System.getProperty("ws.url");
        if (url == null || url.isBlank()) {
            url = System.getenv("WS_URL");
        }
        if (url == null || url.isBlank()) {
            url = valorArchivo();
        }
        if (url == null || url.isBlank()) {
            url = URL_POR_DEFECTO;
        }
        return normalizarUrl(url);
    }

    /**
     * Valor configurable por nombre, para cuando el servidor publica varios servicios. Propiedad
     * {@code ws.url.<servicio>}, si no la variable {@code WS_URL_<SERVICIO>} (en mayúsculas), si no la URL por defecto
     * indicada. Se normaliza (sin espacios ni «/» final).
     */
    public static String urlConfigurada(String servicio, String urlPorDefecto) {
        String url = System.getProperty("ws.url." + servicio);
        if (url == null || url.isBlank()) {
            url = System.getenv("WS_URL_" + servicio.toUpperCase());
        }
        if (url == null || url.isBlank()) {
            url = urlPorDefecto;
        }
        return normalizarUrl(url);
    }

    /**
     * Como {@link #urlConfigurada(String, String)} pero con la capa del archivo: propiedad, variable de entorno,
     * {@code servidor.url} de config.properties (URL base del servidor) + «/» + {@code rutaServicio}, y por último la
     * URL por defecto indicada.
     */
    static String urlConfigurada(String servicio, String rutaServicio, String urlPorDefecto) {
        String url = System.getProperty("ws.url." + servicio);
        if (url == null || url.isBlank()) {
            url = System.getenv("WS_URL_" + servicio.toUpperCase());
        }
        if (url == null || url.isBlank()) {
            String base = valorArchivo();
            if (base != null && !base.isBlank()) {
                url = normalizarUrl(base) + "/" + rutaServicio;
            }
        }
        if (url == null || url.isBlank()) {
            url = urlPorDefecto;
        }
        return normalizarUrl(url);
    }

    /** Valor de {@code servidor.url} en el archivo de configuración, o {@code null} si falta o está en blanco. */
    static String valorArchivo() {
        Properties props = fuenteArchivo.get();
        String valor = props == null ? null : props.getProperty(CLAVE_SERVIDOR_URL);
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    /** config.properties empaquetado en el classpath, sobrescrito por el de la carpeta de trabajo; vacío si no hay. */
    private static Properties cargarArchivo() {
        Properties props = new Properties();
        try (InputStream in = ConfiguracionServicio.class.getResourceAsStream("/" + ARCHIVO_CONFIGURACION)) {
            if (in != null) {
                cargar(props, in);
            }
        } catch (IOException | IllegalArgumentException e) {
            // Archivo ilegible: se ignora y se sigue con el valor por defecto.
        }
        Path local = Path.of(ARCHIVO_CONFIGURACION);
        if (Files.isRegularFile(local)) {
            try (InputStream in = Files.newInputStream(local)) {
                Properties delDirectorio = new Properties();
                cargar(delDirectorio, in);
                props.putAll(delDirectorio);
            } catch (IOException | IllegalArgumentException e) {
                // Archivo ilegible: se ignora.
            }
        }
        return props;
    }

    private static void cargar(Properties props, InputStream in) throws IOException {
        try (Reader lector = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            props.load(lector);
        }
    }

    /**
     * URLs completas por defecto de los tres servicios de EurekaBank (servidor local en Payara). Cada una se declara
     * completa y por separado: el cliente no asume que todas cuelguen de una misma base (R9 de CONVENCION_SOAP.md;
     * un servidor .NET, por ejemplo, usa rutas libres). Si config.properties trae {@code servidor.url}, se usa como
     * base: {@code servidor.url/ServicioXxx} (una propiedad o variable por servicio sigue ganando).
     */
    public static final String URL_AUTENTICACION = "http://localhost:8080/WS_EUREKABANK_SOAP_GR8/ServicioAutenticacion";
    public static final String URL_TRANSACCION = "http://localhost:8080/WS_EUREKABANK_SOAP_GR8/ServicioTransaccion";
    public static final String URL_REPORTE = "http://localhost:8080/WS_EUREKABANK_SOAP_GR8/ServicioReporte";
    public static final String URL_MASHUP = "http://localhost:8080/WS_EUREKABANK_SOAP_GR8/ServicioMashup";

    public static String urlAutenticacion() {
        return urlConfigurada("autenticacion", "ServicioAutenticacion", URL_AUTENTICACION);
    }

    public static String urlTransaccion() {
        return urlConfigurada("transaccion", "ServicioTransaccion", URL_TRANSACCION);
    }

    public static String urlReporte() {
        return urlConfigurada("reporte", "ServicioReporte", URL_REPORTE);
    }

    public static String urlMashup() {
        return urlConfigurada("mashup", "ServicioMashup", URL_MASHUP);
    }

    static String normalizarUrl(String url) {
        return url.trim().replaceAll("/+$", "");
    }

    /** Configura el puerto generado con la URL de {@link #urlConfigurada()}. */
    public static <P> P configurar(P puerto) {
        return configurar(puerto, urlConfigurada());
    }

    /**
     * Configura el puerto generado con la URL completa indicada y los timeouts.
     *
     * @param puerto      lo que devuelve {@code new X_Service().getXPort()} (implementa {@link BindingProvider})
     * @param urlServicio URL completa del servicio (Payara, .NET, IIS...); no se le añade ninguna ruta
     */
    public static <P> P configurar(P puerto, String urlServicio) {
        Map<String, Object> contexto = ((BindingProvider) puerto).getRequestContext();
        // La dirección del soap:address del WSDL se ignora: manda la URL configurada.
        contexto.put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, normalizarUrl(urlServicio));
        contexto.put("com.sun.xml.ws.connect.timeout", TIMEOUT_MS);
        contexto.put("com.sun.xml.ws.request.timeout", TIMEOUT_MS);
        return puerto;
    }
}
