package ec.edu.monster.ws;

import ec.edu.monster.controlador.MovimientoControlador;
import ec.edu.monster.ws.contrato.ConvencionSoap;
import ec.edu.monster.ws.contrato.RespuestaMovimientos;
import jakarta.inject.Inject;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

/**
 * Endpoint SOAP publicado como ServicioReporte. Solo recibe, delega y devuelve.
 */
@WebService(name = ConvencionSoap.SERVICIO_REPORTE,
        serviceName = ConvencionSoap.SERVICIO_REPORTE,
        portName = ConvencionSoap.SERVICIO_REPORTE + "Port",
        targetNamespace = ConvencionSoap.TNS)
public class MovimientoWS {

    @Inject
    private MovimientoControlador controlador;

    public MovimientoWS() {
    }

    /** Para pruebas, sin contenedor. */
    public MovimientoWS(MovimientoControlador controlador) {
        this.controlador = controlador;
    }

    /**
     * El contenedor inyecta el campo; el runtime JAX-WS del perfil {@code run} instancia el endpoint sin CDI,
     * así que en ese caso el controlador se le pide al contenedor (ver {@link ContenedorCDI}).
     */
    private MovimientoControlador controlador() {
        if (controlador == null) {
            controlador = ContenedorCDI.resolver(MovimientoControlador.class);
        }
        return controlador;
    }

    @WebMethod(operationName = "obtenerMovimientos",
            action = ConvencionSoap.ACCION_REPORTE + "obtenerMovimientos")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public RespuestaMovimientos obtenerMovimientos(
            @WebParam(name = "codigoCuenta", targetNamespace = ConvencionSoap.TNS) String codigoCuenta,
            @WebParam(name = "usuarioEmpleado", targetNamespace = ConvencionSoap.TNS) String usuarioEmpleado,
            @WebParam(name = "claveEmpleado", targetNamespace = ConvencionSoap.TNS) String claveEmpleado) {
        return MovimientoMapeador.aRespuestaMovimientos(
                controlador().obtenerMovimientos(codigoCuenta, usuarioEmpleado, claveEmpleado));
    }
}
