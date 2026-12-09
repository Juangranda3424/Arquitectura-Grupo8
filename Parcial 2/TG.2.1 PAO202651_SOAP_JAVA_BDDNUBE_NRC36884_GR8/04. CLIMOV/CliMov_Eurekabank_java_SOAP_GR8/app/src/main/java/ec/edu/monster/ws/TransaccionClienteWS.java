package ec.edu.monster.ws;

import ec.edu.monster.dto.RespuestaDepositoDto;
import ec.edu.monster.dto.RespuestaRetiroDto;
import ec.edu.monster.dto.RespuestaTransferenciaDto;
import org.w3c.dom.Element;

/**
 * Implementación SOAP de {@link TransaccionCliente} para Android (sin JAX-WS ni proxy generado): arma el sobre con
 * {@link ClienteSoapHttp} y copia cada respuesta a un DTO propio. Los parámetros salen en el orden del contrato.
 */
public final class TransaccionClienteWS implements TransaccionCliente {

    private static final String SERVICIO = "ServicioTransaccion";

    private final ClienteSoapHttp soap;

    /** @param urlServicio URL completa del servicio, de {@code res/values/config.xml} (R9) */
    public TransaccionClienteWS(String urlServicio) {
        this.soap = new ClienteSoapHttp(urlServicio, SERVICIO);
    }

    @Override
    public RespuestaDepositoDto realizarDeposito(String codigoCuenta, String importe, String usuarioEmpleado,
            String claveEmpleado) {
        Element r = soap.enviar("realizarDeposito", SoapXml.parametros("codigoCuenta", codigoCuenta,
                "importe", importe, "usuarioEmpleado", usuarioEmpleado, "claveEmpleado", claveEmpleado));
        RespuestaDepositoDto dto = new RespuestaDepositoDto();
        SoapXml.llenarBase(dto, r);
        dto.setCodigoCuenta(SoapXml.texto(r, "codigoCuenta"));
        dto.setImporte(SoapXml.texto(r, "importe"));
        dto.setSaldoAnterior(SoapXml.texto(r, "saldoAnterior"));
        dto.setSaldoNuevo(SoapXml.texto(r, "saldoNuevo"));
        dto.setNumeroMovimiento(SoapXml.texto(r, "numeroMovimiento"));
        return dto;
    }

    @Override
    public RespuestaRetiroDto realizarRetiro(String codigoCuenta, String importe, String usuarioEmpleado,
            String claveEmpleado) {
        Element r = soap.enviar("realizarRetiro", SoapXml.parametros("codigoCuenta", codigoCuenta,
                "importe", importe, "usuarioEmpleado", usuarioEmpleado, "claveEmpleado", claveEmpleado));
        RespuestaRetiroDto dto = new RespuestaRetiroDto();
        SoapXml.llenarBase(dto, r);
        dto.setCodigoCuenta(SoapXml.texto(r, "codigoCuenta"));
        dto.setImporte(SoapXml.texto(r, "importe"));
        dto.setSaldoAnterior(SoapXml.texto(r, "saldoAnterior"));
        dto.setSaldoNuevo(SoapXml.texto(r, "saldoNuevo"));
        dto.setNumeroMovimiento(SoapXml.texto(r, "numeroMovimiento"));
        return dto;
    }

    @Override
    public RespuestaTransferenciaDto realizarTransferencia(String cuentaOrigen, String cuentaDestino,
            String importe, String usuarioEmpleado, String claveEmpleado) {
        Element r = soap.enviar("realizarTransferencia", SoapXml.parametros("cuentaOrigen", cuentaOrigen,
                "cuentaDestino", cuentaDestino, "importe", importe, "usuarioEmpleado", usuarioEmpleado,
                "claveEmpleado", claveEmpleado));
        RespuestaTransferenciaDto dto = new RespuestaTransferenciaDto();
        SoapXml.llenarBase(dto, r);
        dto.setCuentaOrigen(SoapXml.texto(r, "cuentaOrigen"));
        dto.setCuentaDestino(SoapXml.texto(r, "cuentaDestino"));
        dto.setImporte(SoapXml.texto(r, "importe"));
        dto.setSaldoAnteriorOrigen(SoapXml.texto(r, "saldoAnteriorOrigen"));
        dto.setSaldoNuevoOrigen(SoapXml.texto(r, "saldoNuevoOrigen"));
        dto.setSaldoAnteriorDestino(SoapXml.texto(r, "saldoAnteriorDestino"));
        dto.setSaldoNuevoDestino(SoapXml.texto(r, "saldoNuevoDestino"));
        dto.setNumeroMovimientoOrigen(SoapXml.texto(r, "numeroMovimientoOrigen"));
        dto.setNumeroMovimientoDestino(SoapXml.texto(r, "numeroMovimientoDestino"));
        return dto;
    }
}
