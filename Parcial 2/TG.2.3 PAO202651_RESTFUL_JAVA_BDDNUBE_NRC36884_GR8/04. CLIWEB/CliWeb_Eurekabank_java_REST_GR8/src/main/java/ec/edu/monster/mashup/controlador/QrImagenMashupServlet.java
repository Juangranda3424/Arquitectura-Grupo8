package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.api.ExcepcionMashup;
import ec.edu.monster.mashup.api.ImagenQr;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Imagen PNG de un código QR (la genera el servidor con ZXing); el filtro la limita al administrador. */
@WebServlet(name = "QrImagenMashupServlet", urlPatterns = "/mashup/admin/qr/imagen")
public class QrImagenMashupServlet extends ServletMashup {

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        String id = peticion.getParameter("id");
        if (id(id) == null) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        ImagenQr qr;
        try {
            qr = ContextoMashup.cliente().qr(ContextoMashup.acceso(peticion), id);
        } catch (ExcepcionMashup e) {
            ContextoMashup.soloNegocio(e);
            if (e.esTecnico()) {
                throw e;
            }
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        respuesta.setContentType("image/png");
        respuesta.setContentLength(qr.png().length);
        respuesta.getOutputStream().write(qr.png());
    }
}
