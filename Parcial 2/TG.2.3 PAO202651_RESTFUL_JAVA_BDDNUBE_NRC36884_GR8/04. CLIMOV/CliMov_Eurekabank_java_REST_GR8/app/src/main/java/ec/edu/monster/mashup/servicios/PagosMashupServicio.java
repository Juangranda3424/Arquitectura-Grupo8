package ec.edu.monster.mashup.servicios;

import ec.edu.monster.mashup.api.ClienteMashup;
import ec.edu.monster.mashup.modelo.DatosComercio;
import ec.edu.monster.mashup.modelo.PagoDetalle;
import ec.edu.monster.mashup.modelo.SesionMashup;

import java.util.List;

/**
 * Pagos con código QR: identificar el comercio, pagar, comprobante e historial. Cada operación lleva las credenciales de
 * la sesión; las reglas (QR vigente, comercio activo, saldo, moneda, doble pago) las aplica el servidor y sus mensajes
 * llegan tal cual.
 */
public class PagosMashupServicio extends ServicioMashup {

    private final ClienteMashup cliente;

    public PagosMashupServicio(ClienteMashup cliente, SesionMashup sesion) {
        super(sesion);
        this.cliente = cliente;
    }

    /** Identifica el comercio de un código (el token ya normalizado). No ejecuta ningún pago. */
    public DatosComercio identificarComercio(String token) {
        return cliente.identificarComercio(acceso(), texto(token));
    }

    /**
     * Paga al comercio del código desde una cuenta propia.
     *
     * @param clave clave de idempotencia de esta solicitud: repetirla devuelve la misma referencia sin cobrar de nuevo
     * @return la referencia del pago
     */
    public String pagar(String idCuenta, String token, String importe, String clave) {
        return cliente.pagar(acceso(), texto(idCuenta), texto(token), texto(importe), texto(clave));
    }

    public PagoDetalle comprobante(String referencia) {
        return cliente.comprobante(acceso(), texto(referencia));
    }

    public List<PagoDetalle> historial() {
        return cliente.historialPagos(acceso());
    }
}
