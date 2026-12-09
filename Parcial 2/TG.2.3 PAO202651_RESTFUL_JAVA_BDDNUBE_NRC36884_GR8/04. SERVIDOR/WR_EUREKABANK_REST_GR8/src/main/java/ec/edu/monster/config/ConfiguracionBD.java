package ec.edu.monster.config;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Conexión a la base de datos, leída del archivo {@code .env} (ver {@link Entorno}). La comparten las dos
 * capas del servidor, la JDBC del SOA ({@code AccesoDB}) y la JPA del Mashup ({@code JpaUtil}), para que
 * ambas apunten siempre a la misma base. No hay valores por defecto: si falta algo, el error dice qué.
 *
 * <p>Variables: {@value #VARIABLE_URL} (URL JDBC sin usuario ni clave), {@value #VARIABLE_USUARIO} y
 * {@value #VARIABLE_CLAVE}. Cada capa añade a la URL los parámetros que necesita (por ejemplo la zona
 * horaria de la sesión), por eso el {@code .env} no debe llevar parámetros de zona horaria; las dos capas
 * añaden además el almacén sin claves privadas que necesita el TLS del MySQL de AWS (ver
 * {@link #PARAMETRO_ALMACEN_SIN_CLAVES}).
 */
public final class ConfiguracionBD {

    public static final String VARIABLE_URL = "EUREKA_DB_URL";
    public static final String VARIABLE_USUARIO = "EUREKA_DB_USER";
    public static final String VARIABLE_CLAVE = "EUREKA_DB_PASSWORD";

    /**
     * Parámetro que le dice al driver qué almacén usar como certificado de cliente: el de autoridades del
     * JDK, que no tiene claves privadas.
     *
     * <p>Hace falta porque el servidor de aplicaciones arranca con {@code javax.net.ssl.keyStore} apuntando
     * al almacén del dominio y MySQL Connector/J, si no se le indica otro, lo usa también como certificado
     * de cliente. El MySQL de AWS rechaza ese certificado en el saludo TLS ({@code unknown_ca}) y la
     * conexión falla antes de autenticar. Con un almacén sin claves privadas el driver valida el
     * certificado del servidor y no presenta ninguno propio.
     */
    public static final String PARAMETRO_ALMACEN_SIN_CLAVES = "clientCertificateKeyStoreUrl="
            + Path.of(System.getProperty("java.home"), "lib", "security", "cacerts").toUri();

    /** Clave del almacén de autoridades del JDK; el JDK la documenta como {@code changeit}. */
    public static final String PARAMETRO_CLAVE_ALMACEN_SIN_CLAVES =
            "clientCertificateKeyStorePassword=changeit";

    private static Entorno entorno;

    private ConfiguracionBD() {
    }

    /** Lo llama el listener al desplegar, con la ruta real de la aplicación como punto de partida. */
    public static synchronized void usarEntorno(Entorno cargado) {
        entorno = cargado;
    }

    /** El entorno cargado al desplegar; si nadie lo cargó (por ejemplo en una prueba manual), lo carga ahora. */
    public static synchronized Entorno entorno() {
        if (entorno == null) {
            entorno = Entorno.cargar();
        }
        return entorno;
    }

    /** La próxima lectura vuelve a cargar el {@code .env}. */
    public static synchronized void reiniciar() {
        entorno = null;
    }

    /** URL del {@code .env}. */
    public static String url() {
        return entorno().obligatorio(VARIABLE_URL);
    }

    public static String usuario() {
        return entorno().obligatorio(VARIABLE_USUARIO);
    }

    public static String clave() {
        return entorno().obligatorio(VARIABLE_CLAVE);
    }

    /**
     * URL de la base lista para el driver: la del {@code .env} con los parámetros de la capa que la pide
     * ({@code nombre=valor}) y los del almacén sin claves privadas (ver {@link #PARAMETRO_ALMACEN_SIN_CLAVES}).
     */
    public static String urlParaElDriver(String... parametrosDeLaCapa) {
        List<String> todos = new ArrayList<>(List.of(parametrosDeLaCapa));
        todos.add(PARAMETRO_ALMACEN_SIN_CLAVES);
        todos.add(PARAMETRO_CLAVE_ALMACEN_SIN_CLAVES);
        return conParametros(url(), todos.toArray(String[]::new));
    }

    /**
     * Devuelve la URL con los parámetros indicados ({@code nombre=valor}). Si la URL ya traía un parámetro
     * con ese nombre, se reemplaza. {@code serverTimezone} y {@code connectionTimeZone} son el mismo parámetro
     * para el driver (MySQL Connector/J 8.4) y se tratan como uno solo.
     */
    public static String conParametros(String url, String... parametros) {
        int interrogacion = url.indexOf('?');
        String base = interrogacion < 0 ? url : url.substring(0, interrogacion);
        List<String> existentes = new ArrayList<>();
        if (interrogacion >= 0 && interrogacion < url.length() - 1) {
            for (String par : url.substring(interrogacion + 1).split("&")) {
                if (!par.isBlank()) {
                    existentes.add(par);
                }
            }
        }
        for (String nuevo : parametros) {
            String clave = normalizar(nuevo.substring(0, nuevo.indexOf('=')));
            existentes.removeIf(par -> normalizar(par.contains("=")
                    ? par.substring(0, par.indexOf('=')) : par).equals(clave));
            existentes.add(nuevo);
        }
        return existentes.isEmpty() ? base : base + "?" + String.join("&", existentes);
    }

    private static String normalizar(String nombre) {
        String minuscula = nombre.trim().toLowerCase(Locale.ROOT);
        return minuscula.equals("servertimezone") ? "connectiontimezone" : minuscula;
    }
}
