package ec.edu.monster.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Respuesta de {@code obtenerMovimientos}. La lista nunca es nula: llega vacía en un error o si la cuenta
 * no tiene movimientos. Está en el orden en que la entrega el servidor (del más reciente al más antiguo).
 */
public class RespuestaMovimientosDto extends RespuestaBaseDto {

    protected List<MovimientoDetalleDto> movimientos;

    public List<MovimientoDetalleDto> getMovimientos() {
        if (movimientos == null) {
            movimientos = new ArrayList<>();
        }
        return movimientos;
    }
}
