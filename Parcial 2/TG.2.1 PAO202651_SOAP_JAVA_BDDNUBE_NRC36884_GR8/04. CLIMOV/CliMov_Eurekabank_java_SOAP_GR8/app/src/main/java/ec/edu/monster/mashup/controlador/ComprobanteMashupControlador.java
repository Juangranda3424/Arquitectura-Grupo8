package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.modelo.PagoDetalle;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.servicios.PagosMashupServicio;
import ec.edu.monster.mashup.vista.TextosMashup;

import java.util.concurrent.Executor;

/**
 * Comprobante de un pago (comprobante.jsp del Mashup web). Se arma con lo guardado en el servidor, nunca con lo que escribió el
 * usuario; un comprobante ajeno o inexistente se responde igual.
 */
public class ComprobanteMashupControlador extends ControladorMashup<PagoDetalle> {

    private final PagosMashupServicio pagos;

    public ComprobanteMashupControlador(PagosMashupServicio pagos, SesionMashup sesion, Executor ejecutor) {
        super(ejecutor, sesion, null);
        this.pagos = pagos;
    }

    /** Consulta el comprobante si todavía no se tiene (no repite la consulta al rotar la pantalla). */
    public void cargar(String referencia) {
        if (actual() != null) {
            return;
        }
        ejecutar(TextosMashup.CONSULTANDO, () -> pagos.comprobante(referencia), this::libreCon);
    }
}
