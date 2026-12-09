package ec.edu.monster.api;

import ec.edu.monster.dto.Resultado;
import ec.edu.monster.excepciones.CodigoError;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;
import java.util.function.Function;

/**
 * Extrae las credenciales del empleado de la cabecera {@code Authorization: Basic} (ENDPOINTS_REST.md 2).
 * Una cabecera ausente o mal formada equivale a credenciales no enviadas: AUTH-001 sin llegar al servicio.
 * Nunca registra la cabecera.
 */
public final class CredencialesBasic {

    private static final String ESQUEMA = "Basic ";

    public record Credenciales(String usuario, String clave) {
    }

    private CredencialesBasic() {
    }

    /**
     * Vacío si no hay cabecera, el esquema no es Basic, el base64 es inválido o falta el «:».
     * La clave es todo lo que sigue al primer «:», de modo que puede contenerlo.
     */
    public static Optional<Credenciales> leer(String cabecera) {
        if (cabecera == null) {
            return Optional.empty();
        }
        String valor = cabecera.strip();
        if (!valor.regionMatches(true, 0, ESQUEMA, 0, ESQUEMA.length())) {
            return Optional.empty();
        }
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(valor.substring(ESQUEMA.length()).strip());
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
        String texto = new String(bytes, StandardCharsets.UTF_8);
        int separador = texto.indexOf(':');
        if (separador < 0) {
            return Optional.empty();
        }
        return Optional.of(new Credenciales(texto.substring(0, separador), texto.substring(separador + 1)));
    }

    /**
     * Ejecuta la operación con las credenciales de la cabecera, o devuelve AUTH-001 sin ejecutarla
     * si no hay credenciales utilizables.
     */
    public static <T> Resultado<T> conCredenciales(String cabecera,
            Function<Credenciales, Resultado<T>> operacion) {
        return leer(cabecera).map(operacion).orElseGet(() ->
                Resultado.error(CodigoError.AUTH_001.getCodigo(), CodigoError.AUTH_001.getMensaje()));
    }
}
