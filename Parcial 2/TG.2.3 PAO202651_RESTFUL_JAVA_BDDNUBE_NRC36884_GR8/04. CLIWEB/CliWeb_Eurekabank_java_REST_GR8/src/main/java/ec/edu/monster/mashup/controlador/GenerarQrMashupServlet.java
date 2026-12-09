package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.api.ExcepcionMashup;
import ec.edu.monster.mashup.api.ImagenQr;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Genera (o recupera) el código QR vigente de un comercio y vuelve a la lista mostrándolo. */
@WebServlet(name = "GenerarQrMashupServlet", urlPatterns = "/mashup/admin/qr/generar")
public class GenerarQrMashupServlet extends ServletMashup {

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        String destino = peticion.getContextPath() + ContextoMashup.BASE + "/admin/comercios";
        try {
            ImagenQr qr = ContextoMashup.cliente().generarQr(ContextoMashup.acceso(peticion),
                    peticion.getParameter("idComercio"));
            destino += "?qr=" + qr.idQr();
        } catch (ExcepcionMashup e) {
            ContextoMashup.soloNegocio(e);
            ContextoMashup.guardarAviso(peticion, "error", e.getMessage());
        }
        respuesta.sendRedirect(destino);
    }
}
