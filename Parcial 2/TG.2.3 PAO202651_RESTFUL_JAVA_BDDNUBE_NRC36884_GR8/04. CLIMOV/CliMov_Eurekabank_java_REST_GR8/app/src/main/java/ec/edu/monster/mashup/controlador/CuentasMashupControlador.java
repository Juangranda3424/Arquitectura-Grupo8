package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.servicios.BancaMashupServicio;
import ec.edu.monster.mashup.vista.TextosMashup;

import java.util.List;
import java.util.concurrent.Executor;

/** Cuentas del cliente: se consultan al abrir la pantalla y se conservan mientras la pantalla viva (rotación). */
public class CuentasMashupControlador extends ControladorMashup<List<CuentaResumen>> {

    private final BancaMashupServicio servicio;

    public CuentasMashupControlador(BancaMashupServicio servicio, SesionMashup sesion, Executor ejecutor) {
        super(ejecutor, sesion, null);
        this.servicio = servicio;
    }

    /** Consulta las cuentas si todavía no se tienen (no repite la consulta al rotar la pantalla). */
    public void cargar() {
        if (actual() != null) {
            return;
        }
        ejecutar(TextosMashup.CONSULTANDO, servicio::cuentas, this::libreCon);
    }
}
