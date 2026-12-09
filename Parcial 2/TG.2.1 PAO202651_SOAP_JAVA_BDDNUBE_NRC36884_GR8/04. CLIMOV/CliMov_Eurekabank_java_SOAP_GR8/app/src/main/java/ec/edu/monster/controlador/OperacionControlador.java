package ec.edu.monster.controlador;

import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.vista.Textos;

import java.util.concurrent.Executor;

/**
 * Base de los controladores de operaciones con sesión (depósito, retiro, transferencia, movimientos): conoce la única
 * regla que comparten además del molde. Si el servidor responde {@code AUTH-001} durante una operación (credenciales que
 * ya no valen) se borra la sesión y se publica el estado «sesión no válida» con {@link Textos#SESION_NO_VALIDA}, para que la
 * actividad vuelva al login (ESPECIFICACION_CLIENTES.md §6). Los demás errores se muestran con su mensaje y se conservan
 * los datos.
 *
 * @param <D> datos de la pantalla; cada subclase da el valor inicial y el que indica «sesión no válida»
 */
public abstract class OperacionControlador<D> extends ControladorBase<D> {

    private static final String AUTH_SESION_NO_VALIDA = "AUTH-001";

    private final AutenticacionServicio autenticacion;
    private final Sesion sesion;
    private final D datosSesionNoValida;

    protected OperacionControlador(Executor ejecutor, AutenticacionServicio autenticacion, Sesion sesion,
            D datosIniciales, D datosSesionNoValida) {
        super(ejecutor, datosIniciales);
        this.autenticacion = autenticacion;
        this.sesion = sesion;
        this.datosSesionNoValida = datosSesionNoValida;
    }

    /** Sin sesión (p. ej. el sistema cerró el proceso) la pantalla no tiene sentido: la actividad vuelve al login. */
    public boolean haySesion() {
        return sesion.estaActiva();
    }

    @Override
    protected Estado<D> manejar(ExcepcionServicio e, D datos) {
        if (AUTH_SESION_NO_VALIDA.equals(e.getCodigo())) {
            autenticacion.cerrarSesion();
            return fallo(datosSesionNoValida, Textos.SESION_NO_VALIDA);
        }
        return super.manejar(e, datos);
    }
}
