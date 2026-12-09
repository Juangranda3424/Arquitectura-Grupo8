package ec.edu.monster.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.dto.MovimientoDetalleRespuesta;
import ec.edu.monster.dto.Resultado;
import ec.edu.monster.api.contrato.MovimientoDetalle;
import ec.edu.monster.api.contrato.RespuestaMovimientos;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class MovimientoMapeadorTest {

    @Test
    void laListaConservaElOrdenYConvierteTodoATexto() {
        List<MovimientoDetalleRespuesta> datos = List.of(
                new MovimientoDetalleRespuesta("00200001", 16, LocalDate.of(2026, 10, 26),
                        "Transferencia salida", "SALIDA", new BigDecimal("200"),
                        "Romero Carlos Alberto", "00200002"),
                new MovimientoDetalleRespuesta("00200001", 15, LocalDate.of(2022, 3, 15),
                        "Deposito", "INGRESO", new BigDecimal("1000.5"), "Ramos Angelica", null));

        RespuestaMovimientos respuesta = MovimientoMapeador.aRespuestaMovimientos(Resultado.exito(datos));

        assertEquals("OK", respuesta.getEstado());
        assertEquals(2, respuesta.getMovimientos().size());
        MovimientoDetalle primero = respuesta.getMovimientos().get(0);
        assertEquals("16", primero.getNumeroMovimiento());
        assertEquals("2026-10-26", primero.getFecha());
        assertEquals("200.00", primero.getImporte());
        assertEquals("SALIDA", primero.getAccion());
        assertEquals("00200002", primero.getCuentaReferencia());
        MovimientoDetalle segundo = respuesta.getMovimientos().get(1);
        assertEquals("15", segundo.getNumeroMovimiento());
        assertEquals("1000.50", segundo.getImporte());
    }

    @Test
    void laCuentaDeReferenciaQuedaSinValorCuandoElMovimientoNoEsUnaTransferencia() {
        List<MovimientoDetalleRespuesta> datos = List.of(new MovimientoDetalleRespuesta("00100001", 8,
                LocalDate.of(2026, 10, 26), "Deposito", "INGRESO", new BigDecimal("100"),
                "Romero Carlos Alberto", null));

        RespuestaMovimientos respuesta = MovimientoMapeador.aRespuestaMovimientos(Resultado.exito(datos));

        assertNull(respuesta.getMovimientos().get(0).getCuentaReferencia());
    }

    @Test
    void unErrorDevuelveLaListaVaciaPeroNuncaNula() {
        RespuestaMovimientos respuesta = MovimientoMapeador.aRespuestaMovimientos(
                Resultado.error("CTA-001", "La cuenta no existe"));

        assertEquals("ERROR", respuesta.getEstado());
        assertEquals("CTA-001", respuesta.getCodigo());
        assertNotNull(respuesta.getMovimientos());
        assertTrue(respuesta.getMovimientos().isEmpty());
    }

    @Test
    void unaCuentaSinMovimientosDevuelveExitoConListaVacia() {
        RespuestaMovimientos respuesta = MovimientoMapeador.aRespuestaMovimientos(
                Resultado.exito(List.of()));

        assertEquals("OK", respuesta.getEstado());
        assertTrue(respuesta.getMovimientos().isEmpty());
    }
}
