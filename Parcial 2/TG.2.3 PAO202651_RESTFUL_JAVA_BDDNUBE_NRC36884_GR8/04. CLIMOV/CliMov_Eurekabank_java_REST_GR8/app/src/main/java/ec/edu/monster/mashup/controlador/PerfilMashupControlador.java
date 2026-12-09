package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.modelo.PerfilCliente;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.servicios.BancaMashupServicio;
import ec.edu.monster.mashup.vista.TextosMashup;

import java.util.concurrent.Executor;

/** Perfil del cliente: se consulta al abrir la pantalla y se conserva mientras la pantalla viva (rotación). */
public class PerfilMashupControlador extends ControladorMashup<PerfilCliente> {

    private final BancaMashupServicio servicio;

    public PerfilMashupControlador(BancaMashupServicio servicio, SesionMashup sesion, Executor ejecutor) {
        super(ejecutor, sesion, null);
        this.servicio = servicio;
    }

    /** Consulta el perfil si todavía no se tiene (no repite la consulta al rotar la pantalla). */
    public void cargar() {
        if (actual() != null) {
            return;
        }
        ejecutar(TextosMashup.CONSULTANDO, servicio::perfil, this::libreCon);
    }
}
