package ec.edu.monster.mashup.api;

import ec.edu.monster.mashup.controlador.MashupControlador;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;

/**
 * Recurso {@code mashup/consultas}: consultas que combinan datos propios con servicios externos. La
 * conversión usa Frankfurter y las agencias se publican para el mapa (Leaflet, OpenStreetMap y OSRM, que
 * se consumen desde el navegador).
 */
@Path("mashup/consultas")
@RequestScoped
public class ConsultaMashupRecurso {

    @Inject
    private MashupControlador controlador;

    public ConsultaMashupRecurso() {
    }

    /** Para pruebas, sin contenedor. */
    public ConsultaMashupRecurso(MashupControlador controlador) {
        this.controlador = controlador;
    }

    /** Del saldo de {@code cuenta}, o de {@code importe} en la moneda {@code origen}. */
    @GET
    @Path("conversion")
    public Response convertir(@QueryParam("cuenta") String cuenta, @QueryParam("importe") String importe,
            @QueryParam("origen") String origen, @QueryParam("destino") String destino,
            @HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion,
            @Context HttpServletRequest peticion) {
        return RespuestasMashup.conAcceso(autorizacion, peticion,
                a -> controlador.convertir(a, cuenta, importe, origen, destino));
    }

    @GET
    @Path("agencias")
    public Response agencias(@HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion,
            @Context HttpServletRequest peticion) {
        return RespuestasMashup.conAcceso(autorizacion, peticion, controlador::agencias);
    }
}
