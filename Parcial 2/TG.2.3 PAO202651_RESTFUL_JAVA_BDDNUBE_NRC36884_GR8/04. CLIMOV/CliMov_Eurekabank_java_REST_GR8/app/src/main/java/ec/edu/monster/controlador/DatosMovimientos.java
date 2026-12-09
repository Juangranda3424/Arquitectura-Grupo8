package ec.edu.monster.controlador;

import ec.edu.monster.vista.FilaMovimiento;

import java.util.Collections;
import java.util.List;

/**
 * Datos de la pantalla de movimientos, inmutables: la cuenta consultada y sus movimientos en el orden del servidor (del
 * más reciente al más antiguo), y si la sesión dejó de ser válida, para que la actividad vuelva al login. Sin movimientos,
 * la lista está vacía.
 */
public final class DatosMovimientos {

    public final String cuenta;
    public final List<FilaMovimiento> filas;
    public final boolean sesionNoValida;

    private DatosMovimientos(String cuenta, List<FilaMovimiento> filas, boolean sesionNoValida) {
        this.cuenta = cuenta;
        this.filas = filas;
        this.sesionNoValida = sesionNoValida;
    }

    static DatosMovimientos vacio() {
        return new DatosMovimientos(null, Collections.<FilaMovimiento>emptyList(), false);
    }

    static DatosMovimientos con(String cuenta, List<FilaMovimiento> filas) {
        return new DatosMovimientos(cuenta, Collections.unmodifiableList(filas), false);
    }

    static DatosMovimientos conSesionNoValida() {
        return new DatosMovimientos(null, Collections.<FilaMovimiento>emptyList(), true);
    }
}
