package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.Verificador.falso;
import static ec.edu.monster.pruebas.Verificador.igual;
import static ec.edu.monster.pruebas.Verificador.verdadero;

import ec.edu.monster.servicios.CuentaServicio;
import java.math.BigDecimal;

/**
 * Pruebas manuales de la capa de servicios: los cálculos, que son funciones puras sin acceso a
 * datos. Cada prueba replica un método de CuentaServicioCalculosTest.
 */
public class PruebasServicio {

    public static void main(String[] args) {
        System.exit(ejecutar(1).resumen());
    }

    public static Verificador ejecutar(int primera) {
        Verificador v = new Verificador("Pruebas de servicio", primera);
        PruebasServicio p = new PruebasServicio();

        v.ejecutar("El depósito suma exactamente el importe", p::elDepositoSumaExactamenteElImporte);
        v.ejecutar("El retiro resta exactamente el importe", p::elRetiroRestaExactamenteElImporte);
        v.ejecutar("Los decimales son exactos, sin error de punto flotante",
                p::losDecimalesSonExactosYNoAcumulanErrorDePuntoFlotante);
        v.ejecutar("Un saldo igual al importe es suficiente (frontera)",
                p::elSaldoIgualAlImporteEsSuficiente);
        v.ejecutar("Un saldo menor al importe no es suficiente", p::elSaldoMenorAlImporteNoEsSuficiente);

        return v;
    }

    /** Réplica de CuentaServicioCalculosTest.elDepositoSumaExactamenteElImporte */
    private void elDepositoSumaExactamenteElImporte() {
        BigDecimal saldo = CuentaServicio.calcularSaldoTrasDeposito(
                new BigDecimal("6900.00"), new BigDecimal("100"));

        igual(new BigDecimal("7000.00"), saldo);
    }

    /** Réplica de CuentaServicioCalculosTest.elRetiroRestaExactamenteElImporte */
    private void elRetiroRestaExactamenteElImporte() {
        BigDecimal saldo = CuentaServicio.calcularSaldoTrasRetiro(
                new BigDecimal("7000.00"), new BigDecimal("50.25"));

        igual(new BigDecimal("6949.75"), saldo);
    }

    /** Réplica de CuentaServicioCalculosTest.losDecimalesSonExactosYNoAcumulanErrorDePuntoFlotante */
    private void losDecimalesSonExactosYNoAcumulanErrorDePuntoFlotante() {
        BigDecimal saldo = CuentaServicio.calcularSaldoTrasDeposito(
                new BigDecimal("0.10"), new BigDecimal("0.20"));

        igual(new BigDecimal("0.30"), saldo);
    }

    /** Réplica de CuentaServicioCalculosTest.elSaldoIgualAlImporteEsSuficiente */
    private void elSaldoIgualAlImporteEsSuficiente() {
        verdadero(CuentaServicio.haySaldoSuficiente(new BigDecimal("100.00"), new BigDecimal("100")),
                "un saldo de 100.00 alcanza para un importe de 100");
    }

    /** Réplica de CuentaServicioCalculosTest.elSaldoMenorAlImporteNoEsSuficiente */
    private void elSaldoMenorAlImporteNoEsSuficiente() {
        falso(CuentaServicio.haySaldoSuficiente(new BigDecimal("99.99"), new BigDecimal("100")),
                "un saldo de 99.99 alcanza para un importe de 100");
    }
}
