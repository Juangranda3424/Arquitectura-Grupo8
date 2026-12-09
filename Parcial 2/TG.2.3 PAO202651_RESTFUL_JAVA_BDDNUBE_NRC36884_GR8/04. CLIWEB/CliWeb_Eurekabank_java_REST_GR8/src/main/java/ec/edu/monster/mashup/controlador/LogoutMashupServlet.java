package ec.edu.monster.mashup.controlador;

import ec.edu.monster.controlador.ContextoWeb;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Solo por POST, para que otro sitio no pueda cerrar la sesión con un enlace. No cierra la sesión del SOA, si la hay. */
@WebServlet(name = "LogoutMashupServlet", urlPatterns = "/mashup/logout")
public class LogoutMashupServlet extends ServletMashup {

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        ContextoMashup.cerrar(peticion, ContextoWeb.hayEmpleado(peticion));
        respuesta.sendRedirect(peticion.getContextPath() + ContextoMashup.BASE + "/login?salida=1");
    }
}
