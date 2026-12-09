package ec.edu.monster.api;

import ec.edu.monster.api.contrato.MovimientoDetalle;
import ec.edu.monster.api.contrato.RespuestaMovimientos;
import ec.edu.monster.dto.MovimientoDetalleRespuesta;
import ec.edu.monster.dto.Resultado;
import java.util.List;

/**
 * Convierte el Resultado de la consulta de movimientos en el tipo de contrato.
 * La lista siempre se crea, aunque sea vacía.
 */
public final class MovimientoMapeador {

    private MovimientoMapeador() {
    }

    public static RespuestaMovimientos aRespuestaMovimientos(
            Resultado<List<MovimientoDetalleRespuesta>> resultado) {
        RespuestaMovimientos respuesta = new RespuestaMovimientos();
        respuesta.aplicarEnvoltura(resultado.estado().name(), resultado.codigo(), resultado.mensaje());
        if (resultado.datos() != null) {
            for (MovimientoDetalleRespuesta m : resultado.datos()) {
                respuesta.getMovimientos().add(new MovimientoDetalle(
                        m.codigoCuenta(),
                        ConversorTexto.entero(m.numeroMovimiento()),
                        ConversorTexto.fecha(m.fecha()),
                        m.tipoMovimiento(),
                        m.accion(),
                        ConversorTexto.decimal(m.importe()),
                        m.empleadoNombre(),
                        m.cuentaReferencia()));
            }
        }
        return respuesta;
    }
}
