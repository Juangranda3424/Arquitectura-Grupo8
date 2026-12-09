package ec.edu.monster.controlador;

import ec.edu.monster.vista.Textos;
import ec.edu.monster.api.AutenticacionCliente;
import ec.edu.monster.api.AutenticacionClienteApi;
import ec.edu.monster.api.ClientePerezoso;
import ec.edu.monster.api.ReporteCliente;
import ec.edu.monster.api.ReporteClienteApi;
import ec.edu.monster.api.TransaccionCliente;
import ec.edu.monster.api.TransaccionClienteApi;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Puente entre el contenedor web y el cliente, y punto de composición (el equivalente de {@code Main} en la consola y el
 * escritorio).
 * <ul>
 *   <li>Los <b>clientes REST</b> de los tres servicios son uno solo para toda la aplicación y se crean en su primer uso
 *       ({@link ClientePerezoso}): el WAR arranca aunque el servidor esté apagado.</li>
 *   <li>El <b>contexto de cada empleado</b> (su sesión y sus servicios) vive solo en su sesión HTTP
 *       ({@link ContextoEmpleado}).</li>
 *   <li>El <b>resultado de una sola lectura</b> (flash) lleva un resultado o un error de un {@code POST} al {@code GET}
 *       al que se redirige (Post/Redirect/Get): recargar la página no repite la operación.</li>
 * </ul>
 */
public final class ContextoWeb {

    /** Código del servidor para credenciales inválidas; durante una operación significa sesión no válida. */
    static final String AUTH_001 = "AUTH-001";

    private static final String ATRIBUTO_CONTEXTO = "contexto";
    private static final String ATRIBUTO_FLASH = "flash";
    private static final String ATRIBUTO_AVISO = "aviso";
    private static final String VISTAS = "/WEB-INF/vistas/";

    private static final AutenticacionCliente AUTENTICACION =
            ClientePerezoso.de(AutenticacionCliente.class, AutenticacionClienteApi::crear);
    private static final TransaccionCliente TRANSACCION =
            ClientePerezoso.de(TransaccionCliente.class, TransaccionClienteApi::crear);
    private static final ReporteCliente REPORTE =
            ClientePerezoso.de(ReporteCliente.class, ReporteClienteApi::crear);

    private ContextoWeb() {
    }

    // ---- Empleado en sesión ----

    /** El contexto del empleado de esta sesión HTTP; se crea (sin sesión iniciada) la primera vez. */
    static synchronized ContextoEmpleado contexto(HttpServletRequest peticion) {
        HttpSession http = peticion.getSession();
        ContextoEmpleado contexto = (ContextoEmpleado) http.getAttribute(ATRIBUTO_CONTEXTO);
        if (contexto == null) {
            contexto = new ContextoEmpleado(AUTENTICACION, TRANSACCION, REPORTE);
            http.setAttribute(ATRIBUTO_CONTEXTO, contexto);
        }
        return contexto;
    }

    /** {@code true} si esta sesión HTTP tiene un empleado autenticado. No crea la sesión. */
    public static boolean hayEmpleado(HttpServletRequest peticion) {
        HttpSession http = peticion.getSession(false);
        ContextoEmpleado contexto = http == null ? null : (ContextoEmpleado) http.getAttribute(ATRIBUTO_CONTEXTO);
        return contexto != null && contexto.sesion().estaActiva();
    }

    // ---- Resultado de una sola lectura ----

    /** Guarda en la sesión lo que la siguiente petición {@code GET} mostrará una sola vez. */
    static void guardarFlash(HttpServletRequest peticion, Map<String, Object> datos) {
        peticion.getSession().setAttribute(ATRIBUTO_FLASH, new HashMap<>(datos));
    }

    /** Pasa a atributos de la petición lo guardado por {@link #guardarFlash} y lo borra de la sesión. */
    @SuppressWarnings("unchecked")
    static void cargarFlash(HttpServletRequest peticion) {
        HttpSession http = peticion.getSession(false);
        if (http == null) {
            return;
        }
        Map<String, Object> datos = (Map<String, Object>) http.getAttribute(ATRIBUTO_FLASH);
        if (datos != null) {
            http.removeAttribute(ATRIBUTO_FLASH);
            datos.forEach(peticion::setAttribute);
        }
    }

    /** Aviso de una sola lectura para el login (p. ej. sesión no válida). */
    static void avisar(HttpServletRequest peticion, String mensaje) {
        peticion.getSession().setAttribute(ATRIBUTO_AVISO, mensaje);
    }

    /** Devuelve y borra el aviso pendiente, o {@code null}. */
    static String tomarAviso(HttpServletRequest peticion) {
        HttpSession http = peticion.getSession(false);
        if (http == null) {
            return null;
        }
        String aviso = (String) http.getAttribute(ATRIBUTO_AVISO);
        http.removeAttribute(ATRIBUTO_AVISO);
        return aviso;
    }

    // ---- Navegación ----

    /** Muestra {@code /WEB-INF/vistas/<vista>.jsp}. Los datos se pasan como atributos de la petición. */
    static void mostrar(HttpServletRequest peticion, HttpServletResponse respuesta, String vista)
            throws ServletException, IOException {
        peticion.getRequestDispatcher(VISTAS + vista + ".jsp").forward(peticion, respuesta);
    }

    static void redirigir(HttpServletRequest peticion, HttpServletResponse respuesta, String ruta) throws IOException {
        respuesta.sendRedirect(peticion.getContextPath() + ruta);
    }

    /** El servidor no reconoce al empleado (AUTH-001 en una operación): se cierra su sesión y se vuelve al login con el aviso. */
    static void sesionNoValida(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        HttpSession vieja = peticion.getSession(false);
        if (vieja != null) {
            vieja.invalidate();
        }
        avisar(peticion, Textos.SESION_NO_VALIDA);   // crea la sesión nueva
        redirigir(peticion, respuesta, "/login");
    }

    /** Cierra la sesión del empleado y borra la cookie, para que el login no la tome por una sesión vencida. */
    static void cerrarSesion(HttpServletRequest peticion, HttpServletResponse respuesta) {
        HttpSession http = peticion.getSession(false);
        if (http != null) {
            http.invalidate();
        }
        String nombre = peticion.getServletContext().getSessionCookieConfig().getName();
        Cookie cookie = new Cookie(nombre == null ? "JSESSIONID" : nombre, "");
        cookie.setMaxAge(0);
        cookie.setPath(peticion.getContextPath().isEmpty() ? "/" : peticion.getContextPath());
        cookie.setHttpOnly(true);
        respuesta.addCookie(cookie);
    }
}
