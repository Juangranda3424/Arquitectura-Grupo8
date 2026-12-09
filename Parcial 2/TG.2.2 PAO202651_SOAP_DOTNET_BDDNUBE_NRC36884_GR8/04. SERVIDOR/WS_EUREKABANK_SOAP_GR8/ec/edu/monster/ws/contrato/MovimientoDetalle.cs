using System.Runtime.Serialization;

namespace ec.edu.monster.ws.contrato;

/// <summary>
/// Un movimiento dentro de la lista de <see cref="RespuestaMovimientos"/>. Todo viaja como texto.
/// La cuenta de referencia es opcional: solo existe en las transferencias.
/// </summary>
[DataContract(Name = "MovimientoDetalle", Namespace = ConvencionSoap.Tns)]
public class MovimientoDetalle
{
    [DataMember(Name = "codigoCuenta", Order = 0, EmitDefaultValue = false)] public string? CodigoCuenta { get; private set; }
    [DataMember(Name = "numeroMovimiento", Order = 1, EmitDefaultValue = false)] public string? NumeroMovimiento { get; private set; }
    [DataMember(Name = "fecha", Order = 2, EmitDefaultValue = false)] public string? Fecha { get; private set; }
    [DataMember(Name = "tipoMovimiento", Order = 3, EmitDefaultValue = false)] public string? TipoMovimiento { get; private set; }
    [DataMember(Name = "accion", Order = 4, EmitDefaultValue = false)] public string? Accion { get; private set; }
    [DataMember(Name = "importe", Order = 5, EmitDefaultValue = false)] public string? Importe { get; private set; }
    [DataMember(Name = "empleadoNombre", Order = 6, EmitDefaultValue = false)] public string? EmpleadoNombre { get; private set; }
    [DataMember(Name = "cuentaReferencia", Order = 7, EmitDefaultValue = false)] public string? CuentaReferencia { get; private set; }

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
