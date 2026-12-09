using System.Runtime.Serialization;

namespace ec.edu.monster.ws.contrato;

/// <summary>
/// Contenedor de la lista de movimientos: el elemento <c>movimientos</c> con el elemento
/// <c>movimiento</c> repetido dentro (R7).
/// </summary>
[CollectionDataContract(Name = "ListaMovimientos", ItemName = "movimiento", Namespace = ConvencionSoap.Tns)]
public class ListaMovimientos : List<MovimientoDetalle>
{
}
