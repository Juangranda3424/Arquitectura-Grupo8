namespace ec.edu.monster.dto;

/// <summary>
/// Respuesta de <c>realizarDeposito</c>. Los campos solo tienen valor si hubo éxito.
/// </summary>
public class RespuestaDepositoDto : RespuestaBaseDto
{
    public string? CodigoCuenta { get; set; }
    public string? Importe { get; set; }
    public string? SaldoAnterior { get; set; }
    public string? SaldoNuevo { get; set; }
    public string? NumeroMovimiento { get; set; }
}
