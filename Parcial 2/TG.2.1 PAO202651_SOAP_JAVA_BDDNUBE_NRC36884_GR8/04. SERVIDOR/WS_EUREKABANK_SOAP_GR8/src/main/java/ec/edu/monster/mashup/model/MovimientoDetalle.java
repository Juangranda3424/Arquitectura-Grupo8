package ec.edu.monster.mashup.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Fila del historial de una cuenta. */
public class MovimientoDetalle {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final LocalDateTime fecha;
    private final TipoMovimiento tipo;
    private final BigDecimal valor;
    private final String descripcion;
    private final BigDecimal saldoResultante;

    public MovimientoDetalle(LocalDateTime fecha, TipoMovimiento tipo, BigDecimal valor,
            String descripcion, BigDecimal saldoResultante) {
        this.fecha = fecha;
        this.tipo = tipo;
        this.valor = valor;
        this.descripcion = descripcion;
        this.saldoResultante = saldoResultante;
    }

    public String getFechaTexto() {
        return FECHA.format(fecha);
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

    public String getDescripcion() {
        return descripcion;
    }

    public String getSaldoTexto() {
        return Montos.formatear(saldoResultante);
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public BigDecimal getSaldoResultante() {
        return saldoResultante;
    }
}
