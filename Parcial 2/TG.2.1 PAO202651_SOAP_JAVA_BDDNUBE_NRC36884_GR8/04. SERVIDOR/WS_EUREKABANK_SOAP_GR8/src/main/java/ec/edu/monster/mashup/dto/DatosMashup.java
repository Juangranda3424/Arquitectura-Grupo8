package ec.edu.monster.mashup.dto;

/**
 * Datos neutrales que el controlador del Mashup entrega a la capa de protocolo. No conocen SOAP ni JAXB:
 * todo valor es texto (importes con punto decimal, fechas ISO-8601) y los campos sin valor van en {@code null}.
 * La capa {@code ws} los convierte a los tipos del contrato SOAP.
 */
public final class DatosMashup {

    private DatosMashup() {
    }

    public record Sesion(String clienteId, String nombre, String rol) {
    }

    public record Perfil(String nombreCompleto, String identificacion, String correo, String telefono) {
    }

    public record Cuenta(String id, String numero, String tipo, String saldo, String moneda, String estado) {
    }

    /** {@code tipo}: DEPOSITO, RETIRO, PAGO_QR_SALIDA o PAGO_QR_ENTRADA. */
    public record Movimiento(String fecha, String tipo, String valor, String descripcion,
            String saldoResultante) {
    }

    public record Operacion(String tipo, String valor, String saldoAnterior, String saldoNuevo,
            String numeroCuenta, String moneda) {
    }

    /** {@code fecha} no viene cuando las monedas son iguales y no se consultó la tasa. */
    public record Conversion(String importe, String origen, String destino, String tasa, String fecha,
            String resultado) {
    }

    /** {@code idQR} y {@code token} no vienen si el comercio no tiene un código vigente. */
    public record Comercio(String id, String nombre, String ruc, String numeroCuenta, String estado,
            String idQR, String token) {
    }

    /** {@code imagenBase64}: PNG del código, codificado en Base64. */
    public record Qr(String idQR, String contenido, String imagenBase64) {
    }

    public record DatosComercio(String nombre, String ruc, String direccion) {
    }

    public record Referencia(String referencia) {
    }

    public record Pago(String referencia, String cliente, String comercio, String importe, String moneda,
            String cuentaOrigen, String estado, String fecha) {
    }

    public record Agencia(String id, String codigo, String nombre, String direccion, String ciudad,
            String provincia, String telefono, String horario, String servicios, String latitud,
            String longitud) {
    }
}
