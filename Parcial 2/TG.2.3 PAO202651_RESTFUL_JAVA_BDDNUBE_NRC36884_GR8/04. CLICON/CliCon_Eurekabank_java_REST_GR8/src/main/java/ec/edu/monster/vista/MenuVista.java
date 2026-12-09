package ec.edu.monster.vista;

import java.util.List;

/**
 * Menú principal: muestra la tarjeta del empleado en sesión y las operaciones, con la numeración de la especificación
 * (1 Depósito, 2 Retiro, 3 Transferencia, 4 Consultar movimientos, 0 Cerrar sesión). La opción 5 cambia el tema
 * claro/oscuro y no es una operación: se resuelve dentro de la vista.
 */
public class MenuVista extends VistaBase {

    /**
     * @param empleado texto del empleado en sesión
     * @return 0 a 3 para la operación elegida, -1 si elige cerrar sesión
     */
    public int elegirOperacion(String empleado) {
        Marca.sesion(empleado);
        while (true) {
            int opcion = elegir(Textos.TITULO_MENU, List.of(Textos.OPCION_DEPOSITO, Textos.OPCION_RETIRO,
                    Textos.OPCION_TRANSFERENCIA, Textos.OPCION_MOVIMIENTOS, Textos.OPCION_TEMA), Textos.CERRAR_SESION);
            if (opcion == 4) {
                Consola.cambiarTema();
                Marca.portada();
                mostrarExito(Marca.temaActual());
                Marca.sesion(empleado);
                continue;
            }
            return opcion;
        }
    }
}
