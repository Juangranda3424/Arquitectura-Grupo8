package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.Verificador.igual;
import static ec.edu.monster.pruebas.Verificador.verdadero;

import ec.edu.monster.api.ConversorTexto;
import ec.edu.monster.api.CuentaMapeador;
import ec.edu.monster.api.MovimientoMapeador;
import ec.edu.monster.api.contrato.RespuestaMovimientos;
import ec.edu.monster.api.contrato.RespuestaTransferencia;
import ec.edu.monster.dto.Resultado;
import ec.edu.monster.dto.TransferenciaRespuesta;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;

/**
 * Pruebas manuales de los mapeadores y de la conversión a texto del contrato.
 * Cada prueba replica un método de ConversorTextoTest, CuentaMapeadorTest o MovimientoMapeadorTest.
 */
public class PruebasMapeador {

    public static void main(String[] args) {
        System.exit(ejecutar(1).resumen());
    }

    public static Verificador ejecutar(int primera) {
        Verificador v = new Verificador("Pruebas de mapeador", primera);
        PruebasMapeador p = new PruebasMapeador();

        v.ejecutar("El decimal lleva siempre dos decimales y punto",
                p::elDecimalSiempreLlevaDosDecimalesYPunto);
        v.ejecutar("La fecha se escribe en ISO-8601", p::laFechaSeEscribeEnIso8601);
        v.ejecutar("La transferencia incluye los saldos de ambas cuentas",
                p::unaTransferenciaExitosaIncluyeLosSaldosDeAmbasCuentas);
        v.ejecutar("Un error devuelve la lista vacía, nunca nula",
                p::unErrorDevuelveLaListaVaciaPeroNuncaNula);

        return v;
    }

    /**
     * Estado nuevo para cada prueba (equivale al @BeforeEach de JUnit): una configuración
     * regional que usa coma decimal, para comprobar que el texto no depende de ella.
     */
    private void preparar() {
        Locale.setDefault(Locale.forLanguageTag("es-EC"));
    }

    /** Réplica de ConversorTextoTest.elDecimalSiempreLlevaDosDecimalesYPunto */
    private void elDecimalSiempreLlevaDosDecimalesYPunto() {
        preparar();

        igual("100.00", ConversorTexto.decimal(new BigDecimal("100")));
        igual("7000.50", ConversorTexto.decimal(new BigDecimal("7000.5")));
        igual("0.30", ConversorTexto.decimal(new BigDecimal("0.30")));
    }

    /** Réplica de ConversorTextoTest.laFechaSeEscribeEnIso8601 */
    private void laFechaSeEscribeEnIso8601() {
        preparar();

        igual("2026-10-26", ConversorTexto.fecha(LocalDate.of(2026, 10, 26)));
        igual("2022-01-06", ConversorTexto.fecha(LocalDate.of(2022, 1, 6)));
    }

    /** Réplica de CuentaMapeadorTest.unaTransferenciaExitosaIncluyeLosSaldosDeAmbasCuentas */
    private void unaTransferenciaExitosaIncluyeLosSaldosDeAmbasCuentas() {
        preparar();
        TransferenciaRespuesta datos = new TransferenciaRespuesta("00200001", "00200002",
                new BigDecimal("200"), new BigDecimal("7000.00"), new BigDecimal("6800.00"),
                new BigDecimal("6800.00"), new BigDecimal("7000.00"), 16, 4);

        RespuestaTransferencia respuesta = CuentaMapeador.aRespuestaTransferencia(Resultado.exito(datos));

        igual("OK", respuesta.getEstado());
        igual("00200001", respuesta.getCuentaOrigen());
        igual("00200002", respuesta.getCuentaDestino());
        igual("200.00", respuesta.getImporte());
        igual("7000.00", respuesta.getSaldoAnteriorOrigen());
        igual("6800.00", respuesta.getSaldoNuevoOrigen());
        igual("6800.00", respuesta.getSaldoAnteriorDestino());
        igual("7000.00", respuesta.getSaldoNuevoDestino());
        igual("16", respuesta.getNumeroMovimientoOrigen());
        igual("4", respuesta.getNumeroMovimientoDestino());
    }

    /** Réplica de MovimientoMapeadorTest.unErrorDevuelveLaListaVaciaPeroNuncaNula */
    private void unErrorDevuelveLaListaVaciaPeroNuncaNula() {
        preparar();

        RespuestaMovimientos respuesta = MovimientoMapeador.aRespuestaMovimientos(
                Resultado.error("CTA-001", "La cuenta no existe"));

        igual("ERROR", respuesta.getEstado());
        igual("CTA-001", respuesta.getCodigo());
        verdadero(respuesta.getMovimientos() != null, "la lista no es nula");
        verdadero(respuesta.getMovimientos().isEmpty(), "la lista está vacía");
    }
}
