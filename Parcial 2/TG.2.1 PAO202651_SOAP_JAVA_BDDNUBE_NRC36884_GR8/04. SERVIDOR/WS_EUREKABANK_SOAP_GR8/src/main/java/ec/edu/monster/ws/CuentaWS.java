package ec.edu.monster.ws;

import ec.edu.monster.controlador.CuentaControlador;
import ec.edu.monster.ws.contrato.ConvencionSoap;
import ec.edu.monster.ws.contrato.RespuestaDeposito;
import ec.edu.monster.ws.contrato.RespuestaRetiro;
import ec.edu.monster.ws.contrato.RespuestaTransferencia;
import jakarta.inject.Inject;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

/**
 * Endpoint SOAP publicado como ServicioTransaccion. Solo recibe, delega y devuelve.
 */
@WebService(name = ConvencionSoap.SERVICIO_TRANSACCION,
        serviceName = ConvencionSoap.SERVICIO_TRANSACCION,
        portName = ConvencionSoap.SERVICIO_TRANSACCION + "Port",
        targetNamespace = ConvencionSoap.TNS)
public class CuentaWS {

    @Inject
    private CuentaControlador controlador;

    public CuentaWS() {
    }

    /** Para pruebas, sin contenedor. */
    public CuentaWS(CuentaControlador controlador) {
        this.controlador = controlador;
    }

    /**
     * El contenedor inyecta el campo; el runtime JAX-WS del perfil {@code run} instancia el endpoint sin CDI,
     * así que en ese caso el controlador se le pide al contenedor (ver {@link ContenedorCDI}).
     */
    private CuentaControlador controlador() {
        if (controlador == null) {
            controlador = ContenedorCDI.resolver(CuentaControlador.class);
        }
        return controlador;
    }

    @WebMethod(operationName = "realizarDeposito",
            action = ConvencionSoap.ACCION_TRANSACCION + "realizarDeposito")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public RespuestaDeposito realizarDeposito(
            @WebParam(name = "codigoCuenta", targetNamespace = ConvencionSoap.TNS) String codigoCuenta,
            @WebParam(name = "importe", targetNamespace = ConvencionSoap.TNS) String importe,
            @WebParam(name = "usuarioEmpleado", targetNamespace = ConvencionSoap.TNS) String usuarioEmpleado,
            @WebParam(name = "claveEmpleado", targetNamespace = ConvencionSoap.TNS) String claveEmpleado) {
        return CuentaMapeador.aRespuestaDeposito(
                controlador().depositar(codigoCuenta, importe, usuarioEmpleado, claveEmpleado));
    }

    @WebMethod(operationName = "realizarRetiro",
            action = ConvencionSoap.ACCION_TRANSACCION + "realizarRetiro")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public RespuestaRetiro realizarRetiro(
            @WebParam(name = "codigoCuenta", targetNamespace = ConvencionSoap.TNS) String codigoCuenta,
            @WebParam(name = "importe", targetNamespace = ConvencionSoap.TNS) String importe,
            @WebParam(name = "usuarioEmpleado", targetNamespace = ConvencionSoap.TNS) String usuarioEmpleado,
            @WebParam(name = "claveEmpleado", targetNamespace = ConvencionSoap.TNS) String claveEmpleado) {
        return CuentaMapeador.aRespuestaRetiro(
                controlador().retirar(codigoCuenta, importe, usuarioEmpleado, claveEmpleado));
    }

    @WebMethod(operationName = "realizarTransferencia",
            action = ConvencionSoap.ACCION_TRANSACCION + "realizarTransferencia")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public RespuestaTransferencia realizarTransferencia(
            @WebParam(name = "cuentaOrigen", targetNamespace = ConvencionSoap.TNS) String cuentaOrigen,
            @WebParam(name = "cuentaDestino", targetNamespace = ConvencionSoap.TNS) String cuentaDestino,
            @WebParam(name = "importe", targetNamespace = ConvencionSoap.TNS) String importe,
            @WebParam(name = "usuarioEmpleado", targetNamespace = ConvencionSoap.TNS) String usuarioEmpleado,
            @WebParam(name = "claveEmpleado", targetNamespace = ConvencionSoap.TNS) String claveEmpleado) {
        return CuentaMapeador.aRespuestaTransferencia(controlador().transferir(cuentaOrigen, cuentaDestino,
                importe, usuarioEmpleado, claveEmpleado));
    }
}
