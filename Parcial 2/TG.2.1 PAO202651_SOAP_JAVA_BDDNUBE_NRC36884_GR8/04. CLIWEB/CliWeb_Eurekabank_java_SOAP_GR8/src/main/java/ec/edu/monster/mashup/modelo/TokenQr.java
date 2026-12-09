package ec.edu.monster.mashup.modelo;

import java.util.Locale;
import java.util.regex.Pattern;

/** Lectura del código de un QR de pago: acepta el contenido completo ({@code EUREKABANK|PAY|<token>}) o solo el token. */
public final class TokenQr {

    public static final String TOKEN_INVALIDO = "Código QR no válido";

    private static final String PREFIJO = "EUREKABANK|PAY|";
    private static final Pattern UUID_TEXTO = Pattern.compile(
            "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");

    private TokenQr() {
    }

    /** @return el token normalizado, o {@code null} si el texto no es un código válido */
    public static String leer(String texto) {
        String token = texto == null ? "" : texto.trim();
        if (token.startsWith(PREFIJO)) {
            token = token.substring(PREFIJO.length());
        }
        token = token.toLowerCase(Locale.ROOT);
        return UUID_TEXTO.matcher(token).matches() ? token : null;
    }
}
