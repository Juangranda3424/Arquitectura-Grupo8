package ec.edu.monster.excepciones;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ExcepcionMonsterTest {

    @Test
    void usaElMensajePorDefectoDelCatalogo() {
        ExcepcionMonster e = new ExcepcionMonster(CodigoError.CTA_001);

        assertEquals(CodigoError.CTA_001.getMensaje(), e.getMessage());
    }

    @Test
    void elMensajeEspecificoReemplazaAlPorDefecto() {
        ExcepcionMonster e = new ExcepcionMonster(CodigoError.DATA_001, "El campo importe es obligatorio");

        assertEquals("El campo importe es obligatorio", e.getMessage());
        assertEquals(CodigoError.DATA_001, e.getError());
    }

    @Test
    void exponeCodigoYCategoriaDelCatalogo() {
        ExcepcionMonster e = new ExcepcionMonster(CodigoError.CTA_004);

        assertEquals("CTA-004", e.getCodigo());
        assertEquals(CodigoError.Categoria.OPERACION_INVALIDA, e.getCategoria());
    }
}
