using System.Runtime.Serialization;

namespace ec.edu.monster.ws.contrato;

/// <summary>
/// Respuesta de la consulta de movimientos. La lista llega vacía, nunca ausente (R7),
/// cuando hay un error o la cuenta no tiene movimientos.
/// </summary>
[DataContract(Name = "RespuestaMovimientos", Namespace = ConvencionSoap.Tns)]
public class RespuestaMovimientos : RespuestaBase
{
    [DataMember(Name = "movimientos", Order = 0)]
    public ListaMovimientos Movimientos { get; private set; } = [];
}
