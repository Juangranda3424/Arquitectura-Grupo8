package ec.edu.monster.controlador;

import androidx.lifecycle.ViewModel;

import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.vista.Textos;

/**
 * Menú principal. Saluda al empleado de la sesión y cierra la sesión; no llama al servidor (no hay estado «ocupado») y no
 * sabe qué pantalla sigue: la actividad decide a dónde ir.
 */
public class MenuControlador extends ViewModel {

    private final AutenticacionServicio autenticacion;
    private final Sesion sesion;

    public MenuControlador(AutenticacionServicio autenticacion, Sesion sesion) {
        this.autenticacion = autenticacion;
        this.sesion = sesion;
    }

    /** Sin sesión (p. ej. el sistema cerró el proceso) el menú no tiene sentido: la actividad vuelve al login. */
    public boolean haySesion() {
        return sesion.estaActiva();
    }

    public String saludo() {
        return Textos.saludo(sesion.getNombre(), sesion.getPaterno());
    }

    public void cerrarSesion() {
        autenticacion.cerrarSesion();
    }
}
