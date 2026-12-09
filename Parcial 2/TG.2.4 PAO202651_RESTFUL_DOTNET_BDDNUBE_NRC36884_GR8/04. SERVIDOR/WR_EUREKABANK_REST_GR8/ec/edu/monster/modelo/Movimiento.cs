namespace ec.edu.monster.modelo;

/// <summary>
/// Movimiento de una cuenta (tabla movimiento).
/// La cuenta de referencia solo existe en las transferencias; en el resto es null.
/// </summary>
public record Movimiento(
    string CodigoCuenta,
    int Numero,
    DateOnly Fecha,
    string CodigoEmpleado,
    string CodigoTipo,
    decimal Importe,
    string? CuentaReferencia)
{
    public const string TipoDeposito = "003";
    public const string TipoRetiro = "004";
    public const string TipoTransferenciaIngreso = "008";
    public const string TipoTransferenciaSalida = "009";
}
