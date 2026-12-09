package ec.edu.monster.mashup.ws;

import ec.edu.monster.mashup.controlador.MashupControlador;
import ec.edu.monster.mashup.controlador.MashupControlador.Acceso;
import ec.edu.monster.mashup.ws.contrato.ContratoMashup;
import ec.edu.monster.ws.ContenedorCDI;
import ec.edu.monster.ws.contrato.ConvencionSoap;
import jakarta.annotation.Resource;
import jakarta.inject.Inject;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.xml.ws.WebServiceContext;
import jakarta.xml.ws.handler.MessageContext;

/**
 * Endpoint SOAP publicado como ServicioMashup (un único WSDL para todo el Mashup). Solo recibe, delega y
 * devuelve. El servidor no guarda sesión: cada operación, salvo el inicio de sesión, lleva el usuario y la
 * clave del Mashup, y el rol lo comprueba el controlador (PERM-001). Los nombres de las operaciones llevan
 * el prefijo {@code mashup} para no chocar con las del SOA en los clientes.
 */
@WebService(name = ConvencionSoap.SERVICIO_MASHUP,
        serviceName = ConvencionSoap.SERVICIO_MASHUP,
        portName = ConvencionSoap.SERVICIO_MASHUP + "Port",
        targetNamespace = ConvencionSoap.TNS)
public class MashupWS {

    private static final String ORIGEN_DESCONOCIDO = "desconocido";

    @Inject
    private MashupControlador controlador;

    @Resource
    private WebServiceContext contexto;

    public MashupWS() {
    }

    /** Para pruebas, sin contenedor. */
    public MashupWS(MashupControlador controlador) {
        this.controlador = controlador;
    }

    /**
     * El contenedor inyecta el campo; el runtime JAX-WS del perfil {@code run} instancia el endpoint sin CDI,
     * así que en ese caso el controlador se le pide al contenedor (ver {@link ContenedorCDI}).
     */
    private MashupControlador controlador() {
        if (controlador == null) {
            controlador = ContenedorCDI.resolver(MashupControlador.class);
        }
        return controlador;
    }

    /**
     * Dirección desde la que llega la petición, para el control de intentos. Sale de la conexión, nunca de
     * un dato que el cliente pueda alterar.
     */
    private String origen() {
        if (contexto == null || contexto.getMessageContext() == null) {
            return ORIGEN_DESCONOCIDO;
        }
        Object peticion = contexto.getMessageContext().get(MessageContext.SERVLET_REQUEST);
        return peticion instanceof HttpServletRequest http ? http.getRemoteAddr() : ORIGEN_DESCONOCIDO;
    }

    private Acceso acceso(String usuario, String clave) {
        return new Acceso(usuario, clave, origen());
    }

    @WebMethod(operationName = "mashupIniciarSesion", action = ConvencionSoap.ACCION_MASHUP + "mashupIniciarSesion")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public ContratoMashup.RespuestaSesion mashupIniciarSesion(
            @WebParam(name = "usuario", targetNamespace = ConvencionSoap.TNS) String usuario,
            @WebParam(name = "clave", targetNamespace = ConvencionSoap.TNS) String clave) {
        return MashupMapeador.aRespuestaSesion(controlador().login(usuario, clave, origen()));
    }

    @WebMethod(operationName = "mashupObtenerPerfil", action = ConvencionSoap.ACCION_MASHUP + "mashupObtenerPerfil")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public ContratoMashup.RespuestaPerfil mashupObtenerPerfil(
            @WebParam(name = "usuario", targetNamespace = ConvencionSoap.TNS) String usuario,
            @WebParam(name = "clave", targetNamespace = ConvencionSoap.TNS) String clave) {
        return MashupMapeador.aRespuestaPerfil(controlador().perfil(acceso(usuario, clave)));
    }

    @WebMethod(operationName = "mashupListarCuentas", action = ConvencionSoap.ACCION_MASHUP + "mashupListarCuentas")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public ContratoMashup.RespuestaCuentas mashupListarCuentas(
            @WebParam(name = "usuario", targetNamespace = ConvencionSoap.TNS) String usuario,
            @WebParam(name = "clave", targetNamespace = ConvencionSoap.TNS) String clave) {
        return MashupMapeador.aRespuestaCuentas(controlador().cuentas(acceso(usuario, clave)));
    }

