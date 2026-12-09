package ec.edu.monster.mashup.modelo;

/** Datos del formulario de alta de un comercio, tal como los escribió el administrador. */
public final class SolicitudComercio {

    private final String nombre;
    private final String ruc;
    private final String direccion;
    private final String telefono;
    private final String correo;

    public SolicitudComercio(String nombre, String ruc, String direccion, String telefono, String correo) {
        this.nombre = nombre;
        this.ruc = ruc;
        this.direccion = direccion;
        this.telefono = telefono;
        this.correo = correo;
    }

    public String getNombre() { return nombre; }
    public String getRuc() { return ruc; }
    public String getDireccion() { return direccion; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }
}
