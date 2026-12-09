package ec.edu.monster.mashup.controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.mashup.api.ExcepcionMashup;
import ec.edu.monster.mashup.modelo.OpcionMenu;
import ec.edu.monster.mashup.modelo.TokenQr;
import ec.edu.monster.mashup.modelo.UsuarioSesion;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

class ControladoresMashupTest {

    private static final String TOKEN = "a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0";

    // ---- Menú por rol ----

    private static List<String> rutas(UsuarioSesion u) {
        return DashboardMashupServlet.opcionesPara(u).stream().map(OpcionMenu::getRuta).toList();
    }

    @Test
    void elClienteVeSusModulosYNoElDeComercios() {
        List<String> rutas = rutas(new UsuarioSesion(1L, "Juan", UsuarioSesion.ROL_CLIENTE));

        assertTrue(rutas.containsAll(List.of("/mashup/cuentas", "/mashup/movimientos", "/mashup/conversion",
                "/mashup/pago-qr", "/mashup/pagos/historial", "/mashup/agencias", "/mashup/perfil")));
        assertFalse(rutas.contains("/mashup/admin/comercios"));
    }

    @Test
    void elAdministradorSoloVeComerciosAgenciasYPerfil() {
        assertEquals(List.of("/mashup/admin/comercios", "/mashup/agencias", "/mashup/perfil"),
                rutas(new UsuarioSesion(3L, "Admin", UsuarioSesion.ROL_ADMIN)));
    }

    // ---- Token del QR ----

    @Test
    void elTokenSeAceptaConOSinElPrefijoYSeNormaliza() {
        assertEquals(TOKEN, TokenQr.leer(TOKEN));
        assertEquals(TOKEN, TokenQr.leer("  EUREKABANK|PAY|" + TOKEN.toUpperCase() + " "));
    }

    @Test
    void unTokenQueNoEsUnUuidSeRechaza() {
        assertNull(TokenQr.leer(null));
        assertNull(TokenQr.leer(""));
        assertNull(TokenQr.leer("EUREKABANK|PAY|123"));
        assertNull(TokenQr.leer("OTRO|PAY|" + TOKEN));
        assertNull(TokenQr.leer(TOKEN + "x"));
    }

    // ---- Claves de idempotencia del pago ----

    /** Sesión mínima en memoria. */
    private static HttpSession sesion() {
        Map<String, Object> atributos = new HashMap<>();
        InvocationHandler h = (proxy, metodo, args) -> switch (metodo.getName()) {
            case "getAttribute" -> atributos.get(args[0]);
            case "setAttribute" -> atributos.put((String) args[0], args[1]);
            case "removeAttribute" -> atributos.remove(args[0]);
            default -> throw new UnsupportedOperationException(metodo.getName());
        };
        return (HttpSession) Proxy.newProxyInstance(HttpSession.class.getClassLoader(),
                new Class<?>[] {HttpSession.class}, h);
    }

    @Test
    void unaClaveEmitidaSoloValeParaElTokenQueSeMostro() {
        HttpSession s = sesion();

        String clave = SolicitudesPago.emitir(s, TOKEN);

        assertTrue(SolicitudesPago.esValida(s, clave, TOKEN));
        assertFalse(SolicitudesPago.esValida(s, clave, "otro-token"));
        assertFalse(SolicitudesPago.esValida(s, "clave-inventada", TOKEN));
        assertFalse(SolicitudesPago.esValida(s, null, TOKEN));
        assertFalse(SolicitudesPago.esValida(s, clave, null));
        assertFalse(SolicitudesPago.esValida(sesion(), clave, TOKEN), "otra sesión no la reconoce");
    }

    @Test
    void sePuedenEmitirVariasClavesPeroSoloSeConservanLasUltimas() {
        HttpSession s = sesion();
        String primera = SolicitudesPago.emitir(s, TOKEN);
        String ultima = null;
        for (int i = 0; i < 25; i++) {
            ultima = SolicitudesPago.emitir(s, TOKEN);
        }

        assertFalse(SolicitudesPago.esValida(s, primera, TOKEN), "la más antigua se descarta");
        assertTrue(SolicitudesPago.esValida(s, ultima, TOKEN));
    }

    // ---- Qué errores trata cada pantalla ----

    @Test
    void soloNegocioRelanzaLosErroresDeSesionYDePermisoYDejaPasarLosDemas() {
        ExcepcionMashup sesion = new ExcepcionMashup(ExcepcionMashup.AUTH_001, "x");
        ExcepcionMashup permiso = new ExcepcionMashup(ExcepcionMashup.PERM_001, "x");

        assertThrows(ExcepcionMashup.class, () -> ContextoMashup.soloNegocio(sesion));
        assertThrows(ExcepcionMashup.class, () -> ContextoMashup.soloNegocio(permiso));
        ContextoMashup.soloNegocio(new ExcepcionMashup("MSH-002", "Saldo insuficiente"));
        ContextoMashup.soloNegocio(new ExcepcionMashup(ExcepcionMashup.RED, "Servidor no disponible"));
    }
}
