package ec.edu.monster.mashup.controlador;

/** Un módulo del panel del Mashup. {@code clave} identifica el destino; {@code icono} es el nombre del ícono Lucide. */
public final class OpcionMashup {

    public static final String CUENTAS = "CUENTAS";
    public static final String MOVIMIENTOS = "MOVIMIENTOS";
    public static final String CONVERSION = "CONVERSION";
    public static final String PAGO_QR = "PAGO_QR";
    public static final String HISTORIAL_PAGOS = "HISTORIAL_PAGOS";
    public static final String COMERCIOS = "COMERCIOS";
    public static final String AGENCIAS = "AGENCIAS";
    public static final String PERFIL = "PERFIL";

    public final String clave;
    public final String titulo;
    public final String descripcion;
    public final String icono;

    OpcionMashup(String clave, String titulo, String descripcion, String icono) {
        this.clave = clave;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.icono = icono;
    }
}
