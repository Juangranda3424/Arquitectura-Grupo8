package ec.edu.monster.mashup.filtro;

import ec.edu.monster.mashup.modelo.UsuarioSesion;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Reglas de acceso por ruta del Mashup (rutas relativas al contexto de la aplicación). Al añadir un módulo, declarar aquí
 * su ruta. Son lógica pura, para probarla sin contenedor.
 */
public final class RutasMashup {

    static final String LOGIN = "/mashup/login";

    private static final List<String> PUBLICAS = List.of(LOGIN);
    private static final List<String> SOLO_ADMIN = List.of("/mashup/admin");
    private static final List<String> SOLO_CLIENTE = List.of("/mashup/cuentas", "/mashup/movimientos",
            "/mashup/conversion", "/mashup/pago-qr", "/mashup/pago", "/mashup/pagos");

    private RutasMashup() {
    }

    static boolean esPublica(String ruta) {
        return PUBLICAS.contains(ruta);
    }

    /** {@code true} si el usuario autenticado puede entrar a la ruta; el resto de rutas son de cualquier rol. */
    static boolean permitida(String ruta, UsuarioSesion usuario) {
        if (coincide(SOLO_ADMIN, ruta)) {
            return usuario.isAdmin();
        }
        if (coincide(SOLO_CLIENTE, ruta)) {
            return UsuarioSesion.ROL_CLIENTE.equals(usuario.rol());
        }
        return true;
    }

    /** Compara el token de la sesión con el recibido, en tiempo constante. */
    static boolean tokenValido(Object esperado, String recibido) {
        return esperado instanceof String token && recibido != null
                && MessageDigest.isEqual(token.getBytes(StandardCharsets.UTF_8), recibido.getBytes(StandardCharsets.UTF_8));
    }

    private static boolean coincide(List<String> bases, String ruta) {
        return bases.stream().anyMatch(base -> ruta.equals(base) || ruta.startsWith(base + "/"));
    }
}
