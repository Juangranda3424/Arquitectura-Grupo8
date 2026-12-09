package ec.edu.monster.mashup.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Pantalla de escaneo (cámara o imagen) y de entrada manual del código. Leer un código nunca paga. */
@WebServlet(name = "EscanerQrMashupServlet", urlPatterns = "/mashup/pago-qr")
public class EscanerQrMashupServlet extends ServletMashup {

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        ContextoMashup.mostrar(peticion, respuesta, "pago-qr");
    }
}
