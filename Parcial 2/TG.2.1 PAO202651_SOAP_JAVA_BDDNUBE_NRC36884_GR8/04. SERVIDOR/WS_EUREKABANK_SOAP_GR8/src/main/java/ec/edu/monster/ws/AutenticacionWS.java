package ec.edu.monster.ws;

import ec.edu.monster.controlador.AutenticacionControlador;
import ec.edu.monster.ws.contrato.ConvencionSoap;
import ec.edu.monster.ws.contrato.RespuestaLogin;
import jakarta.inject.Inject;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

/**
 * Endpoint SOAP publicado como ServicioAutenticacion. Solo recibe, delega y devuelve.
 */
@WebService(name = ConvencionSoap.SERVICIO_AUTENTICACION,
        serviceName = ConvencionSoap.SERVICIO_AUTENTICACION,
        portName = ConvencionSoap.SERVICIO_AUTENTICACION + "Port",
        targetNamespace = ConvencionSoap.TNS)
public class AutenticacionWS {

    @Inject
    private AutenticacionControlador controlador;

    public AutenticacionWS() {
    }

    /** Para pruebas, sin contenedor. */
    public AutenticacionWS(AutenticacionControlador controlador) {
        this.controlador = controlador;
    }

    /**
     * El contenedor inyecta el campo; el runtime JAX-WS del perfil {@code run} instancia el endpoint sin CDI,
     * así que en ese caso el controlador se le pide al contenedor (ver {@link ContenedorCDI}).
     */
    private AutenticacionControlador controlador() {
        if (controlador == null) {
            controlador = ContenedorCDI.resolver(AutenticacionControlador.class);
        }
        return controlador;
    }

    @WebMethod(operationName = "login", action = ConvencionSoap.ACCION_AUTENTICACION + "login")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public RespuestaLogin login(
            @WebParam(name = "usuario", targetNamespace = ConvencionSoap.TNS) String usuario,
            @WebParam(name = "clave", targetNamespace = ConvencionSoap.TNS) String clave) {
        return AutenticacionMapeador.aRespuestaLogin(controlador().login(usuario, clave));
    }
}
