package ec.edu.monster.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ec.edu.monster.controlador.ValidadorForma;
import ec.edu.monster.excepciones.CodigoError;
import ec.edu.monster.excepciones.ExcepcionMonster;
import org.junit.jupiter.api.Test;

class CuerpoJsonTest {

    private static void rechaza(String cuerpo) {
        ExcepcionMonster e = assertThrows(ExcepcionMonster.class, () -> CuerpoJson.leer(cuerpo));
        assertEquals(CodigoError.DATA_001, e.getError());
        assertEquals("Cuerpo de la petición inválido", e.getMessage());
    }

    @Test
    void leeLosCamposDeTextoTalCual() {
        CuerpoJson json = CuerpoJson.leer("{\"cuentaDestino\":\"00200002\",\"importe\":\"200.00\"}");

        assertEquals("00200002", json.texto("cuentaDestino"));
        assertEquals("200.00", json.texto("importe"));
    }

    @Test
    void losNombresSeBuscanSinDistinguirMayusculas() {
        CuerpoJson json = CuerpoJson.leer("{\"CuentaDestino\":\"00200002\",\"IMPORTE\":\"5\"}");

        assertEquals("00200002", json.texto("cuentaDestino"));
        assertEquals("5", json.texto("importe"));
    }

    @Test
    void losCamposDesconocidosSeIgnoran() {
        CuerpoJson json = CuerpoJson.leer("{\"importe\":\"5\",\"otro\":\"x\"}");

        assertEquals("5", json.texto("importe"));
    }

    @Test
    void unCampoAusenteONuloEsNulo() {
        CuerpoJson json = CuerpoJson.leer("{\"importe\":null}");

        assertNull(json.texto("importe"));
        assertNull(json.texto("cuentaDestino"));
    }

    @Test
    void unNumeroJsonSeEntregaConSuTextoParaQueLoValideElControlador() {
        CuerpoJson json = CuerpoJson.leer("{\"importe\":100.50,\"entero\":7}");

        assertEquals("100.50", json.texto("importe"));
        assertEquals("7", json.texto("entero"));
    }

    @Test
    void unNumeroConNotacionCientificaOConDemasiadosDecimalesLlegaTalCualYElValidadorLoRechaza() {
        CuerpoJson json = CuerpoJson.leer("{\"importe\":1E+2,\"otro\":10.999}");

        assertEquals("1E+2", json.texto("importe"));
        assertEquals("10.999", json.texto("otro"));
        for (String texto : new String[]{json.texto("importe"), json.texto("otro")}) {
            ExcepcionMonster e = assertThrows(ExcepcionMonster.class,
                    () -> ValidadorForma.decimalPositivo(texto, "importe", 10, 2));
            assertEquals(CodigoError.DATA_001, e.getError());
        }
    }

    @Test
    void unObjetoOUnaListaComoValorSeTrataComoAusente() {
        CuerpoJson json = CuerpoJson.leer("{\"importe\":{\"a\":1},\"cuentaDestino\":[1]}");

        assertNull(json.texto("importe"));
        assertNull(json.texto("cuentaDestino"));
    }

    @Test
    void unCuerpoVacioMalFormadoOQueNoEsUnObjetoDaData001() {
        rechaza(null);
        rechaza("");
        rechaza("   ");
        rechaza("{\"importe\":");
        rechaza("no es json");
        rechaza("[1,2]");
        rechaza("\"texto\"");
    }
}
