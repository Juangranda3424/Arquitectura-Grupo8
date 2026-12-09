namespace ec.edu.monster.dto;

/// <summary>
/// Resultado de un depósito o un retiro sobre una cuenta.
/// </summary>
public record OperacionCuentaRespuesta(
    string CodigoCuenta,
    decimal Importe,
    decimal SaldoAnterior,
    decimal SaldoNuevo,
    int NumeroMovimiento);
