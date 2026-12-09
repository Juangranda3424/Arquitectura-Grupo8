package ec.edu.monster.mashup.model;

import java.io.Serializable;
import java.math.BigDecimal;

/** Efecto de un depósito o retiro; se muestra como tarjeta de resultado. */
public class ResultadoOperacion implements Serializable {

    private final TipoMovimiento tipo;
    private final BigDecimal valor;
    private final BigDecimal saldoAnterior;
    private final BigDecimal saldoNuevo;
    private final String numeroCuenta;
    private final String moneda;

    public ResultadoOperacion(TipoMovimiento tipo, BigDecimal valor, BigDecimal saldoAnterior,
            BigDecimal saldoNuevo, String numeroCuenta, String moneda) {
        this.tipo = tipo;
        this.valor = valor;
        this.saldoAnterior = saldoAnterior;
        this.saldoNuevo = saldoNuevo;
        this.numeroCuenta = numeroCuenta;
        this.moneda = moneda;
    }

    public BigDecimal getSaldoNuevo() {
        return saldoNuevo;
    }

    public boolean isSalida() {
        return tipo.isSalida();
    }

    public String getTitulo() {
        return tipo.getEtiqueta() + " registrado";
    }

    public String getMontoTexto() {
        return (tipo.isSalida() ? "-" : "+") + moneda + " " + Montos.formatear(valor);
    }

    public String getVariacionTexto() {
        return Montos.formatear(saldoAnterior) + " → " + Montos.formatear(saldoNuevo);
    }

    public String getPie() {
        return "Cuenta " + numeroCuenta;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public BigDecimal getSaldoAnterior() {
        return saldoAnterior;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public String getMoneda() {
        return moneda;
    }
}
