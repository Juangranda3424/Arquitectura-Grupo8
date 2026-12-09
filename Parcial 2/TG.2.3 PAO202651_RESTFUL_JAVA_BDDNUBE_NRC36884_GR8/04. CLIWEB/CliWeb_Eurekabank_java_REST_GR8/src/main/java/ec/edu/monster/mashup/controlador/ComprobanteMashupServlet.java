package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.api.ExcepcionMashup;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Se construye con lo guardado en el servidor, nunca con datos del navegador. */
@WebServlet(name = "ComprobanteMashupServlet", urlPatterns = "/mashup/pago/comprobante")
public class ComprobanteMashupServlet extends ServletMashup {

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        try {
            peticion.setAttribute("pago", ContextoMashup.cliente().comprobante(
                    ContextoMashup.acceso(peticion), peticion.getParameter("referencia")));
        } catch (ExcepcionMashup e) {
            ContextoMashup.soloNegocio(e);
            if (e.esTecnico()) {
                throw e;
            }
            // Ajeno e inexistente se responden igual
            ContextoMashup.mostrarError(peticion, respuesta, HttpServletResponse.SC_FORBIDDEN, null);
            return;
        }
        ContextoMashup.mostrar(peticion, respuesta, "comprobante");
    }
}
