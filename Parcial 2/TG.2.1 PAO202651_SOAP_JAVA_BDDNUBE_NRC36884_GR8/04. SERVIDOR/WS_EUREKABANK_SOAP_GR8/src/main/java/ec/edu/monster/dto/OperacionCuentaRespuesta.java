package ec.edu.monster.dto;

import java.math.BigDecimal;

/**
 * Resultado de un depósito o un retiro sobre una cuenta.
 */
public record OperacionCuentaRespuesta(
        String codigoCuenta,
        BigDecimal importe,
        BigDecimal saldoAnterior,
        BigDecimal saldoNuevo,
        int numeroMovimiento) {
}
