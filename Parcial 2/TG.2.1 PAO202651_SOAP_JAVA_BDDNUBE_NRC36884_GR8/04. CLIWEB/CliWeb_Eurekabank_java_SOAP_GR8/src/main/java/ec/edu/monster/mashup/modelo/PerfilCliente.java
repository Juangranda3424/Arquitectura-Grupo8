package ec.edu.monster.mashup.modelo;

/** Datos del cliente que se muestran en la vista de perfil. */
public class PerfilCliente {

    private final String nombreCompleto;
    private final String identificacion;
    private final String correo;
    private final String telefono;

    public PerfilCliente(String nombreCompleto, String identificacion, String correo, String telefono) {
        this.nombreCompleto = nombreCompleto;
        this.identificacion = identificacion;
        this.correo = correo;
        this.telefono = telefono;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public String getCorreo() {
        return correo;
    }

    public String getTelefono() {
        return telefono;
    }
}
