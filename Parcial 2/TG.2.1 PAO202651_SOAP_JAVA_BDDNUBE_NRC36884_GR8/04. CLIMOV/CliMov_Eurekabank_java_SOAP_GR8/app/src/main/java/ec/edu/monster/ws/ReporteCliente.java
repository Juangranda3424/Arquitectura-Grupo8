package ec.edu.monster.ws;

import ec.edu.monster.dto.RespuestaMovimientosDto;

/**
 * Operaciones de {@code ServicioReporte} que usa el cliente.
 */
public interface ReporteCliente {

    RespuestaMovimientosDto obtenerMovimientos(String codigoCuenta, String usuarioEmpleado, String claveEmpleado);
}
