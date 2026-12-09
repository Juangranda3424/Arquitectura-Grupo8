package ec.edu.monster.mashup.modelo;

import java.math.BigDecimal;

/** Cuenta tal como la muestran las vistas. */
public class CuentaResumen {

    private final Long id;
    private final String numero;
    private final String tipo;
    private final BigDecimal saldo;
    private final String moneda;
    private final String estado;

    public CuentaResumen(Long id, String numero, String tipo, BigDecimal saldo, String moneda, String estado) {
        this.id = id;
        this.numero = numero;
        this.tipo = tipo;
        this.saldo = saldo;
        this.moneda = moneda;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public String getTipo() {
        return tipo;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public String getSaldoTexto() {
        return Montos.formatear(saldo);
    }

    public String getMoneda() {
        return moneda;
    }

    public String getEstado() {
        return estado;
    }

    public boolean isActiva() {
        return "ACTIVA".equals(estado);
    }
}
