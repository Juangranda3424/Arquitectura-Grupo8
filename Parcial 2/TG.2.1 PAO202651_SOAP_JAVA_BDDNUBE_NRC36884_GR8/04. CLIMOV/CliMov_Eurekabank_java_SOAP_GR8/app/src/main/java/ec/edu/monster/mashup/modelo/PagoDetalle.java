package ec.edu.monster.mashup.modelo;

import java.math.BigDecimal;

/** Pago tal como se muestra en el comprobante y en el historial. */
public final class PagoDetalle {

    private final String referencia;
    private final String cliente;
    private final String comercio;
    private final BigDecimal importe;
    private final String moneda;
    private final String cuentaOrigen;
    private final String estado;
    private final String fecha;

    /** @param fecha fecha y hora ISO-8601, o {@code null} */
    public PagoDetalle(String referencia, String cliente, String comercio, BigDecimal importe, String moneda,
            String cuentaOrigen, String estado, String fecha) {
        this.referencia = referencia;
        this.cliente = cliente;
        this.comercio = comercio;
        this.importe = importe;
        this.moneda = moneda;
        this.cuentaOrigen = cuentaOrigen;
        this.estado = estado;
        this.fecha = fecha;
    }

    public String getReferencia() { return referencia; }
    public String getCliente() { return cliente; }
    public String getComercio() { return comercio; }
    public String getCuentaOrigen() { return cuentaOrigen; }
    public String getEstado() { return estado; }

    public String getImporteTexto() {
        return moneda + " " + Montos.formatear(importe);
    }

    public String getFechaTexto() {
        return fecha == null ? "" : FechaTexto.fechaHoraSegundos(fecha);
    }
}
