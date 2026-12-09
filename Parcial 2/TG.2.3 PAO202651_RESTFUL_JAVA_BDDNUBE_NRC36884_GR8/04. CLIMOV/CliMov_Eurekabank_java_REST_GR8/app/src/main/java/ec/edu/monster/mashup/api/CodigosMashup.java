package ec.edu.monster.mashup.api;

import ec.edu.monster.excepciones.ExcepcionServicio;

/** Códigos del servidor que las pantallas del Mashup tratan de forma especial. */
public final class CodigosMashup {

    /** Credenciales no válidas; durante una operación significa que la sesión ya no es válida. */
    public static final String AUTH_001 = "AUTH-001";
    /** El usuario no tiene permiso para la operación. */
    public static final String PERM_001 = "PERM-001";

    public static final String MENSAJE_SESION_NO_VALIDA = "Su sesión ya no es válida, inicie sesión nuevamente";

    private CodigosMashup() {
    }

    /** {@code true} si el servidor ya no reconoce al usuario: hay que volver al acceso. */
    public static boolean esSesionNoValida(ExcepcionServicio e) {
        return AUTH_001.equals(e.getCodigo());
    }

    public static boolean esSinPermiso(ExcepcionServicio e) {
        return PERM_001.equals(e.getCodigo());
    }
}
