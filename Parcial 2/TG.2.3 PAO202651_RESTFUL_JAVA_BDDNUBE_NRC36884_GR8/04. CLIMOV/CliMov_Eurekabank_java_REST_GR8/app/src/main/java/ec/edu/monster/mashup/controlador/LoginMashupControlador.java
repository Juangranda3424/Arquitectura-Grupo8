package ec.edu.monster.mashup.controlador;

import ec.edu.monster.controlador.ControladorBase;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.servicios.AutenticacionMashupServicio;
import ec.edu.monster.mashup.vista.TextosMashup;

import java.util.concurrent.Executor;

/**
 * Pantalla de acceso del Mashup. Valida usuario y contraseña vacíos antes de llamar. Los datos son «autenticado»: la
 * actividad pasa al panel cuando es {@code true}; ya lo es al abrir si la sesión del Mashup sigue activa (el proceso
 * no se cerró). Un error se muestra con el mensaje del servidor (credenciales incorrectas, demasiados intentos...).
 */
public class LoginMashupControlador extends ControladorBase<Boolean> {

    private final AutenticacionMashupServicio servicio;

    public LoginMashupControlador(AutenticacionMashupServicio servicio, SesionMashup sesion, Executor ejecutor) {
        super(ejecutor, sesion.estaActiva());
        this.servicio = servicio;
    }

    public void iniciarSesion(String usuario, String clave) {
        if (vacio(usuario) || vacio(clave)) {
            rechazar(TextosMashup.CAMPOS_VACIOS);
            return;
        }
        ejecutar(TextosMashup.INICIANDO_SESION, () -> servicio.iniciarSesion(usuario, clave), r -> libre(true));
    }

    /** Muestra un aviso que viene de otra pantalla (sesión cerrada o no válida) sin llamar al servidor. */
    public void avisar(String mensaje, boolean esError) {
        if (esError) {
            rechazar(mensaje);
        } else {
            informar(mensaje);
        }
    }
}
