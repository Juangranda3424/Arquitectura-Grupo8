package ec.edu.monster.api;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;
import java.util.function.UnaryOperator;

/**
 * URL base completa de la API REST (R1 de docs/CONVENCION_REST.md): host, puerto, contexto y prefijo {@code api}, con
 * «/» final. Las rutas de las operaciones se le añaden relativas y sin barra inicial. Es el único lugar donde vive.
 *
 * <p>Orden de búsqueda: propiedad JVM {@code -Dapi.base.url} &gt; variable de entorno {@code API_BASE_URL} &gt;
 * {@code ./config.properties} (directorio de trabajo) &gt; {@code config.properties} empaquetado &gt;
 * {@link #URL_BASE_POR_DEFECTO}. En los archivos la clave es {@code servidor.url}.
 */
public final class ConfiguracionApi {

    /** Último recurso si no hay propiedad, variable ni archivo con valor. Debe coincidir con config.properties. */
    public static final String URL_BASE_POR_DEFECTO = "http://localhost:8080/WR_EUREKABANK_REST_GR8/api/";

    /** Nombre del archivo editable (en el directorio de trabajo o empaquetado en el jar/war). */
    public static final String ARCHIVO_CONFIGURACION = "config.properties";

    /** Clave de la URL base dentro de {@code config.properties}. */
    public static final String CLAVE_URL = "servidor.url";

    private ConfiguracionApi() {
    }

    /**
     * Para cambiar el servidor edite {@code servidor.url} en {@code config.properties} (junto al programa, o en
     * src/main/resources antes de empaquetar), o sobrescriba sin recompilar con -Dapi.base.url=... o la variable de
     * entorno API_BASE_URL.
     */
    public static String urlBase() {
        return urlBase(System::getProperty, System::getenv, Paths.get(ARCHIVO_CONFIGURACION), ARCHIVO_CONFIGURACION);
    }

    /** Variante con las fuentes inyectables (pruebas). {@code recursoEmpaquetado} se busca en el classpath. */
    static String urlBase(UnaryOperator<String> propiedades, UnaryOperator<String> entorno, Path archivoLocal,
            String recursoEmpaquetado) {
        String url = propiedades.apply("api.base.url");
        if (esVacio(url)) {
            url = entorno.apply("API_BASE_URL");
        }
        if (esVacio(url)) {
            url = leerDeArchivo(archivoLocal);
        }
        if (esVacio(url)) {
            url = leerDeRecurso(recursoEmpaquetado);
        }
        if (esVacio(url)) {
            url = URL_BASE_POR_DEFECTO;
        }
        return normalizarUrl(url);
    }

    private static boolean esVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private static String leerDeArchivo(Path archivo) {
        if (archivo == null || !Files.isRegularFile(archivo)) {
            return null;
        }
        try (Reader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            return valorDe(lector);
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static String leerDeRecurso(String recurso) {
        try (InputStream in = ConfiguracionApi.class.getClassLoader().getResourceAsStream(recurso)) {
            if (in == null) {
                return null;
            }
            return valorDe(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static String valorDe(Reader lector) throws IOException {
        Properties propiedades = new Properties();
        propiedades.load(lector);
        return propiedades.getProperty(CLAVE_URL);
    }

    /** Sin espacios y con una sola «/» final. */
    static String normalizarUrl(String url) {
        return url.trim().replaceAll("/+$", "") + "/";
    }
}
