package ec.edu.monster.mashup.modelo;

/** Valores de la columna movimientos.tipo. */
public enum TipoMovimiento {
    DEPOSITO("Depósito", false),
    RETIRO("Retiro", true),
    PAGO_QR_SALIDA("Pago QR enviado", true),
    PAGO_QR_ENTRADA("Pago QR recibido", false);

    private final String etiqueta;
    private final boolean salida;

    TipoMovimiento(String etiqueta, boolean salida) {
        this.etiqueta = etiqueta;
        this.salida = salida;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** Indica si el movimiento resta saldo. */
    public boolean isSalida() {
        return salida;
    }
}
