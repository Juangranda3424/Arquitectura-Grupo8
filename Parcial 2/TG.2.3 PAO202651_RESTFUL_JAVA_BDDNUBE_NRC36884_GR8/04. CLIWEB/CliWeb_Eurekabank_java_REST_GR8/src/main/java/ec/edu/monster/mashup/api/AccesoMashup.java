package ec.edu.monster.mashup.api;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Credenciales del usuario del Mashup. Viven solo en su {@code HttpSession} del servidor del cliente web, nunca en el
 * navegador, y viajan al servidor REST en {@code Authorization: Basic} en cada petición.
 */
public record AccesoMashup(String usuario, String clave) implements Serializable {

    /** Valor completo de la cabecera {@code Authorization}. */
    public String cabecera() {
        return "Basic " + Base64.getEncoder().encodeToString((usuario + ":" + clave).getBytes(StandardCharsets.UTF_8));
    }

    /** Sin la clave, para que nunca salga en un registro. */
    @Override
    public String toString() {
        return "AccesoMashup[usuario=" + usuario + "]";
    }
}
