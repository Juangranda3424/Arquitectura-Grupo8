package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.Verificador.falso;
import static ec.edu.monster.pruebas.Verificador.igual;
import static ec.edu.monster.pruebas.Verificador.verdadero;

import ec.edu.monster.controlador.EjecutorAsincrono;
import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.vista.Textos;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;

/**
 * Pruebas manuales de la capa de controladores (ejecutar con <i>Run File</i>): la ejecución asíncrona que usan todos
 * los controladores del cliente de escritorio. Usa el hilo de eventos de Swing (no abre ventanas ni usa teclado, pantalla
 * ni red) y espera el resultado un máximo de 5 s. Como Swing deja hilos vivos, el {@code main} termina con
 * {@code System.exit}. Cada prueba replica un método JUnit del mismo nombre; el Javadoc indica de cuál.
 */
public class PruebasControlador {

    private static final long ESPERA_SEGUNDOS = 5;

    public static void main(String[] args) {
        System.exit(ejecutar(1).resumen());
    }

    public static Verificador ejecutar(int primera) {
        Verificador v = new Verificador("Pruebas de controlador", primera);
        PruebasControlador p = new PruebasControlador();

        v.ejecutar("entregaElResultadoEnElHiloDeEventos", p::entregaElResultadoEnElHiloDeEventos);
        v.ejecutar("entregaElErrorDeNegocioTalCual", p::entregaElErrorDeNegocioTalCual);
        v.ejecutar("conviertePanicosInesperadosEnErrorControlado", p::conviertePanicosInesperadosEnErrorControlado);
        return v;
    }

    /** Réplica de EjecutorAsincronoTest.entregaElResultadoEnElHiloDeEventos */
    private void entregaElResultadoEnElHiloDeEventos() throws Exception {
        CountDownLatch listo = new CountDownLatch(1);
        AtomicReference<String> recibido = new AtomicReference<>();
        AtomicBoolean enHiloDeEventos = new AtomicBoolean();
        AtomicBoolean tareaEnHiloDeEventos = new AtomicBoolean(true);

        EjecutorAsincrono.ejecutar(
                () -> {
                    tareaEnHiloDeEventos.set(SwingUtilities.isEventDispatchThread());
                    return "ok";
                },
                r -> {
                    recibido.set(r);
                    enHiloDeEventos.set(SwingUtilities.isEventDispatchThread());
                    listo.countDown();
                },
                e -> listo.countDown());

        verdadero(listo.await(ESPERA_SEGUNDOS, TimeUnit.SECONDS), "el resultado llega antes de 5 s");
        igual("ok", recibido.get());
        verdadero(enHiloDeEventos.get(), "el resultado debe llegar en el hilo de eventos");
        falso(tareaEnHiloDeEventos.get(), "la tarea no debe ejecutarse en el hilo de eventos");
    }

    /** Réplica de EjecutorAsincronoTest.entregaElErrorDeNegocioTalCual */
    private void entregaElErrorDeNegocioTalCual() throws Exception {
        CountDownLatch listo = new CountDownLatch(1);
        AtomicReference<ExcepcionServicio> error = new AtomicReference<>();
        AtomicBoolean enHiloDeEventos = new AtomicBoolean();

        EjecutorAsincrono.ejecutar(
                () -> {
                    throw new ExcepcionServicio("DATA-001", "El valor debe ser numerico");
                },
                r -> listo.countDown(),
                e -> {
                    error.set(e);
                    enHiloDeEventos.set(SwingUtilities.isEventDispatchThread());
                    listo.countDown();
                });

        verdadero(listo.await(ESPERA_SEGUNDOS, TimeUnit.SECONDS), "el error llega antes de 5 s");
        igual("DATA-001", error.get().getCodigo());
        igual("El valor debe ser numerico", error.get().getMessage());
        verdadero(enHiloDeEventos.get(), "el error debe llegar en el hilo de eventos");
    }

    /** Réplica de EjecutorAsincronoTest.conviertePanicosInesperadosEnErrorControlado */
    private void conviertePanicosInesperadosEnErrorControlado() throws Exception {
        CountDownLatch listo = new CountDownLatch(1);
        AtomicReference<ExcepcionServicio> error = new AtomicReference<>();

        EjecutorAsincrono.ejecutar(
                () -> {
                    throw new IllegalStateException("fallo interno");
                },
                r -> listo.countDown(),
                e -> {
                    error.set(e);
                    listo.countDown();
                });

        verdadero(listo.await(ESPERA_SEGUNDOS, TimeUnit.SECONDS), "el error llega antes de 5 s");
        igual("ERROR", error.get().getCodigo());
        igual(Textos.ERROR_INESPERADO, error.get().getMessage());
        verdadero(error.get().getCause() instanceof IllegalStateException, "conserva la causa original");
    }
}
