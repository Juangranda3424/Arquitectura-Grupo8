package ec.edu.monster.mashup.controlador;

import jakarta.servlet.http.HttpSession;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Claves de idempotencia emitidas en la sesión, cada una ligada al token que se mostró. Un POST con una clave que este
 * servidor no emitió se rechaza. El servidor REST aplica además la restricción única en la base: repetir una clave nunca
 * cobra dos veces.
 */
final class SolicitudesPago {

    private static final String ATRIBUTO = "solicitudesPago";
    private static final int MAXIMO = 20;

    private SolicitudesPago() {
    }

    @SuppressWarnings("unchecked")
    static String emitir(HttpSession sesion, String token) {
        synchronized (sesion) {
            Map<String, String> emitidas = (Map<String, String>) sesion.getAttribute(ATRIBUTO);
            LinkedHashMap<String, String> copia = emitidas == null ? new LinkedHashMap<>() : new LinkedHashMap<>(emitidas);
            while (copia.size() >= MAXIMO) {
                copia.remove(copia.keySet().iterator().next());
            }
            String clave = UUID.randomUUID().toString();
            copia.put(clave, token);
            sesion.setAttribute(ATRIBUTO, copia);
            return clave;
        }
    }

    static boolean esValida(HttpSession sesion, String clave, String token) {
        return clave != null && token != null
                && sesion.getAttribute(ATRIBUTO) instanceof Map<?, ?> emitidas
                && token.equals(emitidas.get(clave));
    }
}
