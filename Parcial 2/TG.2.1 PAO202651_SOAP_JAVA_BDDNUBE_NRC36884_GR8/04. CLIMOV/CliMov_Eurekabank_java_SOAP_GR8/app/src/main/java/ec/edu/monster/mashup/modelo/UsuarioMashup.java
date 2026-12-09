package ec.edu.monster.mashup.modelo;

/** Datos del usuario que devuelve el login (nunca la clave). */
public final class UsuarioMashup {

    private final Long clienteId;
    private final String nombre;
    private final String rol;

    public UsuarioMashup(Long clienteId, String nombre, String rol) {
        this.clienteId = clienteId;
        this.nombre = nombre;
        this.rol = rol;
    }

    public Long getClienteId() { return clienteId; }
    public String getNombre() { return nombre; }
    public String getRol() { return rol; }
}
