using System.Runtime.Serialization;

namespace ec.edu.monster.ws.contrato;

/// <summary>
/// Respuesta de una transferencia. Los campos propios solo existen si hubo éxito.
/// </summary>
[DataContract(Name = "RespuestaTransferencia", Namespace = ConvencionSoap.Tns)]
public class RespuestaTransferencia : RespuestaBase
{
    [DataMember(Name = "cuentaOrigen", Order = 0, EmitDefaultValue = false)] public string? CuentaOrigen { get; private set; }
    [DataMember(Name = "cuentaDestino", Order = 1, EmitDefaultValue = false)] public string? CuentaDestino { get; private set; }
    [DataMember(Name = "importe", Order = 2, EmitDefaultValue = false)] public string? Importe { get; private set; }
    [DataMember(Name = "saldoAnteriorOrigen", Order = 3, EmitDefaultValue = false)] public string? SaldoAnteriorOrigen { get; private set; }
    [DataMember(Name = "saldoNuevoOrigen", Order = 4, EmitDefaultValue = false)] public string? SaldoNuevoOrigen { get; private set; }
    [DataMember(Name = "saldoAnteriorDestino", Order = 5, EmitDefaultValue = false)] public string? SaldoAnteriorDestino { get; private set; }
    [DataMember(Name = "saldoNuevoDestino", Order = 6, EmitDefaultValue = false)] public string? SaldoNuevoDestino { get; private set; }
    [DataMember(Name = "numeroMovimientoOrigen", Order = 7, EmitDefaultValue = false)] public string? NumeroMovimientoOrigen { get; private set; }
    [DataMember(Name = "numeroMovimientoDestino", Order = 8, EmitDefaultValue = false)] public string? NumeroMovimientoDestino { get; private set; }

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
