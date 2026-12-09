package ec.edu.monster.ws;

import ec.edu.monster.dto.RespuestaDepositoDto;
import ec.edu.monster.dto.RespuestaRetiroDto;
import ec.edu.monster.dto.RespuestaTransferenciaDto;
import ec.edu.monster.ws.generado.transaccion.RespuestaDeposito;
import ec.edu.monster.ws.generado.transaccion.RespuestaRetiro;
import ec.edu.monster.ws.generado.transaccion.RespuestaTransferencia;
import ec.edu.monster.ws.generado.transaccion.ServicioTransaccion;
import ec.edu.monster.ws.generado.transaccion.ServicioTransaccion_Service;

/**
 * Implementación SOAP de {@link TransaccionCliente}: envuelve el proxy que genera {@code wsimport}, copia cada
 * respuesta generada a un DTO propio y traduce los fallos de red a {@code RED}.
 */
public final class TransaccionClienteWS implements TransaccionCliente {

    private final ServicioTransaccion puerto;

    public TransaccionClienteWS(ServicioTransaccion puerto) {
        this.puerto = puerto;
    }

    /** Cliente listo para usar: puerto generado con la URL completa y los tiempos límite configurados. */
    public static TransaccionCliente crear() {
        return new TransaccionClienteWS(ConfiguracionServicio.configurar(
                new ServicioTransaccion_Service().getServicioTransaccionPort(),
                ConfiguracionServicio.urlTransaccion()));
    }

    @Override
    public RespuestaDepositoDto realizarDeposito(String codigoCuenta, String importe, String usuarioEmpleado,
            String claveEmpleado) {
        return TraductorRed.llamar(() -> convertir(
                puerto.realizarDeposito(codigoCuenta, importe, usuarioEmpleado, claveEmpleado)));
    }

    @Override
    public RespuestaRetiroDto realizarRetiro(String codigoCuenta, String importe, String usuarioEmpleado,
            String claveEmpleado) {
        return TraductorRed.llamar(() -> convertir(
                puerto.realizarRetiro(codigoCuenta, importe, usuarioEmpleado, claveEmpleado)));
    }

    @Override
    public RespuestaTransferenciaDto realizarTransferencia(String cuentaOrigen, String cuentaDestino,
            String importe, String usuarioEmpleado, String claveEmpleado) {
        return TraductorRed.llamar(() -> convertir(puerto.realizarTransferencia(cuentaOrigen, cuentaDestino,
                importe, usuarioEmpleado, claveEmpleado)));
    }

    private static RespuestaDepositoDto convertir(RespuestaDeposito r) {
        if (r == null) {
            return null;
        }
        RespuestaDepositoDto dto = new RespuestaDepositoDto();
        dto.setEstado(r.getEstado());
        dto.setCodigo(r.getCodigo());
        dto.setMensaje(r.getMensaje());
        dto.setCodigoCuenta(r.getCodigoCuenta());
        dto.setImporte(r.getImporte());
        dto.setSaldoAnterior(r.getSaldoAnterior());
        dto.setSaldoNuevo(r.getSaldoNuevo());
        dto.setNumeroMovimiento(r.getNumeroMovimiento());
        return dto;
    }

    private static RespuestaRetiroDto convertir(RespuestaRetiro r) {
        if (r == null) {
            return null;
        }
        RespuestaRetiroDto dto = new RespuestaRetiroDto();
        dto.setEstado(r.getEstado());
        dto.setCodigo(r.getCodigo());
        dto.setMensaje(r.getMensaje());
        dto.setCodigoCuenta(r.getCodigoCuenta());
        dto.setImporte(r.getImporte());
        dto.setSaldoAnterior(r.getSaldoAnterior());
        dto.setSaldoNuevo(r.getSaldoNuevo());
        dto.setNumeroMovimiento(r.getNumeroMovimiento());
        return dto;
    }

    private static RespuestaTransferenciaDto convertir(RespuestaTransferencia r) {
        if (r == null) {
            return null;
        }
        RespuestaTransferenciaDto dto = new RespuestaTransferenciaDto();
        dto.setEstado(r.getEstado());
        dto.setCodigo(r.getCodigo());
        dto.setMensaje(r.getMensaje());
        dto.setCuentaOrigen(r.getCuentaOrigen());
        dto.setCuentaDestino(r.getCuentaDestino());
        dto.setImporte(r.getImporte());
        dto.setSaldoAnteriorOrigen(r.getSaldoAnteriorOrigen());
        dto.setSaldoNuevoOrigen(r.getSaldoNuevoOrigen());
        dto.setSaldoAnteriorDestino(r.getSaldoAnteriorDestino());
        dto.setSaldoNuevoDestino(r.getSaldoNuevoDestino());
        dto.setNumeroMovimientoOrigen(r.getNumeroMovimientoOrigen());
        dto.setNumeroMovimientoDestino(r.getNumeroMovimientoDestino());
        return dto;
    }
}
