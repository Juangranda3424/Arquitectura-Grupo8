package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.modelo.AgenciaMapa;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.servicios.AgenciasMashupServicio;
import ec.edu.monster.mashup.vista.TextosMashup;

import java.util.List;
import java.util.concurrent.Executor;

/**
 * Agencias y rutas (agencias.jsp del Mashup web). Pide las agencias al servidor al abrir la pantalla y las conserva mientras
 * la pantalla viva; la vista las entrega a la página del mapa. Si la consulta falla se muestra el mensaje y al volver a abrir la
 * pantalla se reintenta.
 */
public class AgenciasMashupControlador extends ControladorMashup<List<AgenciaMapa>> {

    private final AgenciasMashupServicio servicio;

    public AgenciasMashupControlador(AgenciasMashupServicio servicio, SesionMashup sesion, Executor ejecutor) {
        super(ejecutor, sesion, null);
        this.servicio = servicio;
    }

    /** Consulta las agencias si todavía no se tienen (no repite la consulta al rotar la pantalla). */
    public void cargar() {
        if (actual() != null) {
            return;
        }
        ejecutar(TextosMashup.CONSULTANDO, servicio::agencias, this::libreCon);
    }
}
