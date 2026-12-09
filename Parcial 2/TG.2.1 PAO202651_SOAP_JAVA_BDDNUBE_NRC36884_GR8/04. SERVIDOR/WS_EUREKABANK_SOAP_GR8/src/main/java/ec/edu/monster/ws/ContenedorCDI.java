package ec.edu.monster.ws;

import jakarta.enterprise.inject.spi.CDI;

/**
 * Entrega el bean de un endpoint SOAP cuando el contenedor no llegó a inyectarlo.
 *
 * <p>Un Payara Server o un GlassFish completo publican los endpoints como beans y aplican el
 * {@code @Inject} de sus campos. El runtime JAX-WS (Metro) que el perfil {@code run} mete en el WAR
 * los instancia con {@code new}, así que el campo queda nulo; en ese caso el bean se le pide al
 * contenedor de CDI, que sí está activo. Cuando el campo ya trae un valor (contenedor que inyectó o
 * prueba que usó el constructor) ese valor manda y no se consulta CDI.
 */
public final class ContenedorCDI {

    private ContenedorCDI() {
    }

    /** El bean indicado, resuelto por CDI. */
    public static <T> T resolver(Class<T> tipo) {
        return CDI.current().select(tipo).get();
    }
}
