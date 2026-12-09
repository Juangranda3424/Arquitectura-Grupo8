using System.Text.Json.Serialization;

namespace ec.edu.monster.api.contrato;

public class MovimientoDetalle
{
    [JsonPropertyName("codigoCuenta"), JsonPropertyOrder(1)] public string? CodigoCuenta { get; private set; }
    [JsonPropertyName("numeroMovimiento"), JsonPropertyOrder(2)] public string? NumeroMovimiento { get; private set; }
    [JsonPropertyName("fecha"), JsonPropertyOrder(3)] public string? Fecha { get; private set; }
    [JsonPropertyName("tipoMovimiento"), JsonPropertyOrder(4)] public string? TipoMovimiento { get; private set; }
    [JsonPropertyName("accion"), JsonPropertyOrder(5)] public string? Accion { get; private set; }
    [JsonPropertyName("importe"), JsonPropertyOrder(6)] public string? Importe { get; private set; }
    [JsonPropertyName("empleadoNombre"), JsonPropertyOrder(7)] public string? EmpleadoNombre { get; private set; }
    [JsonPropertyName("cuentaReferencia"), JsonPropertyOrder(8)] public string? CuentaReferencia { get; private set; }

    public MovimientoDetalle(string codigoCuenta, string numeroMovimiento, string fecha,
        string tipoMovimiento, string accion, string importe, string empleadoNombre,
        string? cuentaReferencia)
    {
        CodigoCuenta = codigoCuenta;
        NumeroMovimiento = numeroMovimiento;
        Fecha = fecha;
        TipoMovimiento = tipoMovimiento;
        Accion = accion;
        Importe = importe;
        EmpleadoNombre = empleadoNombre;
        CuentaReferencia = cuentaReferencia;
    }
}
