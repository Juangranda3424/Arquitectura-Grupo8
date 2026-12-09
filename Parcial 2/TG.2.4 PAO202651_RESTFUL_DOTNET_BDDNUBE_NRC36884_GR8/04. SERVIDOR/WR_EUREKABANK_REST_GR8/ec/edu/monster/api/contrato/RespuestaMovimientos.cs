using System.Text.Json.Serialization;

namespace ec.edu.monster.api.contrato;

public class RespuestaMovimientos : RespuestaBase
{
    [JsonPropertyName("movimientos"), JsonPropertyOrder(1)]
    public List<MovimientoDetalle> Movimientos { get; private set; } = [];
}
