package ec.edu.monster.controlador;

import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.vista.Textos;
import ec.edu.monster.vista.VistaBase;

/** Utilidades comunes de los controladores: validación de vacíos y traducción de fallos a mensajes. */
abstract class ControladorBase {

    /** Código del servidor para credenciales inválidas; durante una operación significa sesión no válida. */
    static final String AUTH_001 = "AUTH-001";

    private final VistaBase vista;

    ControladorBase(VistaBase vista) {
        this.vista = vista;
    }

    static boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }

    /** Muestra el error, espera Enter y da por terminada la operación. */
    Resultado terminarConError(String mensaje) {
        vista.mostrarError(mensaje);
        vista.pausar();
        return Resultado.OPERACION_TERMINADA;
    }

    /** Campo obligatorio vacío: cancela la operación con el mensaje de la especificación. */
    Resultado campoObligatorio(String etiqueta) {
        return terminarConError(Textos.campoObligatorio(etiqueta));
    }

    Resultado manejar(ExcepcionServicio e) {
        if (AUTH_001.equals(e.getCodigo())) {
            return Resultado.SESION_INVALIDA;
        }
        return terminarConError(e.getMessage());
    }

    Resultado inesperado() {
        return terminarConError(Textos.ERROR_INESPERADO);
    }
}
