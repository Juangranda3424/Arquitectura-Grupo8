package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.DatosComercio;

import java.util.Collections;
import java.util.List;

/**
 * Lo que muestra la confirmación del pago, inmutable: el comercio identificado, las cuentas activas del cliente, la
 * clave de idempotencia de esta solicitud y, si el pago se confirmó, su referencia.
 */
public final class DatosConfirmacionPago {

    public final boolean cargado;
    public final String token;
    public final DatosComercio comercio;
    /** Solo las cuentas activas: son las únicas desde las que se puede pagar. */
    public final List<CuentaResumen> cuentas;
    /** Identifica esta solicitud ante el servidor: reintentar el envío nunca cobra dos veces. */
    public final String clave;
    /** Referencia del pago confirmado; {@code null} mientras no se haya pagado. */
    public final String referencia;

    DatosConfirmacionPago(boolean cargado, String token, DatosComercio comercio, List<CuentaResumen> cuentas,
            String clave, String referencia) {
        this.cargado = cargado;
        this.token = token;
        this.comercio = comercio;
        this.cuentas = Collections.unmodifiableList(cuentas);
        this.clave = clave;
        this.referencia = referencia;
    }

    static DatosConfirmacionPago vacio() {
        return new DatosConfirmacionPago(false, null, null, Collections.<CuentaResumen>emptyList(), null, null);
    }

    DatosConfirmacionPago pagado(String referencia) {
        return new DatosConfirmacionPago(cargado, token, comercio, cuentas, clave, referencia);
    }
}
