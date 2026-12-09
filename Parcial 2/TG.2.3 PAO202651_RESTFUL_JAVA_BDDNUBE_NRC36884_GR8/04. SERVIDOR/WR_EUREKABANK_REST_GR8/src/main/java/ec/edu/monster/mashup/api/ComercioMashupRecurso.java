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

/** Recurso {@code mashup/comercios}: alta de comercios y generación de sus códigos QR (solo administrador). */
@Path("mashup/comercios")
@RequestScoped
public class ComercioMashupRecurso {

    @Inject
    private MashupControlador controlador;

    public ComercioMashupRecurso() {
    }

    /** Para pruebas, sin contenedor. */
    public ComercioMashupRecurso(MashupControlador controlador) {
        this.controlador = controlador;
    }

    @GET
    public Response comercios(@HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion,
            @Context HttpServletRequest peticion) {
        return RespuestasMashup.conAcceso(autorizacion, peticion, controlador::comercios);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response registrar(@HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion, String cuerpo,
            @Context HttpServletRequest peticion) {
        CuerpoJson json = CuerpoJson.leer(cuerpo);
        return RespuestasMashup.conAcceso(autorizacion, peticion, a -> controlador.registrarComercio(a,
                json.texto("nombre"), json.texto("ruc"), json.texto("direccion"),
                json.texto("telefono"), json.texto("correo")));
    }

    /** Devuelve el código vigente del comercio, creándolo si no tiene. No lleva cuerpo. */
    @POST
    @Path("{idComercio}/qr")
    public Response generarQr(@PathParam("idComercio") String idComercio,
            @HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion,
            @Context HttpServletRequest peticion) {
        return RespuestasMashup.conAcceso(autorizacion, peticion, a -> controlador.generarQr(a, idComercio));
    }

    @GET
    @Path("qr/{idQr}")
    public Response qr(@PathParam("idQr") String idQr,
            @HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion,
            @Context HttpServletRequest peticion) {
        return RespuestasMashup.conAcceso(autorizacion, peticion, a -> controlador.qr(a, idQr));
    }
}
