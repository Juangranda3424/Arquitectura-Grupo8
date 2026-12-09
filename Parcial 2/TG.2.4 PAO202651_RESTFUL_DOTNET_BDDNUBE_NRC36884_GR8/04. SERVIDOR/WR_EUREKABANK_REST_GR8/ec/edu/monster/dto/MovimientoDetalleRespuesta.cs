namespace ec.edu.monster.dto;

/// <summary>
/// Movimiento con la descripción de su tipo y el nombre del empleado, para el reporte.
/// La cuenta de referencia solo existe en las transferencias; en el resto es null.
/// </summary>
public record MovimientoDetalleRespuesta(
    string CodigoCuenta,
    int NumeroMovimiento,
    DateOnly Fecha,
    string TipoMovimiento,
    string Accion,
    decimal Importe,
    string EmpleadoNombre,
    string? CuentaReferencia);
