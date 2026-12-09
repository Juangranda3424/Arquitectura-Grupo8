package ec.edu.monster.vista;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Lo que la página muestra en la tabla de movimientos: columnas, alineación y filas ya con el formato de presentación
 * (fecha {@code dd/MM/yyyy}, acción {@code Ingreso}/{@code Salida}, importe {@code $1,250.00}). La columna «Cuenta de
 * referencia» solo existe si algún movimiento la tiene. Las filas conservan el orden del servidor.
 *
 * Es una clase con getters, no un {@code record}: las expresiones EL de Payara 7 no ven los accesores de un {@code record}.
 */
public final class TablaMovimientos implements Serializable {

    private final List<String> columnas;
    private final List<Boolean> alDerecha;
    private final List<List<String>> filas;

    private TablaMovimientos(List<String> columnas, List<Boolean> alDerecha, List<List<String>> filas) {
        this.columnas = columnas;
        this.alDerecha = alDerecha;
        this.filas = filas;
    }

    public static TablaMovimientos de(List<FilaMovimiento> movimientos) {
        boolean conReferencia = movimientos.stream()
                .anyMatch(m -> m.cuentaReferencia() != null && !m.cuentaReferencia().isBlank());

        List<String> columnas = new ArrayList<>(List.of(Textos.NUMERO, Textos.FECHA, Textos.TIPO, Textos.ACCION,
                Textos.IMPORTE, Textos.EMPLEADO_COLUMNA));
        List<Boolean> alDerecha = new ArrayList<>(List.of(true, false, false, false, true, false));
        if (conReferencia) {
            columnas.add(Textos.CUENTA_REFERENCIA);
            alDerecha.add(false);
        }

        List<List<String>> filas = new ArrayList<>();
        for (FilaMovimiento m : movimientos) {
            List<String> fila = new ArrayList<>(List.of(valor(m.numero()), Formato.fecha(m.fecha()), valor(m.tipo()),
                    Formato.accion(m.accion()), Formato.moneda(m.importe()), valor(m.empleado())));
            if (conReferencia) {
                fila.add(valor(m.cuentaReferencia()));
            }
            filas.add(fila);
        }
        return new TablaMovimientos(columnas, alDerecha, filas);
    }

    public List<String> getColumnas() { return columnas; }
    public List<Boolean> getAlDerecha() { return alDerecha; }
    public List<List<String>> getFilas() { return filas; }

    private static String valor(String texto) {
        return texto == null ? "" : texto;
    }
}
