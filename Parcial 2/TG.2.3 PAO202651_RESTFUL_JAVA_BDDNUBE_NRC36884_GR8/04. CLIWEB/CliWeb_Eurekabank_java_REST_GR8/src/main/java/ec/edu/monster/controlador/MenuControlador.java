package ec.edu.monster.controlador;

import ec.edu.monster.modelo.Sesion;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Menú principal ({@code /menu}): saluda al empleado de esta sesión. Las opciones son enlaces; no llama al servidor REST. */
@WebServlet(name = "MenuControlador", urlPatterns = "/menu")
public class MenuControlador extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        Sesion sesion = ContextoWeb.contexto(peticion).sesion();
        peticion.setAttribute("nombre", sesion.getNombre());
        peticion.setAttribute("paterno", sesion.getPaterno());
        ContextoWeb.mostrar(peticion, respuesta, "menu");
    }
}
