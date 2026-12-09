package ec.edu.monster.controlador;

import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.vista.AutenticacionVista;
import ec.edu.monster.vista.Textos;

/** Inicio y cierre de sesión. */
public class AutenticacionControlador extends ControladorBase {

    private final AutenticacionVista vista;
    private final AutenticacionServicio servicio;

    public AutenticacionControlador(AutenticacionVista vista, AutenticacionServicio servicio) {
        super(vista);
        this.vista = vista;
        this.servicio = servicio;
    }

    /** Portada de arranque (arte ASCII); se invoca una vez antes del bucle. */
    public void mostrarPortada() {
        vista.mostrarPortada();
    }

    /** Pantalla de inicio: iniciar sesión o salir. */
    public Resultado iniciar() {
        if (vista.elegirInicio() < 0) {
            return Resultado.SALIR;
        }
        vista.mostrarFormulario();
        String usuario = vista.pedirUsuario();
        if (vacio(usuario)) {
            return fallo(Textos.campoObligatorio(Textos.USUARIO));
        }
        String clave = vista.pedirClave();
        if (vacio(clave)) {
            return fallo(Textos.campoObligatorio(Textos.CLAVE));
        }
        vista.mostrar(Textos.INICIANDO_SESION);
        try {
            servicio.iniciarSesion(usuario, clave);
            return Resultado.SESION_INICIADA;
        } catch (ExcepcionServicio e) {
            return fallo(e.getMessage());
        } catch (RuntimeException e) {
            return fallo(Textos.ERROR_INESPERADO);
        }
    }

    public Resultado cerrarSesion() {
        servicio.cerrarSesion();
        vista.mostrarExito(Textos.SESION_CERRADA);
        return Resultado.SESION_CERRADA;
    }

    /** Limpia la sesión y avisa que debe iniciar de nuevo (AUTH-001 durante una operación). */
    public Resultado sesionNoValida() {
        servicio.cerrarSesion();
        vista.mostrarError(Textos.SESION_NO_VALIDA);
        return Resultado.SESION_CERRADA;
    }

    /** Un login fallido no pausa: vuelve directo al inicio con el mensaje a la vista. */
    private Resultado fallo(String mensaje) {
        vista.mostrarError(mensaje);
        return Resultado.SESION_NO_INICIADA;
    }
}
