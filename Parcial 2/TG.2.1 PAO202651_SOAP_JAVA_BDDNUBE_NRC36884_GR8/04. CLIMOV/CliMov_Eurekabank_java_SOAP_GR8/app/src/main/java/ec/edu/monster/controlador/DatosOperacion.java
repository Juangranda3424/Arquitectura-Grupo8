package ec.edu.monster.controlador;

import ec.edu.monster.vista.DatosMovimiento;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Datos de una pantalla de operación (depósito, retiro, transferencia), inmutables: las tarjetas del último éxito
 * (una o dos, en el orden en que se muestran) y si la sesión dejó de ser válida, para que la actividad vuelva al login.
 */
public final class DatosOperacion {

    public final List<DatosMovimiento> tarjetas;
    public final boolean sesionNoValida;

    private DatosOperacion(List<DatosMovimiento> tarjetas, boolean sesionNoValida) {
        this.tarjetas = tarjetas;
        this.sesionNoValida = sesionNoValida;
    }

    static DatosOperacion vacio() {
        return new DatosOperacion(Collections.<DatosMovimiento>emptyList(), false);
    }

    static DatosOperacion con(DatosMovimiento... tarjetas) {
        return new DatosOperacion(Collections.unmodifiableList(Arrays.asList(tarjetas)), false);
    }

    static DatosOperacion conSesionNoValida() {
        return new DatosOperacion(Collections.<DatosMovimiento>emptyList(), true);
    }
}
