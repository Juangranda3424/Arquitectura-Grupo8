package ec.edu.monster.vista;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TemaTest {

    @Test
    void elNombreDelTemaSeReconoceEnEspanolYEnIngles() {
        assertEquals(Tema.CLARO, Tema.porNombre("claro"));
        assertEquals(Tema.CLARO, Tema.porNombre(" Light "));
        assertEquals(Tema.OSCURO, Tema.porNombre("OSCURO"));
        assertEquals(Tema.OSCURO, Tema.porNombre("dark"));
        assertNull(Tema.porNombre("otro"));
        assertNull(Tema.porNombre(null));
    }

    @Test
    void elTemaOpuestoAlternaEntreClaroYOscuro() {
        assertEquals(Tema.OSCURO, Tema.CLARO.opuesto());
        assertEquals(Tema.CLARO, Tema.OSCURO.opuesto());
        assertEquals("claro", Tema.CLARO.nombre());
        assertEquals("oscuro", Tema.OSCURO.nombre());
    }

    @Test
    void cadaTemaDefineLosOchoColoresDeLaInterfaz() {
        for (Tema tema : Tema.values()) {
            for (Tema.Rol rol : Tema.Rol.values()) {
                assertTrue(tema.codigo(rol).startsWith("38;5;"), "falta el color " + rol + " en " + tema);
            }
        }
    }
}
