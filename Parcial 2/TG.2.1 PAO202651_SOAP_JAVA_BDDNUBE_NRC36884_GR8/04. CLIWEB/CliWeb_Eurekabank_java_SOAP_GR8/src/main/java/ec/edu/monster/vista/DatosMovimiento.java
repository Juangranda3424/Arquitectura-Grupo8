package ec.edu.monster.vista;

import java.io.Serializable;

/**
 * Lo que muestra la tarjeta de resultado de una operación que cambia un saldo, tal como lo entrega el servidor (el JSP
 * aplica el formato con {@code Formato}). {@code suma} es verdadero si el saldo sube (depósito, destino de una transferencia).
 *
 * Es una clase con getters, no un {@code record}: las expresiones EL de Payara 7 no ven los accesores de un {@code record}.
 */
public final class DatosMovimiento implements Serializable {

    private final String estado;
    private final boolean suma;
    private final String importe;
    private final String saldoAnterior;
    private final String saldoNuevo;
    private final String cuenta;
    private final String numeroMovimiento;

    public DatosMovimiento(String estado, boolean suma, String importe, String saldoAnterior, String saldoNuevo,
            String cuenta, String numeroMovimiento) {
        this.estado = estado;
        this.suma = suma;
        this.importe = importe;
        this.saldoAnterior = saldoAnterior;
        this.saldoNuevo = saldoNuevo;
        this.cuenta = cuenta;
        this.numeroMovimiento = numeroMovimiento;
    }

    public String getEstado() { return estado; }
    public boolean isSuma() { return suma; }
    public String getImporte() { return importe; }
    public String getSaldoAnterior() { return saldoAnterior; }
    public String getSaldoNuevo() { return saldoNuevo; }
    public String getCuenta() { return cuenta; }
    public String getNumeroMovimiento() { return numeroMovimiento; }
}
