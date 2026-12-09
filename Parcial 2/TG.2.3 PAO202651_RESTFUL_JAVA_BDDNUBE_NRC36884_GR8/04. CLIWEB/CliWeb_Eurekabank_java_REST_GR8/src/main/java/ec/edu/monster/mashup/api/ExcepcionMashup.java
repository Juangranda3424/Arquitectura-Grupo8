package ec.edu.monster.mashup.api;

/**
 * Error de una operación del Mashup. {@code mensaje} es apto para mostrarse al usuario. {@code codigo} es el del servidor
 * ({@code AUTH-001}, {@code PERM-001}, {@code MSH-002}...) o uno propio del cliente: {@value #RED} si no hubo respuesta y
 * {@value #SRV_000} si la respuesta no se entiende.
 */
public class ExcepcionMashup extends RuntimeException {

    public static final String RED = "RED";
    public static final String SRV_000 = "SRV-000";
    /** Credenciales no válidas; durante una operación significa que la sesión ya no es válida. */
    public static final String AUTH_001 = "AUTH-001";
    /** El usuario no tiene permiso para la operación. */
    public static final String PERM_001 = "PERM-001";

    private static final long serialVersionUID = 1L;

    private final String codigo;

    public ExcepcionMashup(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public ExcepcionMashup(String codigo, String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }

    public boolean esSesionNoValida() {
        return AUTH_001.equals(codigo);
    }

    public boolean esSinPermiso() {
        return PERM_001.equals(codigo);
    }

    /** El servidor no respondió o respondió algo ilegible: no es un error del usuario. */
    public boolean esTecnico() {
        return RED.equals(codigo) || SRV_000.equals(codigo);
    }
}
