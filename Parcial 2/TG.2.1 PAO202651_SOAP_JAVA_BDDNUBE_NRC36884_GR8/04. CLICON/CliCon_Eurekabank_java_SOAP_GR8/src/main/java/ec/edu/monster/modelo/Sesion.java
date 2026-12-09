package ec.edu.monster.modelo;

/**
 * Sesión del empleado. El servidor no usa tokens ni guarda sesión: valida usuario y clave en cada operación, así que
 * el cliente los conserva mientras dura la sesión y los reenvía. Vive solo en memoria: nunca se guarda en disco ni se
 * imprime. Hay una sola para toda la ejecución.
 */
public class Sesion {

    private String usuario;
    private String clave;
    private String codigoEmpleado;
    private String nombre;
    private String paterno;
    private String materno;

    /** Hay sesión mientras se conserva un usuario. */
    public boolean estaActiva() {
        return usuario != null;
    }

    public void iniciar(String usuario, String clave, String codigoEmpleado, String nombre, String paterno,
            String materno) {
        this.usuario = usuario;
        this.clave = clave;
        this.codigoEmpleado = codigoEmpleado;
        this.nombre = nombre;
        this.paterno = paterno;
        this.materno = materno;
    }

    /** Borra todos los datos de la sesión. */
    public void limpiar() {
        iniciar(null, null, null, null, null, null);
    }

    public String getUsuario() { return usuario; }
    public String getClave() { return clave; }
    public String getCodigoEmpleado() { return codigoEmpleado; }
    public String getNombre() { return nombre; }
    public String getPaterno() { return paterno; }
    public String getMaterno() { return materno; }
}
