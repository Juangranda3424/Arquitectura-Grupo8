package ec.edu.monster.ws;

import ec.edu.monster.dto.MovimientoDetalleDto;
import ec.edu.monster.dto.RespuestaMovimientosDto;
import org.w3c.dom.Element;

/**
 * Implementación SOAP de {@link ReporteCliente} para Android (sin JAX-WS ni proxy generado): arma el sobre con
 * {@link ClienteSoapHttp} y copia la respuesta a DTO propios. La lista llega vacía, nunca ausente, y conserva el orden
 * del servidor; {@code cuentaReferencia} es opcional y queda en {@code null} si no viene.
 */
public final class ReporteClienteWS implements ReporteCliente {

    private static final String SERVICIO = "ServicioReporte";

    private final ClienteSoapHttp soap;

    /** @param urlServicio URL completa del servicio, de {@code res/values/config.xml} (R9) */
    public ReporteClienteWS(String urlServicio) {
        this.soap = new ClienteSoapHttp(urlServicio, SERVICIO);
    }

    @Override
    public RespuestaMovimientosDto obtenerMovimientos(String codigoCuenta, String usuarioEmpleado,
            String claveEmpleado) {
        Element r = soap.enviar("obtenerMovimientos", SoapXml.parametros("codigoCuenta", codigoCuenta,
                "usuarioEmpleado", usuarioEmpleado, "claveEmpleado", claveEmpleado));
        RespuestaMovimientosDto dto = new RespuestaMovimientosDto();
        SoapXml.llenarBase(dto, r);
        for (Element m : SoapXml.elementos(r, "movimientos", "movimiento")) {
            MovimientoDetalleDto item = new MovimientoDetalleDto();
            item.setCodigoCuenta(SoapXml.texto(m, "codigoCuenta"));
            item.setNumeroMovimiento(SoapXml.texto(m, "numeroMovimiento"));
            item.setFecha(SoapXml.texto(m, "fecha"));
            item.setTipoMovimiento(SoapXml.texto(m, "tipoMovimiento"));
            item.setAccion(SoapXml.texto(m, "accion"));
            item.setImporte(SoapXml.texto(m, "importe"));
            item.setEmpleadoNombre(SoapXml.texto(m, "empleadoNombre"));
            item.setCuentaReferencia(SoapXml.texto(m, "cuentaReferencia"));
            dto.getMovimientos().add(item);
        }
        return dto;
    }
}
