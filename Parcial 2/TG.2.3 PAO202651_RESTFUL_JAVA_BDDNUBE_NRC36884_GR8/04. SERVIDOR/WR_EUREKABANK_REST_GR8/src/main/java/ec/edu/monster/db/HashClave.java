package ec.edu.monster.db;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Hash con el que se guarda la clave del usuario en la base de datos. Es el mismo valor que
 * produce {@code SHA()} de MySQL: SHA-1 en 40 caracteres hexadecimales en minúscula.
 */
public final class HashClave {

    private static final String ALGORITMO = "SHA-1";

    private HashClave() {
    }

    public static String calcular(String clave) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITMO);
            return HexFormat.of().formatHex(digest.digest(clave.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
