package ec.edu.monster.mashup.filtro;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.mashup.modelo.UsuarioSesion;
import org.junit.jupiter.api.Test;

class RutasMashupTest {

    private static final UsuarioSesion CLIENTE = new UsuarioSesion(1L, "Juan", UsuarioSesion.ROL_CLIENTE);
    private static final UsuarioSesion ADMIN = new UsuarioSesion(3L, "Admin", UsuarioSesion.ROL_ADMIN);

    @Test
    void soloElLoginEsPublico() {
        assertTrue(RutasMashup.esPublica("/mashup/login"));
        assertFalse(RutasMashup.esPublica("/mashup/dashboard"));
        assertFalse(RutasMashup.esPublica("/mashup/login/otra"));
        assertFalse(RutasMashup.esPublica("/mashup/loginx"));
    }

    @Test
    void lasRutasDeAdministradorSoloLasUsaElAdministrador() {
        for (String ruta : new String[] {"/mashup/admin/comercios", "/mashup/admin/qr/generar", "/mashup/admin/qr/imagen"}) {
            assertTrue(RutasMashup.permitida(ruta, ADMIN), ruta);
            assertFalse(RutasMashup.permitida(ruta, CLIENTE), ruta);
        }
    }

    @Test
    void lasRutasDelClienteNoLasUsaElAdministrador() {
        for (String ruta : new String[] {"/mashup/cuentas", "/mashup/movimientos", "/mashup/conversion",
                "/mashup/pago-qr", "/mashup/pago/qr", "/mashup/pago/confirmar", "/mashup/pago/comprobante",
                "/mashup/pagos/historial"}) {
            assertTrue(RutasMashup.permitida(ruta, CLIENTE), ruta);
            assertFalse(RutasMashup.permitida(ruta, ADMIN), ruta);
        }
    }

    @Test
    void panelPerfilYAgenciasSonDeCualquierRol() {
        for (String ruta : new String[] {"/mashup/dashboard", "/mashup/perfil", "/mashup/agencias",
                "/mashup/api/agencias", "/mashup/logout"}) {
            assertTrue(RutasMashup.permitida(ruta, CLIENTE), ruta);
            assertTrue(RutasMashup.permitida(ruta, ADMIN), ruta);
        }
    }

    @Test
    void unPrefijoParecidoNoHeredaLaRestriccion() {
        // /mashup/administracion no es /mashup/admin
        assertTrue(RutasMashup.permitida("/mashup/administracion", CLIENTE));
    }

    @Test
    void elTokenCsrfSeComparaExactoYSinTokenSeRechaza() {
        assertTrue(RutasMashup.tokenValido("abc123", "abc123"));
        assertFalse(RutasMashup.tokenValido("abc123", "abc124"));
        assertFalse(RutasMashup.tokenValido("abc123", null));
        assertFalse(RutasMashup.tokenValido(null, "abc123"));
        assertFalse(RutasMashup.tokenValido(42, "42"));
    }
}
