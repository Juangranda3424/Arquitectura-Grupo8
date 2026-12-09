package ec.edu.monster.api.contrato;

import jakarta.json.bind.annotation.JsonbPropertyOrder;

/**
 * Respuesta de un retiro: los mismos campos que la del depósito (ENDPOINTS_REST.md 3).
 */
@JsonbPropertyOrder({"estado", "codigo", "mensaje", "codigoCuenta", "importe", "saldoAnterior",
        "saldoNuevo", "numeroMovimiento"})
public class RespuestaRetiro extends RespuestaDeposito {

    public RespuestaRetiro() {
    }
}
