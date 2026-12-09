package ec.edu.monster.mashup.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Resultado informativo de una conversión; nunca modifica saldos. */
public class Conversion {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final BigDecimal importe;
    private final String origen;
    private final String destino;
    private final BigDecimal tasa;
    private final LocalDate fecha;
    private final BigDecimal resultado;

    /** @param fecha nula cuando las monedas son iguales y no se consultó la tasa */
    public Conversion(BigDecimal importe, String origen, String destino, BigDecimal tasa,
            LocalDate fecha, BigDecimal resultado) {
        this.importe = importe;
        this.origen = origen;
        this.destino = destino;
        this.tasa = tasa;
        this.fecha = fecha;
        this.resultado = resultado;
    }

    public BigDecimal getTasa() {
        return tasa;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public BigDecimal getResultado() {
        return resultado;
    }

    public String getImporteTexto() {
        return origen + " " + Montos.formatear(importe);
    }

    public String getResultadoTexto() {
        return destino + " " + Montos.formatear(resultado);
    }

    public String getTasaTexto() {
        return "1 " + origen + " = " + tasa.toPlainString() + " " + destino;
    }

    public String getFechaTexto() {
        return fecha == null ? null : FECHA.format(fecha);
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public String getOrigen() {
        return origen;
    }

    public String getDestino() {
        return destino;
    }
}
