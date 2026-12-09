package ec.edu.monster.api;

import ec.edu.monster.api.contrato.ConvencionRest;
import ec.edu.monster.api.contrato.RespuestaBase;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;

/**
 * Construye la respuesta HTTP de un tipo de contrato: el HTTP sale de la categoría del error (R7),
 * el cuerpo es JSON UTF-8 (R3) y todo 401 lleva el desafío Basic.
 */
public final class RespuestasHttp {

    private static final int NO_AUTORIZADO = 401;

    private RespuestasHttp() {
    }

    public static Response.ResponseBuilder construir(RespuestaBase respuesta) {
        int http = CodigoHttp.deRespuesta(respuesta.getEstado(), respuesta.getCodigo());
        Response.ResponseBuilder builder = Response.status(http)
                .type(ConvencionRest.JSON_UTF8)
                .entity(respuesta);
        if (http == NO_AUTORIZADO) {
            builder.header(HttpHeaders.WWW_AUTHENTICATE, ConvencionRest.DESAFIO_BASIC);
        }
        return builder;
    }

    public static Response de(RespuestaBase respuesta) {
        return construir(respuesta).build();
    }
}
