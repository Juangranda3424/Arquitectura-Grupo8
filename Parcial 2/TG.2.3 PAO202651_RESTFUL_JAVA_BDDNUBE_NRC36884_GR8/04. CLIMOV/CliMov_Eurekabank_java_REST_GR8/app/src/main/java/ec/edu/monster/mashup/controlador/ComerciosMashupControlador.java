package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.modelo.ComercioResumen;
import ec.edu.monster.mashup.modelo.ImagenQr;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.modelo.SolicitudComercio;
import ec.edu.monster.mashup.servicios.ComerciosMashupServicio;
import ec.edu.monster.mashup.vista.TextosMashup;

import java.util.List;
import java.util.concurrent.Executor;

/**
 * Comercios del administrador (comercios.jsp del Mashup web): lista, alta y generación de códigos QR. Un alta correcta
 * muestra el mensaje de éxito y la lista actualizada; si falla, se conserva lo escrito y se muestra el mensaje del servidor.
 * Generar el QR de un comercio deja el identificador del código para que la vista lo muestre.
 */
public class ComerciosMashupControlador extends ControladorMashup<DatosComerciosMashup> {

    private final ComerciosMashupServicio servicio;

    public ComerciosMashupControlador(ComerciosMashupServicio servicio, SesionMashup sesion, Executor ejecutor) {
        super(ejecutor, sesion, DatosComerciosMashup.vacio());
        this.servicio = servicio;
    }

    /** Carga la lista al abrir la pantalla; no se repite al rotar. */
    public void abrir() {
        if (actual().cargado) {
            return;
        }
        ejecutar(TextosMashup.CONSULTANDO, servicio::comercios,
                lista -> libreCon(new DatosComerciosMashup(true, lista, 0, null)));
    }

    /** Registra un comercio con los datos del formulario; el servidor valida cada campo. */
    public void registrar(SolicitudComercio solicitud) {
        DatosComerciosMashup previo = actual();
        ejecutar(TextosMashup.PROCESANDO, () -> servicio.registrar(solicitud),
                lista -> exitoCon(new DatosComerciosMashup(true, lista, previo.registros + 1, null),
                        TextosMashup.COMERCIO_REGISTRADO));
    }

    /** Genera (o recupera) el QR vigente del comercio y actualiza la lista, que ya lo muestra con «Ver QR». */
    public void generarQr(String idComercio) {
        DatosComerciosMashup previo = actual();
        ejecutar(TextosMashup.PROCESANDO, () -> {
            ImagenQr qr = servicio.generarQr(idComercio);
            List<ComercioResumen> lista = servicio.comercios();
            return new DatosComerciosMashup(true, lista, previo.registros, qr.getIdQr());
        }, this::libreCon);
    }

    @Override
    protected DatosComerciosMashup alFallar(DatosComerciosMashup valor) {
        return valor.sinQrParaAbrir();
    }
}
