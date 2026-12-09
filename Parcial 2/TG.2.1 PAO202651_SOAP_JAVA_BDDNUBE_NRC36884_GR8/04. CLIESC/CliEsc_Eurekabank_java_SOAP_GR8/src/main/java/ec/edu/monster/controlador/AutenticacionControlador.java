package ec.edu.monster.controlador;

import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.vista.LoginVista;
import ec.edu.monster.vista.Textos;

/**
 * Pantalla de acceso. Valida usuario y clave vacíos antes de llamar. En el login {@code AUTH-001} es una credencial
 * inválida (se muestra su mensaje), no una sesión caducada. No sabe a dónde se va después: avisa con {@code alAutenticar}.
 */
public class AutenticacionControlador extends ControladorBase {

    private final LoginVista vista;
    private final AutenticacionServicio servicio;
    private final Runnable alAutenticar;

    public AutenticacionControlador(LoginVista vista, AutenticacionServicio servicio, Runnable alAutenticar) {
        super(vista, null);
        this.vista = vista;
        this.servicio = servicio;
        this.alAutenticar = alAutenticar;
        vista.alIniciarSesion(this::iniciarSesion);
    }

    private void iniciarSesion() {
        if (estaOcupado()) {
            return;
        }
        vista.limpiarMarcas();
        String usuario = vista.getUsuario();
        String clave = vista.getClave();
        if (vacio(usuario)) {
            vista.marcarVacio(LoginVista.Campo.USUARIO);
            vista.mostrarError(Textos.campoObligatorio(Textos.USUARIO));
            return;
        }
        if (vacio(clave)) {
            vista.marcarVacio(LoginVista.Campo.CLAVE);
            vista.mostrarError(Textos.campoObligatorio(Textos.CLAVE));
            return;
        }
        ejecutar(Textos.INICIANDO_SESION, () -> servicio.iniciarSesion(usuario, clave), r -> {
            vista.limpiarClave();
            alAutenticar.run();
        });
    }

    /** Todo error del login se muestra con su mensaje; la clave se limpia y el usuario se conserva. */
    @Override
    void manejar(ExcepcionServicio e) {
        vista.limpiarClave();
        vista.mostrarError(e.getMessage());
        vista.enfocarUsuario();
    }
}
