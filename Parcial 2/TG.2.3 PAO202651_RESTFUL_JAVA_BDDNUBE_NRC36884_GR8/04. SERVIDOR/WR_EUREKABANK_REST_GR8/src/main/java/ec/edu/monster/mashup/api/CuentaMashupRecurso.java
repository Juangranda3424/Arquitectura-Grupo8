package ec.edu.monster.mashup.api;

import ec.edu.monster.api.CuerpoJson;
import ec.edu.monster.mashup.controlador.MashupControlador;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** Recurso {@code mashup/cuentas}: cuentas, movimientos, depósitos y retiros del cliente. */
@Path("mashup/cuentas")
@RequestScoped
public class CuentaMashupRecurso {

    @Inject
    private MashupControlador controlador;

    public CuentaMashupRecurso() {
    }

    /** Para pruebas, sin contenedor. */
    public CuentaMashupRecurso(MashupControlador controlador) {
        this.controlador = controlador;
    }

    @GET
    public Response cuentas(@HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion,
            @Context HttpServletRequest peticion) {
        return RespuestasMashup.conAcceso(autorizacion, peticion, controlador::cuentas);
    }

    @GET
    @Path("{idCuenta}/movimientos")
    public Response movimientos(@PathParam("idCuenta") String idCuenta,
            @HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion,
            @Context HttpServletRequest peticion) {
        return RespuestasMashup.conAcceso(autorizacion, peticion, a -> controlador.movimientos(a, idCuenta));
    }

    @POST
    @Path("{idCuenta}/depositos")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response depositar(@PathParam("idCuenta") String idCuenta,
            @HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion, String cuerpo,
            @Context HttpServletRequest peticion) {
        CuerpoJson json = CuerpoJson.leer(cuerpo);
        return RespuestasMashup.conAcceso(autorizacion, peticion,
                a -> controlador.depositar(a, idCuenta, json.texto("valor")));
    }

    @POST
    @Path("{idCuenta}/retiros")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response retirar(@PathParam("idCuenta") String idCuenta,
            @HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion, String cuerpo,
            @Context HttpServletRequest peticion) {
        CuerpoJson json = CuerpoJson.leer(cuerpo);
        return RespuestasMashup.conAcceso(autorizacion, peticion,
                a -> controlador.retirar(a, idCuenta, json.texto("valor")));
    }
}
