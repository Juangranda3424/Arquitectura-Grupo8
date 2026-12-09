namespace ec.edu.monster.dto;

/// <summary>
/// Resultado de una transferencia entre dos cuentas.
/// </summary>
public record TransferenciaRespuesta(
    string CuentaOrigen,
    string CuentaDestino,
    decimal Importe,
    decimal SaldoAnteriorOrigen,
    decimal SaldoNuevoOrigen,
    decimal SaldoAnteriorDestino,
    decimal SaldoNuevoDestino,
    int NumeroMovimientoOrigen,
    int NumeroMovimientoDestino);
