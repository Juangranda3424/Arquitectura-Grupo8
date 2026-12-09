package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Cuenta de ahorro (tabla cuenta).
 */
public record Cuenta(
        String codigo,
        String codigoMoneda,
        BigDecimal saldo,
        String estado,
        int contadorMovimientos) {

    public static final String ESTADO_ACTIVO = "ACTIVO";
    public static final int LONGITUD_CODIGO = 8;

    public boolean estaActiva() {
        return ESTADO_ACTIVO.equals(estado);
    }
}
