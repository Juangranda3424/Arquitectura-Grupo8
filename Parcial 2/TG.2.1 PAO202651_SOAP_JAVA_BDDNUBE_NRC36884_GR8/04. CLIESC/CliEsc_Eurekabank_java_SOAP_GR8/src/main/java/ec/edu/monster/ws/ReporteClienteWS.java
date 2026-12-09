package ec.edu.monster.ws;

import ec.edu.monster.dto.MovimientoDetalleDto;
import ec.edu.monster.dto.RespuestaMovimientosDto;
import ec.edu.monster.ws.generado.reporte.MovimientoDetalle;
import ec.edu.monster.ws.generado.reporte.RespuestaMovimientos;
import ec.edu.monster.ws.generado.reporte.ServicioReporte;
import ec.edu.monster.ws.generado.reporte.ServicioReporte_Service;

/**
 * Implementación SOAP de {@link ReporteCliente}: envuelve el proxy que genera {@code wsimport}, copia la respuesta
 * generada a DTO propios y traduce los fallos de red a {@code RED}.
 */
public final class ReporteClienteWS implements ReporteCliente {

    private final ServicioReporte puerto;

    public ReporteClienteWS(ServicioReporte puerto) {
        this.puerto = puerto;
    }

    /** Cliente listo para usar: puerto generado con la URL completa y los tiempos límite configurados. */
    public static ReporteCliente crear() {
        return new ReporteClienteWS(ConfiguracionServicio.configurar(
                new ServicioReporte_Service().getServicioReportePort(),
                ConfiguracionServicio.urlReporte()));
    }

    @Override
    public RespuestaMovimientosDto obtenerMovimientos(String codigoCuenta, String usuarioEmpleado,
            String claveEmpleado) {
        return TraductorRed.llamar(() -> convertir(
                puerto.obtenerMovimientos(codigoCuenta, usuarioEmpleado, claveEmpleado)));
    }

    private static RespuestaMovimientosDto convertir(RespuestaMovimientos r) {
        if (r == null) {
            return null;
        }
        RespuestaMovimientosDto dto = new RespuestaMovimientosDto();
        dto.setEstado(r.getEstado());
        dto.setCodigo(r.getCodigo());
        dto.setMensaje(r.getMensaje());
        if (r.getMovimientos() != null) {
            for (MovimientoDetalle m : r.getMovimientos().getMovimiento()) {
                MovimientoDetalleDto item = new MovimientoDetalleDto();
                item.setCodigoCuenta(m.getCodigoCuenta());
                item.setNumeroMovimiento(m.getNumeroMovimiento());
                item.setFecha(m.getFecha());
                item.setTipoMovimiento(m.getTipoMovimiento());
                item.setAccion(m.getAccion());
                item.setImporte(m.getImporte());
                item.setEmpleadoNombre(m.getEmpleadoNombre());
                item.setCuentaReferencia(m.getCuentaReferencia());
                dto.getMovimientos().add(item);
            }
        }
        return dto;
    }
}
