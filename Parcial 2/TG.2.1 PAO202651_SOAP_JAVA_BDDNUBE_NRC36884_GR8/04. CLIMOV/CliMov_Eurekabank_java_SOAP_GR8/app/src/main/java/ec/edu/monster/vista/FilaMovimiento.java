package ec.edu.monster.vista;

/**
 * Un movimiento de la lista de la pantalla de movimientos, tal como lo entrega el servidor (la vista aplica el formato de
 * {@link Formato}). {@code cuentaReferencia} es {@code null} cuando no aplica (solo existe en las transferencias). Inmutable.
 */
public final class FilaMovimiento {

    public final String numero;
    public final String fecha;
    public final String tipo;
    public final String accion;
    public final String importe;
    public final String empleado;
    public final String cuentaReferencia;

    public FilaMovimiento(String numero, String fecha, String tipo, String accion, String importe, String empleado,
            String cuentaReferencia) {
        this.numero = numero;
        this.fecha = fecha;
        this.tipo = tipo;
        this.accion = accion;
        this.importe = importe;
        this.empleado = empleado;
        this.cuentaReferencia = cuentaReferencia;
    }
}
