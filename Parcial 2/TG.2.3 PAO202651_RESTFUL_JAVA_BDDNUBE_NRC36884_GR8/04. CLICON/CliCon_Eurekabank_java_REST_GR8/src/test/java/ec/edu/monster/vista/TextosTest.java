package ec.edu.monster.vista;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TextosTest {

    @Test
    void monedaAgregaElSimboloElSeparadorDeMilesYDosDecimales() {
        assertEquals("$7,000.00", Textos.moneda("7000.00"));
        assertEquals("$50.50", Textos.moneda("50.5"));
        assertEquals("$1,234,567.89", Textos.moneda("1234567.89"));
    }

    @Test
    void unTextoQueNoEsUnDecimalSeMuestraTalCual() {
        assertEquals("abc", Textos.moneda("abc"));
        assertEquals("", Textos.moneda(""));
        assertEquals(null, Textos.moneda(null));
    }

    @Test
    void elSaludoLlevaElNombreYElPaternoEntreSignosDeExclamacion() {
        assertEquals("¡Hola de nuevo Carlos Alberto Romero!", Textos.saludo("Carlos Alberto", "Romero"));
    }

    @Test
    void laMarcaEsLaIdentidadCompartidaDelGrupoOcho() {
        assertEquals("EUREKABANK · GRUPO 8", Textos.MARCA);
        assertEquals("Grupo 8 · Arquitectura de Software", Textos.SUBTITULO);
        assertEquals("Kevin Asmal · Josué Guallichico · Juan Granda", Textos.INTEGRANTES);
        assertEquals("Cliente de consola · REST · Java", Textos.CLIENTE);
    }
}
