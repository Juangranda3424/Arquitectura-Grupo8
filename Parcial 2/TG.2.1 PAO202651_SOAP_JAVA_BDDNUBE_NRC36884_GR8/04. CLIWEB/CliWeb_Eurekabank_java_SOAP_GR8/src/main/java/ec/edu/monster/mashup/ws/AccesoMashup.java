package ec.edu.monster.mashup.ws;

import java.io.Serializable;

/**
 * Credenciales del usuario del Mashup. Viven solo en su {@code HttpSession} del servidor del cliente web, nunca en el
 * navegador, y viajan al servidor SOAP como parámetros {@code usuario} y {@code clave} en cada operación.
 */
public record AccesoMashup(String usuario, String clave) implements Serializable {

    /** Sin la clave, para que nunca salga en un registro. */
    @Override
    public String toString() {
        return "AccesoMashup[usuario=" + usuario + "]";
    }
}
