package ec.edu.monster.mashup.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Pago tal como se muestra en el comprobante y en el historial. */
public class PagoDetalle {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final String referencia;
    private final String cliente;
    private final String comercio;
    private final BigDecimal importe;
    private final String moneda;
    private final String cuentaOrigen;
    private final String estado;
    private final LocalDateTime fecha;

    public PagoDetalle(String referencia, String cliente, String comercio, BigDecimal importe,
            String moneda, String cuentaOrigen, String estado, LocalDateTime fecha) {
        this.referencia = referencia;
        this.cliente = cliente;
        this.comercio = comercio;
        this.importe = importe;
        this.moneda = moneda;
        this.cuentaOrigen = cuentaOrigen;
        this.estado = estado;
        this.fecha = fecha;
    }

    public String getReferencia() {
        return referencia;
    }

    public String getCliente() {
        return cliente;
    }

    public String getComercio() {
        return comercio;
    }

    public String getImporteTexto() {
        return moneda + " " + Montos.formatear(importe);
    }

    public String getCuentaOrigen() {
        return cuentaOrigen;
    }

    public String getEstado() {
        return estado;
    }

    public String getFechaTexto() {
        return fecha == null ? "" : FECHA.format(fecha);
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public String getMoneda() {
        return moneda;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}
