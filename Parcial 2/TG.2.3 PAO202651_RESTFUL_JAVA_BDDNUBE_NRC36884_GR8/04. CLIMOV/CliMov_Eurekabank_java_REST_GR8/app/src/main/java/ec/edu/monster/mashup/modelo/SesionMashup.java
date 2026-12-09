package ec.edu.monster.mashup.modelo;

/**
 * Sesión del usuario del Mashup (banca en línea). Es independiente de la {@code Sesion} del empleado del SOA: pueden
 * coexistir. El servidor no emite token: valida usuario y clave en cada operación, así que el cliente los conserva
 * mientras dura la sesión y los reenvía. Vive solo en memoria: nunca se guarda en disco ni se imprime.
 */
public class SesionMashup {

    public static final String ROL_ADMIN = "ADMIN";
    public static final String ROL_CLIENTE = "CLIENTE";

    private String usuario;
    private String clave;
    private String nombre;
    private String rol;

    /** Hay sesión mientras se conserva un usuario. */
    public boolean estaActiva() {
        return usuario != null;
    }

    public void iniciar(String usuario, String clave, String nombre, String rol) {
        this.usuario = usuario;
        this.clave = clave;
        this.nombre = nombre;
        this.rol = rol;
    }

    /** Borra todos los datos de la sesión. */
    public void limpiar() {
        iniciar(null, null, null, null);
    }

    /** Las credenciales para el servidor, o {@code null} si no hay sesión. */
    public AccesoMashup acceso() {
        return estaActiva() ? new AccesoMashup(usuario, clave) : null;
    }

    public boolean esAdmin() {
        return ROL_ADMIN.equals(rol);
    }

    public String getUsuario() { return usuario; }
    public String getNombre() { return nombre; }
    public String getRol() { return rol; }

    /** Sin la clave, para que nunca salga en un registro. */
    @Override
    public String toString() {
        return "SesionMashup[usuario=" + usuario + ", rol=" + rol + "]";
    }
}
