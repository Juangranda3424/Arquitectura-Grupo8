package ec.edu.monster.mashup.servicios;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.mashup.api.CodigosMashup;
import ec.edu.monster.mashup.modelo.AccesoMashup;
import ec.edu.monster.mashup.modelo.SesionMashup;

import org.junit.Test;

/** Las credenciales de cada operación salen de la sesión; sin sesión responde como credenciales inválidas. */
public class ServicioMashupTest {

    /** Servicio mínimo para probar la base. */
    private static final class Servicio extends ServicioMashup {
        Servicio(SesionMashup sesion) {
            super(sesion);
        }

        AccesoMashup credenciales() {
            return acceso();
        }
    }

    @Test
    public void conSesionEntregaLasCredencialesDeLaSesion() {
        SesionMashup sesion = new SesionMashup();
        sesion.iniciar("jperez", "Cliente123*", "Juan Pérez", "CLIENTE");

        AccesoMashup acceso = new Servicio(sesion).credenciales();

        assertEquals("jperez", acceso.getUsuario());
        assertEquals("Cliente123*", acceso.getClave());
    }

    @Test
    public void sinSesionResponde401ComoElServidorParaVolverAlAcceso() {
        try {
            new Servicio(new SesionMashup()).credenciales();
            fail("Debía lanzar ExcepcionServicio");
        } catch (ExcepcionServicio e) {
            assertEquals(CodigosMashup.AUTH_001, e.getCodigo());
            assertEquals(CodigosMashup.MENSAJE_SESION_NO_VALIDA, e.getMessage());
        }
    }

    @Test
    public void laSesionDelMashupEsIndependienteDeLaDelSoa() {
        // Dos SesionMashup distintas no comparten estado; y la clase no depende de modelo.Sesion (SOA)
        SesionMashup a = new SesionMashup();
        SesionMashup b = new SesionMashup();
        a.iniciar("jperez", "x", "Juan", "CLIENTE");

        assertEquals(false, b.estaActiva());
        assertSame(null, b.acceso());
    }
}
