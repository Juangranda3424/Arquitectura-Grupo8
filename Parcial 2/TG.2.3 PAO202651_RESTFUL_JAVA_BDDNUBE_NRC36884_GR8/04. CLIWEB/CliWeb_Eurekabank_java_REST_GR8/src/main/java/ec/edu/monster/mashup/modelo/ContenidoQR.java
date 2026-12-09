package ec.edu.monster.mashup.modelo;

/**
 * Formato del texto codificado en el QR. Solo lleva un identificador aleatorio:
 * nunca cuentas, saldos ni datos personales.
 */
public final class ContenidoQR {

    private static final String PREFIJO = "EUREKABANK|PAY|";

    private ContenidoQR() {
    }

    public static String de(String token) {
        return PREFIJO + token;
    }
}
