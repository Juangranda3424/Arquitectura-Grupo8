package ec.edu.monster.mashup.service;

/**
 * Error de negocio: su mensaje es apto para mostrarse al usuario. El {@link Tipo} dice de qué clase es, para
 * que la capa REST lo traduzca a su código del catálogo y a su HTTP. Sin tipo explícito es una
 * {@link Tipo#OPERACION} no permitida por las reglas del negocio.
 */
public class ExcepcionNegocio extends RuntimeException {

    public enum Tipo {
        /** El dato recibido no tiene la forma esperada. */
        VALIDACION,
        /** Credenciales incorrectas. */
        AUTENTICACION,
        /** Demasiados intentos de acceso fallidos. */
        BLOQUEO,
        /** El recurso no existe (o no es del usuario, que se responde igual). */
        NO_ENCONTRADO,
        /** Choca con un registro existente. */
        CONFLICTO,
        /** Una regla del negocio impide la operación. */
        OPERACION,
        /** Un servicio externo no responde o no admite la consulta. */
        SERVICIO_EXTERNO
    }

    private final Tipo tipo;

    public ExcepcionNegocio(String mensaje) {
        this(Tipo.OPERACION, mensaje);
    }

    public ExcepcionNegocio(Tipo tipo, String mensaje) {
        super(mensaje);
        this.tipo = tipo;
    }

    public Tipo getTipo() {
        return tipo;
    }
}
