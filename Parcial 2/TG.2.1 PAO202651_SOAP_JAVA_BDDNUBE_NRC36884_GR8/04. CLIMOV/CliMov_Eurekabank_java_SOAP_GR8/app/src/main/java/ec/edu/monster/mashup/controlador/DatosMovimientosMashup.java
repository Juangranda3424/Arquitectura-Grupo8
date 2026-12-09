package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.MovimientoDetalle;
import ec.edu.monster.mashup.modelo.ResultadoOperacion;

import java.util.Collections;
import java.util.List;

/**
 * Lo que muestra la pantalla de movimientos, inmutable: las cuentas del cliente, la seleccionada con su historial y, si
 * la última operación fue un depósito o un retiro, su tarjeta de resultado.
 */
public final class DatosMovimientosMashup {

    public final boolean cargado;
    public final List<CuentaResumen> cuentas;
    /** {@code null} si el cliente no tiene cuentas. */
    public final CuentaResumen seleccionada;
    public final List<MovimientoDetalle> movimientos;
    /** Tarjeta del último depósito o retiro; {@code null} si no hay. */
    public final ResultadoOperacion resultado;

    DatosMovimientosMashup(boolean cargado, List<CuentaResumen> cuentas, CuentaResumen seleccionada,
            List<MovimientoDetalle> movimientos, ResultadoOperacion resultado) {
        this.cargado = cargado;
        this.cuentas = Collections.unmodifiableList(cuentas);
        this.seleccionada = seleccionada;
        this.movimientos = Collections.unmodifiableList(movimientos);
        this.resultado = resultado;
    }

    static DatosMovimientosMashup vacio() {
        return new DatosMovimientosMashup(false, Collections.<CuentaResumen>emptyList(), null,
                Collections.<MovimientoDetalle>emptyList(), null);
    }

    DatosMovimientosMashup sinResultado() {
        return new DatosMovimientosMashup(cargado, cuentas, seleccionada, movimientos, null);
    }
}
