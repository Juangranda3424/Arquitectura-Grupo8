package ec.edu.monster.mashup.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "HistorialPagosMashupServlet", urlPatterns = "/mashup/pagos/historial")
public class HistorialPagosMashupServlet extends ServletMashup {

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        peticion.setAttribute("pagos", ContextoMashup.cliente().historialPagos(ContextoMashup.acceso(peticion)));
        ContextoMashup.mostrar(peticion, respuesta, "historial-pagos");
    }
}
