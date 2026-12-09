package ec.edu.monster.api;

import ec.edu.monster.dto.RespuestaDepositoDto;
import ec.edu.monster.dto.RespuestaRetiroDto;
import ec.edu.monster.dto.RespuestaTransferenciaDto;

/**
 * Operaciones de {@code ServicioTransaccion} que usa el cliente. Los nombres y el orden de los parámetros son los del
 * contrato del servidor. Todos los valores son texto; ninguna operación pide la clave de la cuenta.
 */
public interface TransaccionCliente {

    RespuestaDepositoDto realizarDeposito(String codigoCuenta, String importe, String usuarioEmpleado,
            String claveEmpleado);

    RespuestaRetiroDto realizarRetiro(String codigoCuenta, String importe, String usuarioEmpleado,
            String claveEmpleado);

    RespuestaTransferenciaDto realizarTransferencia(String cuentaOrigen, String cuentaDestino, String importe,
            String usuarioEmpleado, String claveEmpleado);
}
