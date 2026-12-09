package ec.edu.monster.dto;

import java.math.BigDecimal;

/**
 * Resultado de una transferencia entre dos cuentas.
 */
public record TransferenciaRespuesta(
        String cuentaOrigen,
        String cuentaDestino,
        BigDecimal importe,
        BigDecimal saldoAnteriorOrigen,
        BigDecimal saldoNuevoOrigen,
        BigDecimal saldoAnteriorDestino,
        BigDecimal saldoNuevoDestino,
        int numeroMovimientoOrigen,
        int numeroMovimientoDestino) {
}
