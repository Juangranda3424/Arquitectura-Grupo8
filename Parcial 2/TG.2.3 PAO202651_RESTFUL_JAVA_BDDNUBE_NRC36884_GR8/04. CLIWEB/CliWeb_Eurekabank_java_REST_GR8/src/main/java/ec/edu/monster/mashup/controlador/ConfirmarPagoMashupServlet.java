package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.api.ExcepcionMashup;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Confirma el pago con la clave de idempotencia que este servidor emitió para el código mostrado. Con una clave ajena o
 * vencida no se llama al servidor; repetir el envío con la misma clave devuelve el mismo comprobante sin cobrar de nuevo.
 */
@WebServlet(name = "ConfirmarPagoMashupServlet", urlPatterns = "/mashup/pago/confirmar")
public class ConfirmarPagoMashupServlet extends ServletMashup {

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        String token = peticion.getParameter("token");
        String clave = peticion.getParameter("clave");
        String importe = peticion.getParameter("importe");
        String destino;
        try {
            if (!SolicitudesPago.esValida(peticion.getSession(), clave, token)) {
                throw new ExcepcionMashup("DATA-001",
                        "La solicitud de pago expiró. Revise los datos y confirme otra vez");
            }
            String referencia = ContextoMashup.cliente().pagar(ContextoMashup.acceso(peticion),
                    peticion.getParameter("idCuenta"), token, importe, clave);
            destino = "/pago/comprobante?referencia=" + codificar(referencia);
        } catch (ExcepcionMashup e) {
            ContextoMashup.soloNegocio(e);
            ContextoMashup.guardarAviso(peticion, "error", e.getMessage());
            ContextoMashup.guardarAviso(peticion, "importe", importe);
            destino = "/pago/qr?token=" + codificar(token == null ? "" : token);
        }
        respuesta.sendRedirect(peticion.getContextPath() + ContextoMashup.BASE + destino);
    }

    private static String codificar(String texto) {
        return URLEncoder.encode(texto, StandardCharsets.UTF_8);
    }
}
