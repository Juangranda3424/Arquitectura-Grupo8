package ec.edu.monster.mashup.modelo;

import java.math.BigDecimal;

/** Fila del historial de una cuenta. */
public final class MovimientoDetalle {

    private final String fecha;
    private final TipoMovimiento tipo;
    private final BigDecimal valor;
    private final String descripcion;
    private final BigDecimal saldoResultante;

    /** @param fecha fecha y hora ISO-8601 tal como llega del servidor */
    public MovimientoDetalle(String fecha, TipoMovimiento tipo, BigDecimal valor, String descripcion,
            BigDecimal saldoResultante) {
        this.fecha = fecha;
        this.tipo = tipo;
        this.valor = valor;
        this.descripcion = descripcion;
        this.saldoResultante = saldoResultante;
    }

    public String getFechaTexto() {
        return FechaTexto.fechaHora(fecha);
    }

    public String getTipoTexto() {
        return tipo.getEtiqueta();
    }

    public boolean isSalida() {
        return tipo.isSalida();
    }

    /** Importe con signo: el color nunca es el único indicador. */
    public String getValorTexto() {
        return (tipo.isSalida() ? "-" : "+") + Montos.formatear(valor);
    }

    public String getDescripcion() { return descripcion; }

    public String getSaldoTexto() {
        return Montos.formatear(saldoResultante);
    }
}
