package ec.edu.monster.vista;

/**
 * Lo que muestra la tarjeta de resultado de una operación que cambia un saldo, tal como lo entrega el servidor
 * (la vista aplica el formato). {@code suma} es verdadero si el saldo sube (depósito, destino de una transferencia).
 */
public record DatosMovimiento(String estado, boolean suma, String importe, String saldoAnterior, String saldoNuevo,
        String cuenta, String numeroMovimiento) {
}
