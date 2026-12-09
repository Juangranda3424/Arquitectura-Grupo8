package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.modelo.PagoDetalle;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.servicios.PagosMashupServicio;
import ec.edu.monster.mashup.vista.TextosMashup;

import java.util.List;
import java.util.concurrent.Executor;

/** Historial de pagos con QR del cliente (historial-pagos.jsp del Mashup web), del más reciente al más antiguo. */
public class HistorialPagosMashupControlador extends ControladorMashup<List<PagoDetalle>> {

    private final PagosMashupServicio pagos;

    public HistorialPagosMashupControlador(PagosMashupServicio pagos, SesionMashup sesion, Executor ejecutor) {
        super(ejecutor, sesion, null);
        this.pagos = pagos;
    }

    /** Consulta el historial si todavía no se tiene (no repite la consulta al rotar la pantalla). */
    public void cargar() {
        if (actual() != null) {
            return;
        }
        ejecutar(TextosMashup.CONSULTANDO, pagos::historial, this::libreCon);
    }
}
