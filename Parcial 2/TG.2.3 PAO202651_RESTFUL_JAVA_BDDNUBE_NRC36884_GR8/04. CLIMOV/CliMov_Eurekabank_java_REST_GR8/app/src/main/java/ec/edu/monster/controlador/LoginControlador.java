package ec.edu.monster.controlador;

import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.vista.Textos;

import java.util.concurrent.Executor;

/**
 * Pantalla de acceso. Valida usuario y clave vacíos antes de llamar, en ese orden. En el login {@code AUTH-001} es una
 * credencial inválida (se muestra su mensaje), no una sesión caducada. Los datos son «autenticado»: la actividad pasa
 * al menú cuando es {@code true}; ya lo es al abrir la aplicación si la sesión sigue activa (el proceso no se cerró).
 */
public class LoginControlador extends ControladorBase<Boolean> {

    private final AutenticacionServicio servicio;

    public LoginControlador(AutenticacionServicio servicio, Sesion sesion, Executor ejecutor) {
        super(ejecutor, sesion.estaActiva());
        this.servicio = servicio;
    }

    public void iniciarSesion(String usuario, String clave) {
        if (vacio(usuario)) {
            rechazar(Textos.campoObligatorio(Textos.USUARIO));
            return;
        }
        if (vacio(clave)) {
            rechazar(Textos.campoObligatorio(Textos.CLAVE));
            return;
        }
        ejecutar(Textos.INICIANDO_SESION, () -> servicio.iniciarSesion(usuario, clave), r -> libre(true));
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
