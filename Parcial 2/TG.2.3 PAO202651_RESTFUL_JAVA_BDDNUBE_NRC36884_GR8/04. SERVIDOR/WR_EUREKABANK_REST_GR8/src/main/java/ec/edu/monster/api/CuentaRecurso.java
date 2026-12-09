package ec.edu.monster.api;

import static ec.edu.monster.api.CredencialesBasic.conCredenciales;

import ec.edu.monster.controlador.CuentaControlador;
import ec.edu.monster.controlador.MovimientoControlador;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Recurso {@code cuentas}: depósitos, retiros, transferencias y movimientos. Solo recibe, extrae las
 * credenciales de {@code Authorization}, delega y devuelve.
 */
@Path("cuentas")
@RequestScoped
public class CuentaRecurso {

    @Inject
    private CuentaControlador cuentaControlador;

    @Inject
    private MovimientoControlador movimientoControlador;

    public CuentaRecurso() {
    }

    /** Para pruebas, sin contenedor. */
    public CuentaRecurso(CuentaControlador cuentaControlador, MovimientoControlador movimientoControlador) {
        this.cuentaControlador = cuentaControlador;
        this.movimientoControlador = movimientoControlador;
    }

    @POST
    @Path("{codigoCuenta}/depositos")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response realizarDeposito(@PathParam("codigoCuenta") String codigoCuenta,
            @HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion, String cuerpo) {
        CuerpoJson json = CuerpoJson.leer(cuerpo);
        return RespuestasHttp.de(CuentaMapeador.aRespuestaDeposito(conCredenciales(autorizacion,
                c -> cuentaControlador.depositar(codigoCuenta, json.texto("importe"), c.usuario(), c.clave()))));
    }

    @POST
    @Path("{codigoCuenta}/retiros")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response realizarRetiro(@PathParam("codigoCuenta") String codigoCuenta,
            @HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion, String cuerpo) {
        CuerpoJson json = CuerpoJson.leer(cuerpo);
        return RespuestasHttp.de(CuentaMapeador.aRespuestaRetiro(conCredenciales(autorizacion,
                c -> cuentaControlador.retirar(codigoCuenta, json.texto("importe"), c.usuario(), c.clave()))));
    }

    /** {@code {cuentaOrigen}} es la cuenta de origen; el destino viaja en el cuerpo. */
    @POST
    @Path("{cuentaOrigen}/transferencias")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response realizarTransferencia(@PathParam("cuentaOrigen") String cuentaOrigen,
            @HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion, String cuerpo) {
        CuerpoJson json = CuerpoJson.leer(cuerpo);
        return RespuestasHttp.de(CuentaMapeador.aRespuestaTransferencia(conCredenciales(autorizacion,
                c -> cuentaControlador.transferir(cuentaOrigen, json.texto("cuentaDestino"),
                        json.texto("importe"), c.usuario(), c.clave()))));
    }

    @GET
    @Path("{codigoCuenta}/movimientos")
    public Response obtenerMovimientos(@PathParam("codigoCuenta") String codigoCuenta,
            @HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion) {
        return RespuestasHttp.de(MovimientoMapeador.aRespuestaMovimientos(conCredenciales(autorizacion,
                c -> movimientoControlador.obtenerMovimientos(codigoCuenta, c.usuario(), c.clave()))));
    }
}
