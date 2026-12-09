package ec.edu.monster.config;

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
 * horaria de la sesión), por eso el {@code .env} no debe llevar parámetros de zona horaria.
 */
public final class ConfiguracionBD {

    public static final String VARIABLE_URL = "EUREKA_DB_URL";
    public static final String VARIABLE_USUARIO = "EUREKA_DB_USER";
    public static final String VARIABLE_CLAVE = "EUREKA_DB_PASSWORD";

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
