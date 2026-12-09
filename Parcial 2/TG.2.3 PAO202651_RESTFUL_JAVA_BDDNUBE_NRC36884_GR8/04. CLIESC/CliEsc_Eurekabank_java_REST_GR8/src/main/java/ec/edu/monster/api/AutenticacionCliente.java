package ec.edu.monster.api;

import ec.edu.monster.dto.RespuestaLoginDto;

/**
 * Operaciones de {@code ServicioAutenticacion} que usa el cliente. Es lo único que ven los servicios: no conocen
 * los tipos generados ni el protocolo. Los fallos de red llegan como {@code ExcepcionServicio} con código {@code RED}.
 */
public interface AutenticacionCliente {

    RespuestaLoginDto login(String usuario, String clave);
}
