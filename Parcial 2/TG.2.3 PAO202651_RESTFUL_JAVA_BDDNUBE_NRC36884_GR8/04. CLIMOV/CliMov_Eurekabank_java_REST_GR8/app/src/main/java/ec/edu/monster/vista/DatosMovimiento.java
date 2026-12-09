package ec.edu.monster.vista;

/**
 * Lo que muestra la tarjeta de resultado de una operación que cambia un saldo, tal como lo entrega el servidor
 * (la vista aplica el formato). {@code suma} es verdadero si el saldo sube (depósito, destino de una transferencia).
 * Inmutable.
 */
public final class DatosMovimiento {

    public final String titulo;
    public final boolean suma;
    public final String importe;
    public final String saldoAnterior;
    public final String saldoNuevo;
    public final String cuenta;
    public final String numeroMovimiento;

    public DatosMovimiento(String titulo, boolean suma, String importe, String saldoAnterior, String saldoNuevo,
            String cuenta, String numeroMovimiento) {
        this.titulo = titulo;
        this.suma = suma;
        this.importe = importe;
        this.saldoAnterior = saldoAnterior;
        this.saldoNuevo = saldoNuevo;
        this.cuenta = cuenta;
        this.numeroMovimiento = numeroMovimiento;
    }
}
