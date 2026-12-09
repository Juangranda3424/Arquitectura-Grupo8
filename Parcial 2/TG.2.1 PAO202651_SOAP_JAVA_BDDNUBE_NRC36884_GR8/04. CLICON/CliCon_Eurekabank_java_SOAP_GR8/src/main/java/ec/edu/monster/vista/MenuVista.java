package ec.edu.monster.vista;

import java.util.List;

/**
 * Menú principal: muestra el empleado de la sesión y las operaciones, con la numeración de la especificación
 * (1 Depósito, 2 Retiro, 3 Transferencia, 4 Consultar movimientos, 0 Cerrar sesión).
 */
public class MenuVista extends VistaBase {

    /**
     * @param empleado texto del empleado en sesión
     * @return 0 a 3 para la operación elegida, -1 si elige cerrar sesión
     */
    public int elegirOperacion(String empleado) {
        mostrarTitulo(Textos.TITULO_MENU);
        mostrar(empleado);
        return elegir("", List.of(Textos.OPCION_DEPOSITO, Textos.OPCION_RETIRO, Textos.OPCION_TRANSFERENCIA,
                Textos.OPCION_MOVIMIENTOS), Textos.CERRAR_SESION);
    }
}
