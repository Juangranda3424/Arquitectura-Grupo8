package ec.edu.monster.controlador;

import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.vista.VistaBase;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Molde de los controladores de pantalla (ARQUITECTURA_CLIENTE.md §4.6, familia con estado): la llamada al servicio se
 * hace en segundo plano, la pantalla queda «ocupada» mientras tanto, una segunda acción se ignora y los errores se
 * muestran como mensaje (nunca el código). No conoce la pantalla siguiente: la navegación llega como callbacks.
 */
abstract class ControladorBase {

    /** Código del servidor para credenciales inválidas; durante una operación significa sesión no válida. */
    static final String AUTH_001 = "AUTH-001";

    private final VistaBase vista;
    private final Runnable alSesionNoValida;
    private boolean ocupado;

    /** @param alSesionNoValida qué hacer si el servidor responde {@code AUTH-001} durante una operación */
    ControladorBase(VistaBase vista, Runnable alSesionNoValida) {
        this.vista = vista;
        this.alSesionNoValida = alSesionNoValida;
    }

    static boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }

    boolean estaOcupado() {
        return ocupado;
    }

    /** Ejecuta {@code tarea} fuera del hilo de eventos; {@code alExito} y los errores vuelven en él. */
    <T> void ejecutar(String textoOcupado, Supplier<T> tarea, Consumer<T> alExito) {
        if (ocupado) {
            return;
        }
        ocupado = true;
        vista.setOcupado(true, textoOcupado);
        EjecutorAsincrono.ejecutar(tarea,
                resultado -> {
                    liberar();
                    alExito.accept(resultado);
                },
                error -> {
                    liberar();
                    manejar(error);
                });
    }

    /** Sesión no válida → aviso y vuelta al login; cualquier otro error → su mensaje, sin código. */
    void manejar(ExcepcionServicio e) {
        if (AUTH_001.equals(e.getCodigo()) && alSesionNoValida != null) {
            alSesionNoValida.run();
        } else {
            vista.mostrarError(e.getMessage());
        }
    }

    private void liberar() {
        ocupado = false;
        vista.setOcupado(false, null);
    }
}
