package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.Verificador.igual;
import static ec.edu.monster.pruebas.Verificador.lanza;
import static ec.edu.monster.pruebas.Verificador.verdadero;

import ec.edu.monster.api.ClientePerezoso;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Pruebas manuales del cliente perezoso que comparte la aplicación web (ejecutar con <i>Run File</i>). Cada una replica un
 * método JUnit del mismo nombre de {@code ClientePerezosoTest}; el Javadoc indica de cuál.
 */
public class PruebasClientePerezoso {

    /** Cliente de ejemplo con una sola operación (el equivalente de la interfaz de la prueba JUnit). Pública, como las reales. */
    public interface Eco {
        String repetir(String texto);
    }

    public static void main(String[] args) {
        System.exit(ejecutar(1).resumen());
    }

    public static Verificador ejecutar(int primera) {
        Verificador v = new Verificador("Pruebas del cliente perezoso", primera);
        PruebasClientePerezoso p = new PruebasClientePerezoso();

        v.ejecutar("creaElClienteUnaSolaVezYLoReutiliza", p::creaElClienteUnaSolaVezYLoReutiliza);
        v.ejecutar("siLaCreacionFallaReintentaEnLaSiguienteLlamada", p::siLaCreacionFallaReintentaEnLaSiguienteLlamada);
        v.ejecutar("laExcepcionDelClienteLlegaSinEnvolver", p::laExcepcionDelClienteLlegaSinEnvolver);
        return v;
    }

    /** Réplica de ClientePerezosoTest.creaElClienteUnaSolaVezYLoReutiliza */
    private void creaElClienteUnaSolaVezYLoReutiliza() {
        AtomicInteger creaciones = new AtomicInteger();
        Eco cliente = ClientePerezoso.de(Eco.class, () -> {
            creaciones.incrementAndGet();
            return texto -> texto;
        });

        igual(0, creaciones.get());   // no se crea hasta la primera llamada
        cliente.repetir("a");
        cliente.repetir("b");

        igual(1, creaciones.get());
    }

    /** Réplica de ClientePerezosoTest.siLaCreacionFallaReintentaEnLaSiguienteLlamada */
    private void siLaCreacionFallaReintentaEnLaSiguienteLlamada() {
        AtomicInteger intentos = new AtomicInteger();
        Eco cliente = ClientePerezoso.de(Eco.class, () -> {
            if (intentos.incrementAndGet() == 1) {
                throw new IllegalStateException("servidor apagado");
            }
            return texto -> "ok " + texto;
        });

        lanza(IllegalStateException.class, () -> cliente.repetir("a"));
        igual("ok a", cliente.repetir("a"));
        igual(2, intentos.get());
    }

    /** Réplica de ClientePerezosoTest.laExcepcionDelClienteLlegaSinEnvolver */
    private void laExcepcionDelClienteLlegaSinEnvolver() {
        IllegalArgumentException esperada = new IllegalArgumentException("fallo del cliente");
        Eco cliente = ClientePerezoso.de(Eco.class, () -> texto -> {
            throw esperada;
        });

        IllegalArgumentException recibida = lanza(IllegalArgumentException.class, () -> cliente.repetir("a"));

        verdadero(recibida == esperada, "llega la misma excepción, sin envolver");
    }
}
