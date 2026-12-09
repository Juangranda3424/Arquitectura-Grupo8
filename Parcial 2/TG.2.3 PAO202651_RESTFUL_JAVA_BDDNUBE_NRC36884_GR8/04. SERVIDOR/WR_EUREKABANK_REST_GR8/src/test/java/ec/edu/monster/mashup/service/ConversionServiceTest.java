package ec.edu.monster.mashup.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ec.edu.monster.mashup.integration.ExcepcionProveedor;
import ec.edu.monster.mashup.integration.ProveedorTasas;
import ec.edu.monster.mashup.model.Conversion;
import ec.edu.monster.mashup.model.TasaCambio;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConversionServiceTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 12, 1);

    @Mock
    private ProveedorTasas proveedor;

    private ConversionService servicio;

    @BeforeEach
    void preparar() {
        servicio = new ConversionService(proveedor);
    }

    private String error(String importe, String origen, String destino) {
        return assertThrows(ExcepcionNegocio.class,
                () -> servicio.convertir(new BigDecimal(importe), origen, destino)).getMessage();
    }

    @Test
    void api03MultiplicaPorLaTasaYConservaLaFecha() {
        when(proveedor.obtenerTasa("USD", "EUR"))
                .thenReturn(new TasaCambio("USD", "EUR", new BigDecimal("0.91649"), FECHA));

        Conversion conversion = servicio.convertir(new BigDecimal("100"), "USD", "EUR");

        assertEquals(new BigDecimal("91.65"), conversion.getResultado());
        assertEquals("01/12/2026", conversion.getFechaTexto());
        assertEquals("1 USD = 0.91649 EUR", conversion.getTasaTexto());
    }

    @Test
    void elRedondeoEsHaciaArribaEnElMedio() {
        assertEquals(new BigDecimal("0.13"),
                ConversionService.calcular(new BigDecimal("0.25"), new BigDecimal("0.5")));
    }

    @Test
    void api06MonedasIgualesNoConsultanElServicio() {
        Conversion conversion = servicio.convertir(new BigDecimal("2500"), "USD", "USD");

        assertEquals(new BigDecimal("2500.00"), conversion.getResultado());
        assertNull(conversion.getFechaTexto());
        verifyNoInteractions(proveedor);
    }

    @Test
    void datosInvalidosSeRechazanSinConsultar() {
        assertEquals(ConversionService.IMPORTE_INVALIDO, error("-1", "USD", "EUR"));
        assertEquals(ConversionService.MONEDA_INVALIDA, error("1", "usd", "EUR"));
        assertEquals(ConversionService.MONEDA_INVALIDA, error("1", "USD", "EU/R"));
        assertEquals(ConversionService.MONEDA_INVALIDA, error("1", "USD", null));
        verifyNoInteractions(proveedor);
    }

    @Test
    void api04MonedaNoAdmitidaDaUnErrorControlado() {
        when(proveedor.obtenerTasa("USD", "XXX")).thenThrow(ExcepcionProveedor.monedaNoAdmitida("422"));

        assertEquals(ConversionService.MONEDA_NO_ADMITIDA, error("1", "USD", "XXX"));
    }

    @Test
    void api05ServicioCaidoSeInforma() {
        when(proveedor.obtenerTasa("USD", "EUR"))
                .thenThrow(ExcepcionProveedor.noDisponible("caído", null));

        assertEquals(ConversionService.SERVICIO_NO_DISPONIBLE, error("1", "USD", "EUR"));
    }
}
