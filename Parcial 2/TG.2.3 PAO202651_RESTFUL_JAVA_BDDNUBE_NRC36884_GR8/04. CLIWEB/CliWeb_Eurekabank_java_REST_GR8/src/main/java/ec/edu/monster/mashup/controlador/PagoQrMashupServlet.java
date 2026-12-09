package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.api.AccesoMashup;
import ec.edu.monster.mashup.api.ClienteMashup;
import ec.edu.monster.mashup.api.ExcepcionMashup;
import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.TokenQr;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Identifica el comercio del código leído y muestra el formulario de confirmación. No ejecuta ningún pago. */
@WebServlet(name = "PagoQrMashupServlet", urlPatterns = "/mashup/pago/qr")
public class PagoQrMashupServlet extends ServletMashup {

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        ContextoMashup.recuperarAviso(peticion, "error");
        ContextoMashup.recuperarAviso(peticion, "importe");
        AccesoMashup acceso = ContextoMashup.acceso(peticion);
        ClienteMashup cliente = ContextoMashup.cliente();
        try {
            String token = TokenQr.leer(peticion.getParameter("token"));
            if (token == null) {
                throw new ExcepcionMashup("DATA-001", TokenQr.TOKEN_INVALIDO);
            }
            peticion.setAttribute("comercio", cliente.identificarComercio(acceso, token));
            peticion.setAttribute("token", token);
            peticion.setAttribute("cuentas", cliente.cuentas(acceso).stream().filter(CuentaResumen::isActiva).toList());
            peticion.setAttribute("clave", SolicitudesPago.emitir(peticion.getSession(), token));
            ContextoMashup.mostrar(peticion, respuesta, "confirmar-pago");
        } catch (ExcepcionMashup e) {
            ContextoMashup.soloNegocio(e);
            peticion.setAttribute("error", e.getMessage());
            ContextoMashup.mostrar(peticion, respuesta, "pago-qr");
        }
    }
}
