package ec.edu.monster.controlador;

import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.vista.MenuVista;
import ec.edu.monster.vista.Textos;

/** Menú principal: traduce la elección del usuario a una {@link OpcionMenu}. */
public class MenuControlador {

    private final MenuVista vista;
    private final Sesion sesion;

    public MenuControlador(MenuVista vista, Sesion sesion) {
        this.vista = vista;
        this.sesion = sesion;
    }

    public OpcionMenu elegir() {
        String empleado = Textos.saludo(sesion.getNombre(), sesion.getPaterno());
        return switch (vista.elegirOperacion(empleado)) {
            case 0 -> OpcionMenu.DEPOSITO;
            case 1 -> OpcionMenu.RETIRO;
            case 2 -> OpcionMenu.TRANSFERENCIA;
            case 3 -> OpcionMenu.MOVIMIENTOS;
            default -> OpcionMenu.CERRAR_SESION;
        };
    }
}
