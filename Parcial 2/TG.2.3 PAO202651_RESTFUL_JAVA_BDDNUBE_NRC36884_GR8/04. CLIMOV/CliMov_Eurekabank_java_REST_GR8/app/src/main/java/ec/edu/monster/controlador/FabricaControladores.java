package ec.edu.monster.controlador;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.servicios.CuentaServicio;
import ec.edu.monster.servicios.MovimientoServicio;

import java.util.concurrent.Executors;

/**
 * Crea los controladores (ViewModel) inyectándoles los servicios compartidos de la aplicación y un ejecutor propio
 * ({@code Executors.newSingleThreadExecutor()}: lo cierra {@code ControladorBase.onCleared}).
 *
 * Por cada controlador nuevo, agregar un "if" en create(...). Si el controlador necesita un dato de la pantalla,
 * crear un método que devuelva su propia ViewModelProvider.Factory.
 *
 * @author: Frederick Tipán
 */
public class FabricaControladores implements ViewModelProvider.Factory {

    private final AutenticacionServicio autenticacion;
    private final CuentaServicio cuenta;
    private final MovimientoServicio movimiento;
    private final Sesion sesion;

    public FabricaControladores(AutenticacionServicio autenticacion, CuentaServicio cuenta,
            MovimientoServicio movimiento, Sesion sesion) {
        this.autenticacion = autenticacion;
        this.cuenta = cuenta;
        this.movimiento = movimiento;
        this.sesion = sesion;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> clase) {
        if (clase.isAssignableFrom(LoginControlador.class)) {
            return (T) new LoginControlador(autenticacion, sesion, Executors.newSingleThreadExecutor());
        }
        if (clase.isAssignableFrom(MenuControlador.class)) {
            return (T) new MenuControlador(autenticacion, sesion);
        }
        if (clase.isAssignableFrom(DepositoControlador.class)) {
            return (T) new DepositoControlador(cuenta, autenticacion, sesion, Executors.newSingleThreadExecutor());
        }
        if (clase.isAssignableFrom(RetiroControlador.class)) {
            return (T) new RetiroControlador(cuenta, autenticacion, sesion, Executors.newSingleThreadExecutor());
        }
        if (clase.isAssignableFrom(TransferenciaControlador.class)) {
            return (T) new TransferenciaControlador(cuenta, autenticacion, sesion, Executors.newSingleThreadExecutor());
        }
        if (clase.isAssignableFrom(MovimientoControlador.class)) {
            return (T) new MovimientoControlador(movimiento, autenticacion, sesion, Executors.newSingleThreadExecutor());
        }
        throw new IllegalArgumentException("Controlador desconocido: " + clase.getName());
    }
}
