package ec.edu.monster.mashup.filtro;

import ec.edu.monster.mashup.controlador.ContextoMashup;
import ec.edu.monster.mashup.modelo.UsuarioSesion;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Protege todo lo que cuelga de {@code /mashup/*}. En este orden:
 * <ol>
 *   <li>Cabeceras de seguridad y sin caché (que «Atrás» no muestre datos bancarios después de salir).</li>
 *   <li>Sesión del Mashup (distinta de la del SOA) y rol según la ruta: sin sesión va al login; con la sesión pero sin
 *       rol, 403.</li>
 *   <li>CSRF: todo POST debe devolver el token de la sesión ({@code <ui:csrf/>}). El token se crea en el primer GET.</li>
 * </ol>
 * Las pantallas del SOA no pasan por aquí.
 */
@WebFilter(filterName = "FiltroMashup", urlPatterns = "/mashup/*")
public class FiltroMashup extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest peticion, HttpServletResponse respuesta, FilterChain cadena)
            throws IOException, ServletException {
        peticion.setCharacterEncoding("UTF-8");
        respuesta.setHeader("X-Content-Type-Options", "nosniff");
        respuesta.setHeader("X-Frame-Options", "DENY");
        respuesta.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        respuesta.setHeader("Cache-Control", "no-store");

        String ruta = ruta(peticion);
        if (!RutasMashup.esPublica(ruta)) {
            UsuarioSesion usuario = ContextoMashup.usuarioOpcional(peticion);
            if (usuario == null) {
                respuesta.sendRedirect(peticion.getContextPath() + RutasMashup.LOGIN);
                return;
            }
            if (!RutasMashup.permitida(ruta, usuario)) {
                ContextoMashup.mostrarError(peticion, respuesta, HttpServletResponse.SC_FORBIDDEN, null);
                return;
            }
        }

        String metodo = peticion.getMethod();
        if (!"GET".equals(metodo) && !"HEAD".equals(metodo) && !tokenValido(peticion)) {
            if (RutasMashup.LOGIN.equals(ruta)) {
                // La sesión del formulario expiró: se vuelve a mostrar con un token nuevo
                respuesta.sendRedirect(peticion.getContextPath() + RutasMashup.LOGIN + "?expirada=1");
            } else {
                ContextoMashup.mostrarError(peticion, respuesta, HttpServletResponse.SC_FORBIDDEN, null);
            }
            return;
        }
        if ("GET".equals(metodo)) {
            ContextoMashup.asegurarToken(peticion.getSession(true));
        }
        cadena.doFilter(peticion, respuesta);
    }

    /** Ruta relativa al contexto, ya normalizada por el contenedor. */
    static String ruta(HttpServletRequest peticion) {
        String info = peticion.getPathInfo();
        return peticion.getServletPath() + (info == null ? "" : info);
    }

    private static boolean tokenValido(HttpServletRequest peticion) {
        HttpSession sesion = peticion.getSession(false);
        Object esperado = sesion == null ? null : sesion.getAttribute(ContextoMashup.CSRF);
        return RutasMashup.tokenValido(esperado, peticion.getParameter(ContextoMashup.PARAMETRO_CSRF));
    }
}
