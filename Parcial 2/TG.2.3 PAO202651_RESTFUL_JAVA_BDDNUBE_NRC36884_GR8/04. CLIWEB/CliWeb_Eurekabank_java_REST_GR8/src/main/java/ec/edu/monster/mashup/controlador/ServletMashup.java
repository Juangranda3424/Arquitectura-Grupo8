package ec.edu.monster.mashup.controlador;

import ec.edu.monster.controlador.ContextoWeb;
import ec.edu.monster.mashup.api.ExcepcionMashup;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Base de los servlets del Mashup. Trata en un solo lugar lo que ninguna pantalla resuelve por su cuenta: sesión no
 * válida, falta de permiso, servidor sin respuesta y fallos inesperados (que salen sin traza).
 */
abstract class ServletMashup extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(ServletMashup.class.getName());

    @Override
    protected void service(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        try {
            super.service(peticion, respuesta);
        } catch (ExcepcionMashup e) {
            if (respuesta.isCommitted()) {
                throw e;
            }
            ContextoMashup.errorGeneral(peticion, respuesta, e, ContextoWeb.hayEmpleado(peticion));
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Error inesperado en " + peticion.getServletPath(), e);
            if (respuesta.isCommitted()) {
                throw e;
            }
            ContextoMashup.mostrarError(peticion, respuesta, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, null);
        }
    }

    /** Identificador numérico de la petición, o {@code null} si no es un número (equivale a «no existe»). */
    static Long id(String texto) {
        try {
            return Long.valueOf(texto);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
