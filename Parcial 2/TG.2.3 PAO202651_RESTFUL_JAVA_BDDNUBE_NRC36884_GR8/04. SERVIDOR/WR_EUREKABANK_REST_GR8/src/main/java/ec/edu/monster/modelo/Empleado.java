package ec.edu.monster.modelo;

/**
 * Empleado del banco (tabla empleado). Nunca lleva la clave.
 */
public record Empleado(
        String codigo,
        String paterno,
        String materno,
        String nombre,
        String ciudad,
        String direccion,
        String usuario) {

    public static final int LONGITUD_MAXIMA_USUARIO = 15;
    public static final int LONGITUD_MAXIMA_CLAVE = 15;
}
