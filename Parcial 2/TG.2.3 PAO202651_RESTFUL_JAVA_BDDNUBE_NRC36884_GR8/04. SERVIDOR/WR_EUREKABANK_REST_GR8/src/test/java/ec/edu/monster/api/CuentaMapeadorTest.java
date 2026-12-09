package ec.edu.monster.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import ec.edu.monster.dto.OperacionCuentaRespuesta;
import ec.edu.monster.dto.Resultado;
import ec.edu.monster.dto.TransferenciaRespuesta;
import ec.edu.monster.api.contrato.RespuestaDeposito;
import ec.edu.monster.api.contrato.RespuestaRetiro;
import ec.edu.monster.api.contrato.RespuestaTransferencia;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CuentaMapeadorTest {

    private static final OperacionCuentaRespuesta OPERACION = new OperacionCuentaRespuesta(
            "00100001", new BigDecimal("100"), new BigDecimal("6900.00"), new BigDecimal("7000.00"), 8);

    @Test
    void unDepositoExitosoSeEscribeComoTextoConDosDecimales() {
        RespuestaDeposito respuesta = CuentaMapeador.aRespuestaDeposito(Resultado.exito(OPERACION));

        assertEquals("OK", respuesta.getEstado());
        assertEquals("200", respuesta.getCodigo());
        assertEquals("00100001", respuesta.getCodigoCuenta());
        assertEquals("100.00", respuesta.getImporte());
        assertEquals("6900.00", respuesta.getSaldoAnterior());
        assertEquals("7000.00", respuesta.getSaldoNuevo());
        assertEquals("8", respuesta.getNumeroMovimiento());
    }

    @Test
    void unRetiroExitosoSeEscribeComoTextoConDosDecimales() {
        RespuestaRetiro respuesta = CuentaMapeador.aRespuestaRetiro(Resultado.exito(OPERACION));

        assertEquals("OK", respuesta.getEstado());
        assertEquals("100.00", respuesta.getImporte());
        assertEquals("7000.00", respuesta.getSaldoNuevo());
        assertEquals("8", respuesta.getNumeroMovimiento());
    }

    @Test
    void unErrorDeDepositoCopiaSoloLaEnvoltura() {
        RespuestaDeposito respuesta = CuentaMapeador.aRespuestaDeposito(
                Resultado.error("CTA-001", "La cuenta no existe"));

        assertEquals("ERROR", respuesta.getEstado());
        assertEquals("CTA-001", respuesta.getCodigo());
        assertEquals("La cuenta no existe", respuesta.getMensaje());
        assertNull(respuesta.getSaldoNuevo());
        assertNull(respuesta.getNumeroMovimiento());
    }

    @Test
    void unaTransferenciaExitosaIncluyeLosSaldosDeAmbasCuentas() {
        TransferenciaRespuesta datos = new TransferenciaRespuesta("00200001", "00200002",
                new BigDecimal("200"), new BigDecimal("7000.00"), new BigDecimal("6800.00"),
                new BigDecimal("6800.00"), new BigDecimal("7000.00"), 16, 4);

        RespuestaTransferencia respuesta = CuentaMapeador.aRespuestaTransferencia(Resultado.exito(datos));

        assertEquals("OK", respuesta.getEstado());
        assertEquals("00200001", respuesta.getCuentaOrigen());
        assertEquals("00200002", respuesta.getCuentaDestino());
        assertEquals("200.00", respuesta.getImporte());
        assertEquals("7000.00", respuesta.getSaldoAnteriorOrigen());
        assertEquals("6800.00", respuesta.getSaldoNuevoOrigen());
        assertEquals("6800.00", respuesta.getSaldoAnteriorDestino());
        assertEquals("7000.00", respuesta.getSaldoNuevoDestino());
        assertEquals("16", respuesta.getNumeroMovimientoOrigen());
        assertEquals("4", respuesta.getNumeroMovimientoDestino());
    }

    @Test
    void unErrorDeTransferenciaCopiaSoloLaEnvoltura() {
        RespuestaTransferencia respuesta = CuentaMapeador.aRespuestaTransferencia(
                Resultado.error("CTA-004", "Saldo insuficiente"));

        assertEquals("ERROR", respuesta.getEstado());
        assertEquals("CTA-004", respuesta.getCodigo());
        assertNull(respuesta.getSaldoNuevoOrigen());
        assertNull(respuesta.getCuentaDestino());
    }
}
