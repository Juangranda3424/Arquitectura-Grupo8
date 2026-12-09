package ec.edu.monster.mashup.modelo;

/** Fila de la lista de comercios del administrador. */
public class ComercioResumen {

    private final Long id;
    private final String nombre;
    private final String ruc;
    private final String numeroCuenta;
    private final String estado;
    private final Long idQR;
    private final String token;

    /** @param idQR nulo si el comercio no tiene un código vigente */
    public ComercioResumen(Long id, String nombre, String ruc, String numeroCuenta, String estado,
            Long idQR, String token) {
        this.id = id;
        this.nombre = nombre;
        this.ruc = ruc;
        this.numeroCuenta = numeroCuenta;
        this.estado = estado;
        this.idQR = idQR;
        this.token = token;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getRuc() {
        return ruc;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public String getEstado() {
        return estado;
    }

    public boolean isActivo() {
        return "ACTIVO".equals(estado);
    }

    public Long getIdQR() {
        return idQR;
    }

    public String getToken() {
        return token;
    }

    public String getContenidoQR() {
        return token == null ? null : ContenidoQR.de(token);
    }
}
