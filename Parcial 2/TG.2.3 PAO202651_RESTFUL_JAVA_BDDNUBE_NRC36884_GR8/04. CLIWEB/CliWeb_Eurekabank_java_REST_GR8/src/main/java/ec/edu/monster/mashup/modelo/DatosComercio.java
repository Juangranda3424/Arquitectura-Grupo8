package ec.edu.monster.mashup.modelo;

/** Datos del comercio que el cliente revisa antes de pagar. */
public class DatosComercio {

    private final String nombre;
    private final String ruc;
    private final String direccion;

    public DatosComercio(String nombre, String ruc, String direccion) {
        this.nombre = nombre;
        this.ruc = ruc;
        this.direccion = direccion;
    }

    public String getNombre() {
        return nombre;
    }

    public String getRuc() {
        return ruc;
    }

    public String getDireccion() {
        return direccion;
    }
}