    @WebMethod(operationName = "mashupListarMovimientos", action = ConvencionSoap.ACCION_MASHUP + "mashupListarMovimientos")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public ContratoMashup.RespuestaMovimientos mashupListarMovimientos(
            @WebParam(name = "usuario", targetNamespace = ConvencionSoap.TNS) String usuario,
            @WebParam(name = "clave", targetNamespace = ConvencionSoap.TNS) String clave,
            @WebParam(name = "idCuenta", targetNamespace = ConvencionSoap.TNS) String idCuenta) {
        return MashupMapeador.aRespuestaMovimientos(controlador().movimientos(acceso(usuario, clave), idCuenta));
    }

    @WebMethod(operationName = "mashupDepositar", action = ConvencionSoap.ACCION_MASHUP + "mashupDepositar")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public ContratoMashup.RespuestaOperacion mashupDepositar(
            @WebParam(name = "usuario", targetNamespace = ConvencionSoap.TNS) String usuario,
            @WebParam(name = "clave", targetNamespace = ConvencionSoap.TNS) String clave,
            @WebParam(name = "idCuenta", targetNamespace = ConvencionSoap.TNS) String idCuenta,
            @WebParam(name = "valor", targetNamespace = ConvencionSoap.TNS) String valor) {
        return MashupMapeador.aRespuestaOperacion(controlador().depositar(acceso(usuario, clave), idCuenta, valor));
    }

    @WebMethod(operationName = "mashupRetirar", action = ConvencionSoap.ACCION_MASHUP + "mashupRetirar")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public ContratoMashup.RespuestaOperacion mashupRetirar(
            @WebParam(name = "usuario", targetNamespace = ConvencionSoap.TNS) String usuario,
            @WebParam(name = "clave", targetNamespace = ConvencionSoap.TNS) String clave,
            @WebParam(name = "idCuenta", targetNamespace = ConvencionSoap.TNS) String idCuenta,
            @WebParam(name = "valor", targetNamespace = ConvencionSoap.TNS) String valor) {
        return MashupMapeador.aRespuestaOperacion(controlador().retirar(acceso(usuario, clave), idCuenta, valor));
    }

    @WebMethod(operationName = "mashupConvertirMoneda", action = ConvencionSoap.ACCION_MASHUP + "mashupConvertirMoneda")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public ContratoMashup.RespuestaConversion mashupConvertirMoneda(
            @WebParam(name = "usuario", targetNamespace = ConvencionSoap.TNS) String usuario,
            @WebParam(name = "clave", targetNamespace = ConvencionSoap.TNS) String clave,
            @WebParam(name = "cuenta", targetNamespace = ConvencionSoap.TNS) String cuenta,
            @WebParam(name = "importe", targetNamespace = ConvencionSoap.TNS) String importe,
            @WebParam(name = "origen", targetNamespace = ConvencionSoap.TNS) String origen,
            @WebParam(name = "destino", targetNamespace = ConvencionSoap.TNS) String destino) {
        return MashupMapeador.aRespuestaConversion(controlador().convertir(acceso(usuario, clave), cuenta, importe, origen, destino));
    }

    @WebMethod(operationName = "mashupListarAgencias", action = ConvencionSoap.ACCION_MASHUP + "mashupListarAgencias")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public ContratoMashup.RespuestaAgencias mashupListarAgencias(
            @WebParam(name = "usuario", targetNamespace = ConvencionSoap.TNS) String usuario,
            @WebParam(name = "clave", targetNamespace = ConvencionSoap.TNS) String clave) {
        return MashupMapeador.aRespuestaAgencias(controlador().agencias(acceso(usuario, clave)));
    }

    @WebMethod(operationName = "mashupListarComercios", action = ConvencionSoap.ACCION_MASHUP + "mashupListarComercios")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public ContratoMashup.RespuestaComercios mashupListarComercios(
            @WebParam(name = "usuario", targetNamespace = ConvencionSoap.TNS) String usuario,
            @WebParam(name = "clave", targetNamespace = ConvencionSoap.TNS) String clave) {
        return MashupMapeador.aRespuestaComercios(controlador().comercios(acceso(usuario, clave)));
    }

    @WebMethod(operationName = "mashupRegistrarComercio", action = ConvencionSoap.ACCION_MASHUP + "mashupRegistrarComercio")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public ContratoMashup.RespuestaComercios mashupRegistrarComercio(
            @WebParam(name = "usuario", targetNamespace = ConvencionSoap.TNS) String usuario,
            @WebParam(name = "clave", targetNamespace = ConvencionSoap.TNS) String clave,
            @WebParam(name = "nombre", targetNamespace = ConvencionSoap.TNS) String nombre,
            @WebParam(name = "ruc", targetNamespace = ConvencionSoap.TNS) String ruc,
            @WebParam(name = "direccion", targetNamespace = ConvencionSoap.TNS) String direccion,
            @WebParam(name = "telefono", targetNamespace = ConvencionSoap.TNS) String telefono,
            @WebParam(name = "correo", targetNamespace = ConvencionSoap.TNS) String correo) {
        return MashupMapeador.aRespuestaComercios(controlador().registrarComercio(acceso(usuario, clave), nombre, ruc, direccion, telefono, correo));
    }

