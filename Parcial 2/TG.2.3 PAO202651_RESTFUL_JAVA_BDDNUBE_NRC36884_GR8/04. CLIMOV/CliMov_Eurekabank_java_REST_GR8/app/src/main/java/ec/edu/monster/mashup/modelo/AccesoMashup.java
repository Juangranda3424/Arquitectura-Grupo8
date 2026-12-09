package ec.edu.monster.mashup.modelo;

/** Credenciales de una petición al servidor ({@code Authorization: Basic} por petición). Inmutable. */
public final class AccesoMashup {

    private final String usuario;
    private final String clave;

    public AccesoMashup(String usuario, String clave) {
        this.usuario = usuario;
        this.clave = clave;
    }

    public String getUsuario() { return usuario; }
    public String getClave() { return clave; }

    /** Sin la clave, para que nunca salga en un registro. */
    @Override
    public String toString() {
        return "AccesoMashup[usuario=" + usuario + "]";
    }
}
