package ec.edu.monster.mashup.modelo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.math.BigDecimal;

import org.junit.Test;

/** Presentación de fechas, importes y códigos QR (igual que el Mashup web). */
public class ModeloMashupTest {

    private static final String TOKEN = "a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0";

    // ---- Fechas ----

    @Test
    public void lasFechasIsoSePresentanComoEnElWeb() {
        assertEquals("01/12/2026", FechaTexto.fecha("2026-12-01"));
        assertEquals("01/12/2026", FechaTexto.fecha("2026-12-01T16:49:06"));
        assertEquals("01/12/2026 16:49", FechaTexto.fechaHora("2026-12-01T16:49:06"));
        assertEquals("01/12/2026 16:49:06", FechaTexto.fechaHoraSegundos("2026-12-01T16:49:06"));
        assertEquals("01/12/2026 16:49", FechaTexto.fechaHoraSegundos("2026-12-01T16:49"));
    }

    @Test
    public void unaFechaIlegibleSeRechazaEnLugarDeMostrarBasura() {
        String[] invalidas = {null, "", "ayer", "2026/12/01", "2026-12-01 16:49:06", "2026-12-01T16"};
        for (String texto : invalidas) {
            try {
                FechaTexto.fechaHora(texto);
                fail("Debía rechazar: " + texto);
            } catch (IllegalArgumentException esperado) {
                // correcto
            }
        }
    }

    // ---- Importes ----

    @Test
    public void losImportesLlevanSeparadorDeMilesYDosDecimales() {
        assertEquals("2,500.00", Montos.formatear(new BigDecimal("2500")));
        assertEquals("0.50", Montos.formatear(new BigDecimal("0.5")));
        assertEquals("1,234,567.89", Montos.formatear(new BigDecimal("1234567.891")));
    }

    @Test
    public void elImporteSeFormateaConSignoSegunElTipoDeMovimiento() {
        MovimientoDetalle deposito = new MovimientoDetalle("2026-12-01T10:00:00", TipoMovimiento.DEPOSITO,
                new BigDecimal("50"), "Depósito bancario", new BigDecimal("1050"));
        MovimientoDetalle pago = new MovimientoDetalle("2026-12-01T10:00:00", TipoMovimiento.PAGO_QR_SALIDA,
                new BigDecimal("3"), "Pago QR", new BigDecimal("1047"));

        assertEquals("+50.00", deposito.getValorTexto());
        assertFalse(deposito.isSalida());
        assertEquals("-3.00", pago.getValorTexto());
        assertTrue(pago.isSalida());
        assertEquals("Pago QR enviado", pago.getTipoTexto());
    }

    // ---- QR ----

    @Test
    public void elTokenSeAceptaConOSinElPrefijoYSeNormaliza() {
        assertEquals(TOKEN, TokenQr.leer(TOKEN));
        assertEquals(TOKEN, TokenQr.leer("  EUREKABANK|PAY|" + TOKEN.toUpperCase() + " "));
    }

    @Test
    public void unTokenQueNoEsUnUuidSeRechaza() {
        assertNull(TokenQr.leer(null));
        assertNull(TokenQr.leer(""));
        assertNull(TokenQr.leer("EUREKABANK|PAY|123"));
        assertNull(TokenQr.leer("OTRO|PAY|" + TOKEN));
        assertNull(TokenQr.leer(TOKEN + "x"));
    }

    @Test
    public void elContenidoDelQrDeUnComercioUsaElPrefijoDelPago() {
        ComercioResumen conQr = new ComercioResumen(1L, "Super", "1799999999001", "99000012345", "ACTIVO", 3L, TOKEN);
        ComercioResumen sinQr = new ComercioResumen(2L, "Farmacia", "1788888888001", "99000054321", "INACTIVO", null, null);

        assertEquals("EUREKABANK|PAY|" + TOKEN, conQr.getContenidoQr());
        assertTrue(conQr.isActivo());
        assertNull(sinQr.getContenidoQr());
        assertFalse(sinQr.isActivo());
    }
}