    @WebMethod(operationName = "mashupGenerarQr", action = ConvencionSoap.ACCION_MASHUP + "mashupGenerarQr")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public ContratoMashup.RespuestaQr mashupGenerarQr(
            @WebParam(name = "usuario", targetNamespace = ConvencionSoap.TNS) String usuario,
            @WebParam(name = "clave", targetNamespace = ConvencionSoap.TNS) String clave,
            @WebParam(name = "idComercio", targetNamespace = ConvencionSoap.TNS) String idComercio) {
        return MashupMapeador.aRespuestaQr(controlador().generarQr(acceso(usuario, clave), idComercio));
    }

    @WebMethod(operationName = "mashupObtenerQr", action = ConvencionSoap.ACCION_MASHUP + "mashupObtenerQr")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public ContratoMashup.RespuestaQr mashupObtenerQr(
            @WebParam(name = "usuario", targetNamespace = ConvencionSoap.TNS) String usuario,
            @WebParam(name = "clave", targetNamespace = ConvencionSoap.TNS) String clave,
            @WebParam(name = "idQr", targetNamespace = ConvencionSoap.TNS) String idQr) {
        return MashupMapeador.aRespuestaQr(controlador().qr(acceso(usuario, clave), idQr));
    }

    @WebMethod(operationName = "mashupIdentificarComercio", action = ConvencionSoap.ACCION_MASHUP + "mashupIdentificarComercio")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public ContratoMashup.RespuestaDatosComercio mashupIdentificarComercio(
            @WebParam(name = "usuario", targetNamespace = ConvencionSoap.TNS) String usuario,
            @WebParam(name = "clave", targetNamespace = ConvencionSoap.TNS) String clave,
            @WebParam(name = "token", targetNamespace = ConvencionSoap.TNS) String token) {
        return MashupMapeador.aRespuestaDatosComercio(controlador().identificarComercio(acceso(usuario, clave), token));
    }

    @WebMethod(operationName = "mashupPagarConQr", action = ConvencionSoap.ACCION_MASHUP + "mashupPagarConQr")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public ContratoMashup.RespuestaReferencia mashupPagarConQr(
            @WebParam(name = "usuario", targetNamespace = ConvencionSoap.TNS) String usuario,
            @WebParam(name = "clave", targetNamespace = ConvencionSoap.TNS) String clave,
            @WebParam(name = "idCuenta", targetNamespace = ConvencionSoap.TNS) String idCuenta,
            @WebParam(name = "token", targetNamespace = ConvencionSoap.TNS) String token,
            @WebParam(name = "importe", targetNamespace = ConvencionSoap.TNS) String importe,
            @WebParam(name = "claveIdempotencia", targetNamespace = ConvencionSoap.TNS) String claveIdempotencia) {
        return MashupMapeador.aRespuestaReferencia(controlador().pagar(acceso(usuario, clave), idCuenta, token, importe, claveIdempotencia));
    }

    @WebMethod(operationName = "mashupObtenerComprobante", action = ConvencionSoap.ACCION_MASHUP + "mashupObtenerComprobante")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public ContratoMashup.RespuestaPago mashupObtenerComprobante(
            @WebParam(name = "usuario", targetNamespace = ConvencionSoap.TNS) String usuario,
            @WebParam(name = "clave", targetNamespace = ConvencionSoap.TNS) String clave,
            @WebParam(name = "referencia", targetNamespace = ConvencionSoap.TNS) String referencia) {
        return MashupMapeador.aRespuestaPago(controlador().comprobante(acceso(usuario, clave), referencia));
    }

    @WebMethod(operationName = "mashupListarHistorialPagos", action = ConvencionSoap.ACCION_MASHUP + "mashupListarHistorialPagos")
    @WebResult(name = ConvencionSoap.RETORNO, targetNamespace = ConvencionSoap.TNS)
    public ContratoMashup.RespuestaPagos mashupListarHistorialPagos(
            @WebParam(name = "usuario", targetNamespace = ConvencionSoap.TNS) String usuario,
            @WebParam(name = "clave", targetNamespace = ConvencionSoap.TNS) String clave) {
        return MashupMapeador.aRespuestaPagos(controlador().historialPagos(acceso(usuario, clave)));
    }
}
