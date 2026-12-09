package ec.edu.monster.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Movimiento con la descripción de su tipo y el nombre del empleado, para el reporte.
 * La cuenta de referencia solo existe en las transferencias; en el resto es null.
 */
public record MovimientoDetalleRespuesta(
        String codigoCuenta,
        int numeroMovimiento,
        LocalDate fecha,
        String tipoMovimiento,
        String accion,
        BigDecimal importe,
        String empleadoNombre,
        String cuentaReferencia) {
}
