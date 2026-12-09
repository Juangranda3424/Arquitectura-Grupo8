package ec.edu.monster.mashup.modelo;

/** Datos del formulario de alta de un comercio, tal como llegan. */
public record SolicitudComercio(String nombre, String ruc, String direccion, String telefono, String correo) {

    public String getNombre() {
        return nombre;
    }

    public String getRuc() {
        return ruc;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }
}
