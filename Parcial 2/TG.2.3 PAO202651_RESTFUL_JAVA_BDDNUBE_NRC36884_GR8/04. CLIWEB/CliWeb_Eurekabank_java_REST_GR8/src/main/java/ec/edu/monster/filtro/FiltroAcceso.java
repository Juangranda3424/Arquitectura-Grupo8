package ec.edu.monster.filtro;

import ec.edu.monster.controlador.ContextoWeb;
import ec.edu.monster.vista.Textos;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Las pantallas del empleado solo se ven con la sesión iniciada: sin ella se redirige al login. Si el navegador traía la
 * cookie de una sesión que ya venció, el login muestra el aviso de sesión no válida. Tampoco se guardan en caché, para que
 * «Atrás» tras cerrar sesión no las muestre.
 *
 * Cada ruta protegida debe estar en {@code urlPatterns} (todo menos /login y /logout).
 */
@WebFilter(filterName = "FiltroAcceso",
        urlPatterns = {"/menu", "/deposito", "/retiro", "/transferencia", "/movimientos"})
public class FiltroAcceso implements Filter {

    @Override
    public void doFilter(ServletRequest peticion, ServletResponse respuesta, FilterChain cadena)
            throws IOException, ServletException {
        HttpServletRequest http = (HttpServletRequest) peticion;
        HttpServletResponse salida = (HttpServletResponse) respuesta;
        if (!ContextoWeb.hayEmpleado(http)) {
            if (http.getRequestedSessionId() != null && !http.isRequestedSessionIdValid()) {
                http.getSession().setAttribute("aviso", Textos.SESION_NO_VALIDA);
            }
            salida.sendRedirect(http.getContextPath() + "/login");
            return;
        }
        salida.setHeader("Cache-Control", "no-store");
        cadena.doFilter(peticion, respuesta);
    }
}
