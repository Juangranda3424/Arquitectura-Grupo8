package ec.edu.monster.mashup.api;

import static ec.edu.monster.api.CredencialesBasic.conCredenciales;

import ec.edu.monster.api.RespuestasHttp;
import ec.edu.monster.dto.Resultado;
import ec.edu.monster.mashup.api.contrato.ContratoMashup;
import ec.edu.monster.mashup.controlador.MashupControlador.Acceso;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response;
import java.util.function.Function;

/**
 * Apoyo común de los recursos del Mashup: lee las credenciales de {@code Authorization: Basic}, ejecuta la
 * operación y arma la respuesta HTTP con la envoltura del contrato.
 */
final class RespuestasMashup {

    private RespuestasMashup() {
    }

    /** Ejecuta con las credenciales de la cabecera, o responde AUTH-001 sin ejecutar si no hay credenciales. */
    static <T> Response conAcceso(String autorizacion, HttpServletRequest peticion,
            Function<Acceso, Resultado<T>> operacion) {
        return de(resultado(autorizacion, peticion, operacion));
    }

    static <T> Resultado<T> resultado(String autorizacion, HttpServletRequest peticion,
            Function<Acceso, Resultado<T>> operacion) {
        return conCredenciales(autorizacion, c -> operacion.apply(
                new Acceso(c.usuario(), c.clave(), origen(peticion))));
    }

    static <T> Response de(Resultado<T> resultado) {
        return RespuestasHttp.de(respuesta(resultado));
    }

    /** El tipo de contrato de un resultado: la envoltura y, si hubo éxito, los datos. */
    static <T> ContratoMashup.Respuesta respuesta(Resultado<T> resultado) {
        ContratoMashup.Respuesta respuesta = new ContratoMashup.Respuesta();
        respuesta.aplicarEnvoltura(resultado.estado().name(), resultado.codigo(), resultado.mensaje());
        respuesta.setDatos(resultado.datos());
        return respuesta;
    }

    /** Dirección que se usa en el control de intentos: la de la conexión, que el cliente no puede alterar. */
    static String origen(HttpServletRequest peticion) {
        return peticion == null ? "desconocido" : peticion.getRemoteAddr();
    }
}
