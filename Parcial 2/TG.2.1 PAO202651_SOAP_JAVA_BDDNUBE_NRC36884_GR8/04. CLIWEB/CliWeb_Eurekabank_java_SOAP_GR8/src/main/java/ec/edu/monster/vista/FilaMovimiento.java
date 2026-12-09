package ec.edu.monster.vista;

/** Un movimiento de la tabla, con los textos del servidor ({@code cuentaReferencia} es nula si no aplica). */
public record FilaMovimiento(String numero, String fecha, String tipo, String accion, String importe, String empleado,
        String cuentaReferencia) implements java.io.Serializable {
}
