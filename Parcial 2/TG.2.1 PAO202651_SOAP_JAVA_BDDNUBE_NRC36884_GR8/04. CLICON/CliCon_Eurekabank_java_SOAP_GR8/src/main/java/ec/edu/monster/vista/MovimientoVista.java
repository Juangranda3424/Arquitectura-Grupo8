package ec.edu.monster.vista;

import java.util.ArrayList;
import java.util.List;

/**
 * Consulta de movimientos: pide la cuenta y dibuja la lista como una tabla alineada con encabezado, columnas
 * ajustadas al contenido y la acción destacada como etiqueta verde (ingreso) o roja (salida). Recibe filas de texto ya
 * formateadas por el controlador.
 */
public class MovimientoVista extends VistaBase {

    public String pedirCodigoCuenta() {
        return pedir(Textos.CODIGO_CUENTA);
    }

    /**
     * @param encabezado     texto sobre la tabla
     * @param cantidad       texto con la cantidad de movimientos
     * @param columnas       títulos de las columnas
     * @param filas          una fila por movimiento, en el orden en que debe mostrarse; la última columna es opcional
     * @param columnaDerecha índice de la columna que se alinea a la derecha (los importes), o -1
     */
    public void mostrarMovimientos(String encabezado, String cantidad, String[] columnas, List<String[]> filas,
            int columnaDerecha) {
        Consola.titulo(encabezado);
        Consola.linea(cantidad);
        List<Consola.Celda[]> celdas = new ArrayList<>();
        for (String[] fila : filas) {
            Consola.Celda[] celdasFila = new Consola.Celda[columnas.length];
            for (int c = 0; c < columnas.length; c++) {
                celdasFila[c] = celda(c < fila.length ? fila[c] : "", columnas[c]);
            }
            celdas.add(celdasFila);
        }
        Consola.tabla(columnas, celdas, columnaDerecha);
    }

    /** La acción se muestra como etiqueta de color y el importe destacado; el resto, con el color de contenido. */
    private static Consola.Celda celda(String valor, String columna) {
        String texto = valor == null ? "" : valor;
        if (Textos.ACCION.equals(columna)) {
            if (Textos.ACCION_INGRESO.equalsIgnoreCase(texto)) {
                return Consola.Celda.con(" " + texto + " ", Consola.codigo(Tema.Rol.EXITO));
            }
            if (Textos.ACCION_SALIDA.equalsIgnoreCase(texto)) {
                return Consola.Celda.con(" " + texto + " ", Consola.codigo(Tema.Rol.ERROR));
            }
        }
        if (Textos.IMPORTE.equals(columna)) {
            return Consola.Celda.con(texto, Consola.codigoNegrita(Tema.Rol.TEXTO));
        }
        return Consola.Celda.de(texto);
    }
}
