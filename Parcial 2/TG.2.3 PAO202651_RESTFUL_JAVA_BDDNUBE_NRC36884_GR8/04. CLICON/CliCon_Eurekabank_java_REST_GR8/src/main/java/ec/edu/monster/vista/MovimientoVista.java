package ec.edu.monster.vista;

import java.util.List;

/**
 * Consulta de movimientos: pide la cuenta y dibuja la lista como una tabla de texto cuyas columnas se ajustan al
 * contenido. Recibe filas de texto ya formateadas por el controlador.
 */
public class MovimientoVista extends VistaBase {

    public String pedirCodigoCuenta() {
        return pedir(Textos.CODIGO_CUENTA);
    }

    /**
     * @param encabezado texto sobre la tabla
     * @param cantidad   texto con la cantidad de movimientos
     * @param columnas   títulos de las columnas
     * @param filas      una fila por movimiento, en el orden en que debe mostrarse; la última columna es opcional
     * @param columnaDerecha índice de la columna que se alinea a la derecha (los importes), o -1
     */
    public void mostrarMovimientos(String encabezado, String cantidad, String[] columnas, List<String[]> filas,
            int columnaDerecha) {
        int[] anchos = new int[columnas.length];
        for (int c = 0; c < columnas.length; c++) {
            anchos[c] = columnas[c].length();
            for (String[] fila : filas) {
                anchos[c] = Math.max(anchos[c], fila[c].length());
            }
        }
        mostrar("");
        mostrar(encabezado);
        mostrar(cantidad);
        mostrar("");
        mostrar(formatear(columnas, anchos, columnaDerecha));
        mostrar("-".repeat(formatear(columnas, anchos, columnaDerecha).length()));
        for (String[] fila : filas) {
            mostrar(formatear(fila, anchos, columnaDerecha));
        }
        mostrar("");
    }

    private static String formatear(String[] celdas, int[] anchos, int columnaDerecha) {
        StringBuilder linea = new StringBuilder();
        for (int c = 0; c < celdas.length; c++) {
            String formato = (c == columnaDerecha) ? "%" + anchos[c] + "s" : "%-" + anchos[c] + "s";
            linea.append(String.format(formato, celdas[c]));
            if (c < celdas.length - 1) {
                linea.append("  ");
            }
        }
        return linea.toString().stripTrailing();
    }
}
