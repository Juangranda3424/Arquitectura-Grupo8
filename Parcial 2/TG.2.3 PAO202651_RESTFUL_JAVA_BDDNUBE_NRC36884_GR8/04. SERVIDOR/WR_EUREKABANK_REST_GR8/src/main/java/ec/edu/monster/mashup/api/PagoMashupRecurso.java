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
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** Recurso {@code mashup/pagos}: pagos con código QR del cliente. */
@Path("mashup/pagos")
@RequestScoped
public class PagoMashupRecurso {

    @Inject
    private MashupControlador controlador;

    public PagoMashupRecurso() {
    }

    /** Para pruebas, sin contenedor. */
    public PagoMashupRecurso(MashupControlador controlador) {
        this.controlador = controlador;
    }

    /** Identifica el comercio de un QR (contenido completo o solo el token). No ejecuta ningún pago. */
    @GET
    @Path("comercio")
    public Response identificarComercio(@QueryParam("token") String token,
            @HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion,
            @Context HttpServletRequest peticion) {
        return RespuestasMashup.conAcceso(autorizacion, peticion,
                a -> controlador.identificarComercio(a, token));
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response pagar(@HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion, String cuerpo,
            @Context HttpServletRequest peticion) {
        CuerpoJson json = CuerpoJson.leer(cuerpo);
        return RespuestasMashup.conAcceso(autorizacion, peticion, a -> controlador.pagar(a,
                json.texto("idCuenta"), json.texto("token"), json.texto("importe"), json.texto("clave")));
    }

    @GET
    @Path("historial")
    public Response historial(@HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion,
            @Context HttpServletRequest peticion) {
        return RespuestasMashup.conAcceso(autorizacion, peticion, controlador::historialPagos);
    }

    @GET
    @Path("{referencia}")
    public Response comprobante(@PathParam("referencia") String referencia,
            @HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion,
            @Context HttpServletRequest peticion) {
        return RespuestasMashup.conAcceso(autorizacion, peticion, a -> controlador.comprobante(a, referencia));
    }
}
