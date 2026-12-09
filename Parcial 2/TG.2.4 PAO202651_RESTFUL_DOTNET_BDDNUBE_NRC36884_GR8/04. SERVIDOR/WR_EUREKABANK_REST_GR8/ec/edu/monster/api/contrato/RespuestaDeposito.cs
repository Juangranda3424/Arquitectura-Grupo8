using System.Text.Json.Serialization;

namespace ec.edu.monster.api.contrato;

/// <summary>
/// Respuesta de un depósito. Los campos propios solo existen si hubo éxito.
/// </summary>
public class RespuestaDeposito : RespuestaBase
{
    [JsonPropertyName("codigoCuenta"), JsonPropertyOrder(1)] public string? CodigoCuenta { get; private set; }
    [JsonPropertyName("importe"), JsonPropertyOrder(2)] public string? Importe { get; private set; }
    [JsonPropertyName("saldoAnterior"), JsonPropertyOrder(3)] public string? SaldoAnterior { get; private set; }
    [JsonPropertyName("saldoNuevo"), JsonPropertyOrder(4)] public string? SaldoNuevo { get; private set; }
    [JsonPropertyName("numeroMovimiento"), JsonPropertyOrder(5)] public string? NumeroMovimiento { get; private set; }

    public void CargarDatos(string codigoCuenta, string importe, string saldoAnterior,
        string saldoNuevo, string numeroMovimiento)
    {
        CodigoCuenta = codigoCuenta;
        Importe = importe;
        SaldoAnterior = saldoAnterior;
        SaldoNuevo = saldoNuevo;
        NumeroMovimiento = numeroMovimiento;
    }
}
