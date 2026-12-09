package ec.edu.monster.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.dto.Resultado;
import ec.edu.monster.excepciones.CodigoError;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

class CredencialesBasicTest {

    private static String basic(String texto) {
        return "Basic " + Base64.getEncoder().encodeToString(texto.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void leeUsuarioYClaveDeUnaCabeceraBasicValida() {
        CredencialesBasic.Credenciales c = CredencialesBasic.leer(basic("cromero:chicho")).orElseThrow();

        assertEquals("cromero", c.usuario());
        assertEquals("chicho", c.clave());
    }

    @Test
    void elEsquemaNoDistingueMayusculas() {
        assertTrue(CredencialesBasic.leer("basic " + basic("a:b").substring(6)).isPresent());
    }

    @Test
    void laClavePuedeContenerDosPuntos() {
        CredencialesBasic.Credenciales c = CredencialesBasic.leer(basic("cromero:a:b")).orElseThrow();

        assertEquals("cromero", c.usuario());
        assertEquals("a:b", c.clave());
    }

    @Test
    void laClaveVaciaSePasaTalCualParaQueLaValideElControlador() {
        CredencialesBasic.Credenciales c = CredencialesBasic.leer(basic("cromero:")).orElseThrow();

        assertEquals("", c.clave());
    }

    @Test
    void unaCabeceraAusenteOMalFormadaNoEntregaCredenciales() {
        assertFalse(CredencialesBasic.leer(null).isPresent());
        assertFalse(CredencialesBasic.leer("").isPresent());
        assertFalse(CredencialesBasic.leer("Bearer abc").isPresent());
        assertFalse(CredencialesBasic.leer("Basic").isPresent());
        assertFalse(CredencialesBasic.leer("Basic %%%no-es-base64").isPresent());
        assertFalse(CredencialesBasic.leer(basic("sin-dos-puntos")).isPresent());
    }

    @Test
    void sinCredencialesDevuelveAuth001SinEjecutarLaOperacion() {
        AtomicBoolean ejecutada = new AtomicBoolean();

        Resultado<String> r = CredencialesBasic.conCredenciales(null, c -> {
            ejecutada.set(true);
            return Resultado.exito("x");
        });

        assertFalse(ejecutada.get());
        assertEquals(Resultado.Estado.ERROR, r.estado());
        assertEquals(CodigoError.AUTH_001.getCodigo(), r.codigo());
        assertEquals(CodigoError.AUTH_001.getMensaje(), r.mensaje());
    }

    @Test
    void conCredencialesEjecutaLaOperacionConEllas() {
        Resultado<String> r = CredencialesBasic.conCredenciales(basic("cromero:chicho"),
                c -> Resultado.exito(c.usuario() + "/" + c.clave()));

        assertEquals("cromero/chicho", r.datos());
    }
}
