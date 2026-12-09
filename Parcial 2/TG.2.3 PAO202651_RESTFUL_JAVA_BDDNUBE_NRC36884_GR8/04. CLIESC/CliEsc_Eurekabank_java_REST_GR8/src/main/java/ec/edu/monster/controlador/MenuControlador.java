package ec.edu.monster.controlador;

import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.vista.MenuVista;
import java.util.function.Consumer;

/**
 * Menú principal. Saluda al empleado de la sesión y avisa qué operación se eligió o que se cerró la sesión; no sabe
 * qué pantalla sigue.
 */
public class MenuControlador {

    private final MenuVista vista;
    private final Sesion sesion;

    public MenuControlador(MenuVista vista, Sesion sesion, AutenticacionServicio autenticacion,
            Consumer<MenuVista.Opcion> alElegir, Runnable alCerrarSesion) {
        this.vista = vista;
        this.sesion = sesion;
        vista.alElegir(alElegir);
        vista.alCerrarSesion(() -> {
            autenticacion.cerrarSesion();
            alCerrarSesion.run();
        });
    }

    /** Refresca el saludo con los datos de la sesión (se llama al entrar al menú). */
    public void mostrarSaludo() {
        vista.mostrarSaludo(sesion.getNombre(), sesion.getPaterno());
    }
}
