using System.Runtime.Serialization;

namespace ec.edu.monster.ws.contrato;

/// <summary>
/// Respuesta de un depósito. Los campos propios solo existen si hubo éxito.
/// </summary>
[DataContract(Name = "RespuestaDeposito", Namespace = ConvencionSoap.Tns)]
public class RespuestaDeposito : RespuestaBase
{
    [DataMember(Name = "codigoCuenta", Order = 0, EmitDefaultValue = false)] public string? CodigoCuenta { get; private set; }
    [DataMember(Name = "importe", Order = 1, EmitDefaultValue = false)] public string? Importe { get; private set; }
    [DataMember(Name = "saldoAnterior", Order = 2, EmitDefaultValue = false)] public string? SaldoAnterior { get; private set; }
    [DataMember(Name = "saldoNuevo", Order = 3, EmitDefaultValue = false)] public string? SaldoNuevo { get; private set; }
    [DataMember(Name = "numeroMovimiento", Order = 4, EmitDefaultValue = false)] public string? NumeroMovimiento { get; private set; }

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
