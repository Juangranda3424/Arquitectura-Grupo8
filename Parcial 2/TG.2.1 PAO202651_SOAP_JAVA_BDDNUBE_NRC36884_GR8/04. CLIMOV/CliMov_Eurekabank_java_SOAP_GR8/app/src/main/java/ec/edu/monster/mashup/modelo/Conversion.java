package ec.edu.monster.mashup.modelo;

import java.math.BigDecimal;

/** Resultado informativo de una conversión; nunca modifica saldos. */
public final class Conversion {

    private final BigDecimal importe;
    private final String origen;
    private final String destino;
    private final BigDecimal tasa;
    private final String fecha;
    private final BigDecimal resultado;

    /** @param fecha fecha ISO de la tasa; {@code null} si las monedas son iguales y no se consultó la tasa */
    public Conversion(BigDecimal importe, String origen, String destino, BigDecimal tasa, String fecha,
            BigDecimal resultado) {
        this.importe = importe;
        this.origen = origen;
        this.destino = destino;
        this.tasa = tasa;
        this.fecha = fecha;
        this.resultado = resultado;
    }

    public BigDecimal getTasa() { return tasa; }
    public BigDecimal getResultado() { return resultado; }

    public String getImporteTexto() {
        return origen + " " + Montos.formatear(importe);
    }

    public String getResultadoTexto() {
        return destino + " " + Montos.formatear(resultado);
    }

    public String getTasaTexto() {
        return "1 " + origen + " = " + tasa.toPlainString() + " " + destino;
    }

    /** {@code null} si no se consultó la tasa. */
    public String getFechaTexto() {
        return fecha == null ? null : FechaTexto.fecha(fecha);
    }
}
