package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Movimiento de una cuenta (tabla movimiento).
 * La cuenta de referencia solo existe en las transferencias; en el resto es null.
 */
public record Movimiento(
        String codigoCuenta,
        int numero,
        LocalDate fecha,
        String codigoEmpleado,
        String codigoTipo,
        BigDecimal importe,
        String cuentaReferencia) {

    public static final String TIPO_DEPOSITO = "003";
    public static final String TIPO_RETIRO = "004";
    public static final String TIPO_TRANSFERENCIA_INGRESO = "008";
    public static final String TIPO_TRANSFERENCIA_SALIDA = "009";
}
