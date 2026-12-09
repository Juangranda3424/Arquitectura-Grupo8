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
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** Recurso {@code mashup/auth}: acceso y perfil del usuario del Mashup. */
@Path("mashup/auth")
@RequestScoped
public class AutenticacionMashupRecurso {

    @Inject
    private MashupControlador controlador;

    public AutenticacionMashupRecurso() {
    }

    /** Para pruebas, sin contenedor. */
    public AutenticacionMashupRecurso(MashupControlador controlador) {
        this.controlador = controlador;
    }

    /** {@code POST mashup/auth/login}: las credenciales viajan en el cuerpo. */
    @POST
    @Path("login")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response login(String cuerpo, @Context HttpServletRequest peticion) {
        CuerpoJson json = CuerpoJson.leer(cuerpo);
        return RespuestasMashup.de(controlador.login(
                json.texto("usuario"), json.texto("clave"), RespuestasMashup.origen(peticion)));
    }

    @GET
    @Path("perfil")
    public Response perfil(@HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion,
            @Context HttpServletRequest peticion) {
        return RespuestasMashup.conAcceso(autorizacion, peticion, controlador::perfil);
    }
}
