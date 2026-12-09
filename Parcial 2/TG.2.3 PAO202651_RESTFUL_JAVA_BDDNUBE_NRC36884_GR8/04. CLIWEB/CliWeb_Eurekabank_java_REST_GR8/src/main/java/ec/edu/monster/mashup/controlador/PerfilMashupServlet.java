package ec.edu.monster.mashup.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "PerfilMashupServlet", urlPatterns = "/mashup/perfil")
public class PerfilMashupServlet extends ServletMashup {

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        // El servidor identifica al cliente por las credenciales, nunca por un dato de la petición
        peticion.setAttribute("perfil", ContextoMashup.cliente().perfil(ContextoMashup.acceso(peticion)));
        ContextoMashup.mostrar(peticion, respuesta, "perfil");
    }
}
