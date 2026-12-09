namespace ec.edu.monster.dto;

/// <summary>
/// Respuesta de <c>obtenerMovimientos</c>. La lista nunca es nula: llega vacía en un error o si la cuenta
/// no tiene movimientos. Está en el orden en que la entrega el servidor (del más reciente al más antiguo).
/// </summary>
public class RespuestaMovimientosDto : RespuestaBaseDto
{
    public List<MovimientoDetalleDto> Movimientos { get; } = [];
}
