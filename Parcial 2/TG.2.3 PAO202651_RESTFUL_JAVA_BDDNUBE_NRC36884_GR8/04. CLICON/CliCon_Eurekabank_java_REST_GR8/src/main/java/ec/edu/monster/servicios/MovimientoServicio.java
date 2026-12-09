package ec.edu.monster.servicios;

import ec.edu.monster.dto.RespuestaMovimientosDto;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.api.ReporteCliente;

/**
 * Consulta de movimientos de una cuenta. Los entrega en el orden del servidor (del más reciente al más antiguo).
 */
public class MovimientoServicio extends ServicioConSesion {

    private final ReporteCliente cliente;

    public MovimientoServicio(ReporteCliente cliente, Sesion sesion) {
        super(sesion);
        this.cliente = cliente;
    }

    /**
     * @throws ec.edu.monster.excepciones.ExcepcionServicio con el código y el mensaje del servidor si la consulta
     *         no se realizó (p. ej. cuenta inexistente), {@code RED} si no hay respuesta o {@code SRV-000} si es ilegible
     */
    public RespuestaMovimientosDto consultar(String codigoCuenta) {
        exigirSesion();
        return verificar(cliente.obtenerMovimientos(texto(codigoCuenta), sesion.getUsuario(), sesion.getClave()));
    }
}
