namespace ec.edu.monster.dto;

/// <summary>
/// Respuesta de <c>realizarTransferencia</c>: el resultado de ambas cuentas. Los campos solo tienen valor si hubo éxito.
/// </summary>
public class RespuestaTransferenciaDto : RespuestaBaseDto
{
    public string? CuentaOrigen { get; set; }
    public string? CuentaDestino { get; set; }
    public string? Importe { get; set; }
    public string? SaldoAnteriorOrigen { get; set; }
    public string? SaldoNuevoOrigen { get; set; }
    public string? SaldoAnteriorDestino { get; set; }
    public string? SaldoNuevoDestino { get; set; }
    public string? NumeroMovimientoOrigen { get; set; }
    public string? NumeroMovimientoDestino { get; set; }
}
