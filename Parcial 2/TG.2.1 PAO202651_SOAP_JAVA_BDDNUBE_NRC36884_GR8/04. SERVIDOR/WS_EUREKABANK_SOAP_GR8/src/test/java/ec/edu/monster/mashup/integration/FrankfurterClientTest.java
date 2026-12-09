package ec.edu.monster.mashup.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ec.edu.monster.mashup.model.TasaCambio;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class FrankfurterClientTest {

    private final HttpClient http = mock(HttpClient.class);
    private final FrankfurterClient cliente = new FrankfurterClient(http);

    private void responde(int estado, String cuerpo) throws Exception {
        HttpResponse<?> respuesta = mock(HttpResponse.class);
        when(respuesta.statusCode()).thenReturn(estado);
        doReturn(cuerpo).when(respuesta).body();
        doReturn(respuesta).when(http).send(any(), any());
    }

    private ExcepcionProveedor falla() {
        return assertThrows(ExcepcionProveedor.class, () -> cliente.obtenerTasa("USD", "EUR"));
    }

    @Test
    void leeLaTasaExactaYLaFecha() throws Exception {
        responde(200, "{\"date\":\"2026-12-01\",\"base\":\"USD\",\"quote\":\"EUR\",\"rate\":0.91649}");

        TasaCambio tasa = cliente.obtenerTasa("USD", "EUR");

        assertEquals(new BigDecimal("0.91649"), tasa.tasa());
        assertEquals(LocalDate.of(2026, 12, 1), tasa.fecha());
    }

    @Test
    void un422SignificaMonedaNoAdmitida() throws Exception {
        responde(422, "{\"status\":422,\"message\":\"invalid currency: XXX\"}");

        assertTrue(falla().isMonedaNoAdmitida());
    }

    @Test
    void errorDelServidorCuerpoIlegibleOSinTasaSonServicioNoDisponible() throws Exception {
        responde(500, "");
        assertFalse(falla().isMonedaNoAdmitida());
        responde(200, "<html>");
        assertFalse(falla().isMonedaNoAdmitida());
        responde(200, "{\"date\":\"2026-12-01\"}");
        assertFalse(falla().isMonedaNoAdmitida());
    }

    @Test
    void sinRedEsServicioNoDisponible() throws Exception {
        when(http.send(any(), any())).thenThrow(new IOException("sin red"));

        assertFalse(falla().isMonedaNoAdmitida());
    }
}
