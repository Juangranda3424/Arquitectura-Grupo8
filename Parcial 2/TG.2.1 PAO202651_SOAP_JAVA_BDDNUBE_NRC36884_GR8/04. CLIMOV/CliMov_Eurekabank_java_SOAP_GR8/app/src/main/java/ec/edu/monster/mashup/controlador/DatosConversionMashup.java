package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.modelo.Conversion;
import ec.edu.monster.mashup.modelo.CuentaResumen;

import java.util.Collections;
import java.util.List;

/**
 * Lo que muestra la pantalla de conversión, inmutable: las cuentas del cliente, la cuenta cuyo saldo se convirtió (si la
 * conversión fue de una cuenta) y el último resultado.
 */
public final class DatosConversionMashup {

    public final boolean cargado;
    public final List<CuentaResumen> cuentas;
    /** Cuenta cuyo saldo se muestra; {@code null} si la conversión no fue de una cuenta. */
    public final CuentaResumen seleccionada;
    /** Último resultado; {@code null} si no hay o la consulta falló. */
    public final Conversion conversion;

    DatosConversionMashup(boolean cargado, List<CuentaResumen> cuentas, CuentaResumen seleccionada,
            Conversion conversion) {
        this.cargado = cargado;
        this.cuentas = Collections.unmodifiableList(cuentas);
        this.seleccionada = seleccionada;
        this.conversion = conversion;
    }

    static DatosConversionMashup vacio() {
        return new DatosConversionMashup(false, Collections.<CuentaResumen>emptyList(), null, null);
    }

    DatosConversionMashup sinConversion() {
        return new DatosConversionMashup(cargado, cuentas, null, null);
    }
}
