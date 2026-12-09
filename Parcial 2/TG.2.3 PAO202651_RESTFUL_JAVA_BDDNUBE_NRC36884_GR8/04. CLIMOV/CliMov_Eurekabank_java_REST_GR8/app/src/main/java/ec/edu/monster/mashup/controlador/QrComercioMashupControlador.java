package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.modelo.ImagenQr;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.servicios.ComerciosMashupServicio;
import ec.edu.monster.mashup.vista.TextosMashup;

import java.util.concurrent.Executor;

/** Código QR de un comercio: la imagen que genera el servidor y el texto que codifica. Solo el administrador. */
public class QrComercioMashupControlador extends ControladorMashup<ImagenQr> {

    private final ComerciosMashupServicio servicio;

    public QrComercioMashupControlador(ComerciosMashupServicio servicio, SesionMashup sesion, Executor ejecutor) {
        super(ejecutor, sesion, null);
        this.servicio = servicio;
    }

    /** Consulta el código si todavía no se tiene (no repite la consulta al rotar la pantalla). */
    public void cargar(String idQr) {
        if (actual() != null) {
            return;
        }
        ejecutar(TextosMashup.CONSULTANDO, () -> servicio.qr(idQr), this::libreCon);
    }
}
