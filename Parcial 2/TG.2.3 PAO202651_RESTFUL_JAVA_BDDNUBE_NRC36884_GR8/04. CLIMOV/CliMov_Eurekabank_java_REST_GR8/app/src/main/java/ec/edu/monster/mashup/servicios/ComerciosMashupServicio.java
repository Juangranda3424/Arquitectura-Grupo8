package ec.edu.monster.mashup.servicios;

import ec.edu.monster.mashup.api.ClienteMashup;
import ec.edu.monster.mashup.modelo.ComercioResumen;
import ec.edu.monster.mashup.modelo.ImagenQr;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.modelo.SolicitudComercio;

import java.util.List;

/**
 * Comercios y códigos QR (solo el administrador): lista, alta y generación del QR. El servidor verifica el rol y valida
 * los datos (RUC de 13 dígitos, correo, duplicados); sus mensajes llegan tal cual.
 */
public class ComerciosMashupServicio extends ServicioMashup {

    private final ClienteMashup cliente;

    public ComerciosMashupServicio(ClienteMashup cliente, SesionMashup sesion) {
        super(sesion);
        this.cliente = cliente;
    }

    public List<ComercioResumen> comercios() {
        return cliente.comercios(acceso());
    }

    /** Registra el comercio (con su titular y su cuenta receptora) y devuelve la lista actualizada. */
    public List<ComercioResumen> registrar(SolicitudComercio solicitud) {
        SolicitudComercio limpia = new SolicitudComercio(texto(solicitud.getNombre()), texto(solicitud.getRuc()),
                texto(solicitud.getDireccion()), texto(solicitud.getTelefono()), texto(solicitud.getCorreo()));
        return cliente.registrarComercio(acceso(), limpia);
    }

    /** El código QR vigente del comercio; si no tiene, el servidor crea uno. */
    public ImagenQr generarQr(String idComercio) {
        return cliente.generarQr(acceso(), texto(idComercio));
    }

    public ImagenQr qr(String idQr) {
        return cliente.qr(acceso(), texto(idQr));
    }
}
