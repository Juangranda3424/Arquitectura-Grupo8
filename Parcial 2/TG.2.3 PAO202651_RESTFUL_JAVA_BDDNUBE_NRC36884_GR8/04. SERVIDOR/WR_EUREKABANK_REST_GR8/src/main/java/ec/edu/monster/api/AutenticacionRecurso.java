package ec.edu.monster.api;

import ec.edu.monster.controlador.AutenticacionControlador;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Recurso {@code auth}. Solo recibe, delega y devuelve.
 */
@Path("auth")
@RequestScoped
public class AutenticacionRecurso {

    @Inject
    private AutenticacionControlador controlador;

    public AutenticacionRecurso() {
    }

    /** Para pruebas, sin contenedor. */
    public AutenticacionRecurso(AutenticacionControlador controlador) {
        this.controlador = controlador;
    }

    /** {@code POST auth/login}: las credenciales viajan en el cuerpo. */
    @POST
    @Path("login")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response login(String cuerpo) {
        CuerpoJson json = CuerpoJson.leer(cuerpo);
        return RespuestasHttp.de(AutenticacionMapeador.aRespuestaLogin(
                controlador.login(json.texto("usuario"), json.texto("clave"))));
    }
}
