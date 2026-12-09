package ec.edu.monster.mashup.modelo;

/** Fila de la lista de comercios del administrador. */
public final class ComercioResumen {

    private final Long id;
    private final String nombre;
    private final String ruc;
    private final String numeroCuenta;
    private final String estado;
    private final Long idQr;
    private final String token;

    /** @param idQr nulo si el comercio no tiene un código vigente */
    public ComercioResumen(Long id, String nombre, String ruc, String numeroCuenta, String estado, Long idQr,
            String token) {
        this.id = id;
        this.nombre = nombre;
        this.ruc = ruc;
        this.numeroCuenta = numeroCuenta;
        this.estado = estado;
        this.idQr = idQr;
        this.token = token;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getRuc() { return ruc; }
    public String getNumeroCuenta() { return numeroCuenta; }
    public String getEstado() { return estado; }
    public Long getIdQr() { return idQr; }
    public String getToken() { return token; }

    public boolean isActivo() {
        return "ACTIVO".equals(estado);
    }

    public String getContenidoQr() {
        return token == null ? null : TokenQr.PREFIJO + token;
    }
}
