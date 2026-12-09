using System.Text.Json.Serialization;

namespace ec.edu.monster.api.contrato;

/// <summary>
/// Respuesta de una transferencia. Los campos propios solo existen si hubo éxito.
/// </summary>
public class RespuestaTransferencia : RespuestaBase
{
    [JsonPropertyName("cuentaOrigen"), JsonPropertyOrder(1)] public string? CuentaOrigen { get; private set; }
    [JsonPropertyName("cuentaDestino"), JsonPropertyOrder(2)] public string? CuentaDestino { get; private set; }
    [JsonPropertyName("importe"), JsonPropertyOrder(3)] public string? Importe { get; private set; }
    [JsonPropertyName("saldoAnteriorOrigen"), JsonPropertyOrder(4)] public string? SaldoAnteriorOrigen { get; private set; }
    [JsonPropertyName("saldoNuevoOrigen"), JsonPropertyOrder(5)] public string? SaldoNuevoOrigen { get; private set; }
    [JsonPropertyName("saldoAnteriorDestino"), JsonPropertyOrder(6)] public string? SaldoAnteriorDestino { get; private set; }
    [JsonPropertyName("saldoNuevoDestino"), JsonPropertyOrder(7)] public string? SaldoNuevoDestino { get; private set; }
    [JsonPropertyName("numeroMovimientoOrigen"), JsonPropertyOrder(8)] public string? NumeroMovimientoOrigen { get; private set; }
    [JsonPropertyName("numeroMovimientoDestino"), JsonPropertyOrder(9)] public string? NumeroMovimientoDestino { get; private set; }

    public void CargarDatos(string cuentaOrigen, string cuentaDestino, string importe,
        string saldoAnteriorOrigen, string saldoNuevoOrigen, string saldoAnteriorDestino,
        string saldoNuevoDestino, string numeroMovimientoOrigen, string numeroMovimientoDestino)
    {
        CuentaOrigen = cuentaOrigen;
        CuentaDestino = cuentaDestino;
        Importe = importe;
        SaldoAnteriorOrigen = saldoAnteriorOrigen;
        SaldoNuevoOrigen = saldoNuevoOrigen;
        SaldoAnteriorDestino = saldoAnteriorDestino;
        SaldoNuevoDestino = saldoNuevoDestino;
        NumeroMovimientoOrigen = numeroMovimientoOrigen;
        NumeroMovimientoDestino = numeroMovimientoDestino;
    }
}
