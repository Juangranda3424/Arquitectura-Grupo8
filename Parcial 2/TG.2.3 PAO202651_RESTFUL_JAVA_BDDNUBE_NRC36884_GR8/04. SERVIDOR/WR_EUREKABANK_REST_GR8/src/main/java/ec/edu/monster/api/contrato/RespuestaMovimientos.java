package ec.edu.monster.api.contrato;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.util.ArrayList;
import java.util.List;

/**
 * Respuesta de la consulta de movimientos. La lista llega vacía, nunca ausente (R5),
 * cuando hay un error o la cuenta no tiene movimientos.
 */
@JsonbPropertyOrder({"estado", "codigo", "mensaje", "movimientos"})
public class RespuestaMovimientos extends RespuestaBase {

    private final List<MovimientoDetalle> movimientos = new ArrayList<>();

    public RespuestaMovimientos() {
    }

    public List<MovimientoDetalle> getMovimientos() {
        return movimientos;
    }
}
