package ec.edu.monster.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * Los cálculos son funciones puras: se prueban sin base de datos y sin dobles.
 */
class CuentaServicioCalculosTest {

    @Test
    void elDepositoSumaExactamenteElImporte() {
        BigDecimal saldo = CuentaServicio.calcularSaldoTrasDeposito(
                new BigDecimal("6900.00"), new BigDecimal("100"));

        assertEquals(new BigDecimal("7000.00"), saldo);
    }

    @Test
    void elRetiroRestaExactamenteElImporte() {
        BigDecimal saldo = CuentaServicio.calcularSaldoTrasRetiro(
                new BigDecimal("7000.00"), new BigDecimal("50.25"));

        assertEquals(new BigDecimal("6949.75"), saldo);
    }

    @Test
    void losDecimalesSonExactosYNoAcumulanErrorDePuntoFlotante() {
        BigDecimal saldo = CuentaServicio.calcularSaldoTrasDeposito(
                new BigDecimal("0.10"), new BigDecimal("0.20"));

        assertEquals(new BigDecimal("0.30"), saldo);
    }

    @Test
    void elSaldoIgualAlImporteEsSuficiente() {
        assertTrue(CuentaServicio.haySaldoSuficiente(new BigDecimal("100.00"), new BigDecimal("100")));
    }

    @Test
    void elSaldoMayorAlImporteEsSuficiente() {
        assertTrue(CuentaServicio.haySaldoSuficiente(new BigDecimal("100.01"), new BigDecimal("100")));
    }

    @Test
    void elSaldoMenorAlImporteNoEsSuficiente() {
        assertFalse(CuentaServicio.haySaldoSuficiente(new BigDecimal("99.99"), new BigDecimal("100")));
    }
}
