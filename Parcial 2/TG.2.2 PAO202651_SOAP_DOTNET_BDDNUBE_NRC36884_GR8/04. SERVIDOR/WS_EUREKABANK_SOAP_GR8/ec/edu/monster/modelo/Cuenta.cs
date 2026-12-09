namespace ec.edu.monster.modelo;

/// <summary>
/// Cuenta de ahorro (tabla cuenta).
/// </summary>
public record Cuenta(
    string Codigo,
    string CodigoMoneda,
    decimal Saldo,
    string Estado,
    int ContadorMovimientos)
{
    public const string EstadoActivo = "ACTIVO";
    public const int LongitudCodigo = 8;

    public bool EstaActiva() => EstadoActivo == Estado;
}
