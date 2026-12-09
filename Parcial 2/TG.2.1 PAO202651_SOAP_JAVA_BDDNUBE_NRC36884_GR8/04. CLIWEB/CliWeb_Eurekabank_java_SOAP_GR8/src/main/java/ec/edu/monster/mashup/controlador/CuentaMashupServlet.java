package ec.edu.monster.mashup.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "CuentaMashupServlet", urlPatterns = "/mashup/cuentas")
public class CuentaMashupServlet extends ServletMashup {

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        peticion.setAttribute("cuentas", ContextoMashup.cliente().cuentas(ContextoMashup.acceso(peticion)));
        ContextoMashup.mostrar(peticion, respuesta, "cuentas");
    }
}
