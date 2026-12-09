package ec.edu.monster.mashup.controlador;

import ec.edu.monster.api.ClientePerezoso;
import ec.edu.monster.mashup.api.AccesoMashup;
import ec.edu.monster.mashup.api.ClienteMashup;
import ec.edu.monster.mashup.api.ClienteMashupApi;
import ec.edu.monster.mashup.api.ExcepcionMashup;
import ec.edu.monster.mashup.modelo.UsuarioSesion;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

/**
 * Puente entre el contenedor web y el Mashup, y punto de composición. El usuario del Mashup vive en la misma
 * {@code HttpSession} que el empleado del SOA pero en atributos propios, de modo que ambos accesos coexisten sin
 * mezclarse: {@value #USUARIO} (datos para las vistas), {@value #ACCESO} (credenciales para el servidor, nunca
 * expuestas a las vistas) y {@value #CSRF}.
 *
 * <p>El cliente REST es uno solo para toda la aplicación y se crea en su primer uso ({@link ClientePerezoso}): el WAR
 * arranca aunque el servidor esté apagado.
 */
public final class ContextoMashup {

    /** Raíz de todas las rutas del Mashup, relativa al contexto. */
    public static final String BASE = "/mashup";
    public static final String USUARIO = "mashupUsuario";
    public static final String ACCESO = "mashupAcceso";
    public static final String CSRF = "mashupCsrf";
    public static final String PARAMETRO_CSRF = "_csrf";

    private static final String VISTAS = "/WEB-INF/vistas/mashup/";
    private static final String SOLICITUDES = "solicitudesPago";
    /** Todo lo que el Mashup guarda en la sesión y debe borrarse al salir. */
    private static final List<String> ATRIBUTOS = List.of(USUARIO, ACCESO, CSRF, SOLICITUDES);
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private static final ClienteMashup CLIENTE = ClientePerezoso.de(ClienteMashup.class, ClienteMashupApi::crear);

    private ContextoMashup() {
    }

    public static ClienteMashup cliente() {
        return CLIENTE;
    }

    // ---- Usuario en sesión ----

    /** El usuario del Mashup de esta sesión, o {@code null}. No crea la sesión. */
    public static UsuarioSesion usuarioOpcional(HttpServletRequest peticion) {
        HttpSession http = peticion.getSession(false);
        return http != null && http.getAttribute(USUARIO) instanceof UsuarioSesion u ? u : null;
    }

    /** El usuario autenticado; el filtro garantiza que existe en toda ruta protegida. */
    static UsuarioSesion usuario(HttpServletRequest peticion) {
        UsuarioSesion usuario = usuarioOpcional(peticion);
        if (usuario == null) {
            throw new ExcepcionMashup(ExcepcionMashup.AUTH_001, "Su sesión ya no es válida");
        }
        return usuario;
    }

    static AccesoMashup acceso(HttpServletRequest peticion) {
        HttpSession http = peticion.getSession(false);
        if (http == null || !(http.getAttribute(ACCESO) instanceof AccesoMashup acceso)) {
            throw new ExcepcionMashup(ExcepcionMashup.AUTH_001, "Su sesión ya no es válida");
        }
        return acceso;
    }

    /**
     * Inicia la sesión del Mashup. El identificador de sesión cambia tras autenticar (evita la fijación de sesión) y
     * se conserva lo que ya hubiera en ella, p. ej. el acceso del SOA.
     */
    static void iniciar(HttpServletRequest peticion, UsuarioSesion usuario, AccesoMashup acceso) {
        if (peticion.getSession(false) != null) {
            peticion.changeSessionId();
        }
        HttpSession http = peticion.getSession(true);
        http.setAttribute(USUARIO, usuario);
        http.setAttribute(ACCESO, acceso);
        asegurarToken(http);
    }

    /** Cierra solo el acceso del Mashup; si la sesión no tiene nada más (el SOA), se invalida entera. */
    static void cerrar(HttpServletRequest peticion, boolean sesionSoaActiva) {
        HttpSession http = peticion.getSession(false);
        if (http == null) {
            return;
        }
        if (sesionSoaActiva) {
            ATRIBUTOS.forEach(http::removeAttribute);
        } else {
            http.invalidate();
        }
    }

    // ---- Token CSRF ----

    /** Crea el token de la sesión si todavía no existe. */
    public static void asegurarToken(HttpSession sesion) {
        if (sesion.getAttribute(CSRF) == null) {
            byte[] bytes = new byte[32];
            ALEATORIO.nextBytes(bytes);
            sesion.setAttribute(CSRF, Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
        }
    }

    // ---- Avisos de una sola lectura (Post/Redirect/Get) ----

    static void guardarAviso(HttpServletRequest peticion, String nombre, Object valor) {
        peticion.getSession().setAttribute(nombre, valor);
    }

    /** Pasa el aviso de la sesión a la petición y lo elimina. */
    static void recuperarAviso(HttpServletRequest peticion, String nombre) {
        HttpSession http = peticion.getSession();
        Object valor = http.getAttribute(nombre);
        if (valor != null) {
            peticion.setAttribute(nombre, valor);
            http.removeAttribute(nombre);
        }
    }

    // ---- Navegación ----

    /** Muestra {@code /WEB-INF/vistas/mashup/<vista>.jsp}. */
    static void mostrar(HttpServletRequest peticion, HttpServletResponse respuesta, String vista)
            throws ServletException, IOException {
        peticion.getRequestDispatcher(VISTAS + vista + ".jsp").forward(peticion, respuesta);
    }

    static void redirigir(HttpServletRequest peticion, HttpServletResponse respuesta, String ruta) throws IOException {
        respuesta.sendRedirect(peticion.getContextPath() + BASE + ruta);
    }

    /** Pantalla de error del Mashup, con el código HTTP indicado. */
    public static void mostrarError(HttpServletRequest peticion, HttpServletResponse respuesta, int estado,
            String detalle) throws ServletException, IOException {
        respuesta.setStatus(estado);
        peticion.setAttribute("estadoError", estado);
        peticion.setAttribute("detalleError", detalle);
        mostrar(peticion, respuesta, "error");
    }

    /**
     * Los errores que ninguna pantalla trata por su cuenta: la sesión ya no es válida (vuelve al login), no hay permiso (403) o
     * el servidor no respondió (502).
     */
    static void errorGeneral(HttpServletRequest peticion, HttpServletResponse respuesta, ExcepcionMashup e,
            boolean sesionSoaActiva) throws ServletException, IOException {
        if (e.esSesionNoValida()) {
            cerrar(peticion, sesionSoaActiva);
            respuesta.sendRedirect(peticion.getContextPath() + BASE + "/login?invalida=1");
        } else if (e.esSinPermiso()) {
            mostrarError(peticion, respuesta, HttpServletResponse.SC_FORBIDDEN, null);
        } else {
            mostrarError(peticion, respuesta, HttpServletResponse.SC_BAD_GATEWAY, e.getMessage());
        }
    }

    /**
     * Para el {@code catch} de una pantalla que muestra los errores de negocio de la operación: si el error es de sesión o
     * de permiso lo vuelve a lanzar, para que lo trate {@link #errorGeneral}.
     */
    static void soloNegocio(ExcepcionMashup e) {
        if (e.esSesionNoValida() || e.esSinPermiso()) {
            throw e;
        }
    }
}
