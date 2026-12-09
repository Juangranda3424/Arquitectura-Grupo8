package ec.edu.monster.mashup.controlador;

import ec.edu.monster.controlador.ControladorBase;
import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.mashup.api.CodigosMashup;
import ec.edu.monster.mashup.modelo.SesionMashup;

import java.util.concurrent.Executor;

/**
 * Base de los controladores de las pantallas del Mashup con sesión: además del molde ({@link ControladorBase}) conoce la
 * regla común. Si el servidor responde {@code AUTH-001} durante una operación (credenciales que ya no valen) se borra la
 * sesión y se publica «sesión no válida» con su mensaje, para que la actividad vuelva al acceso. Los demás errores se
 * muestran con el mensaje del servidor y se conservan los datos (salvo lo que {@link #alFallar} descarte).
 *
 * @param <T> el valor propio de la pantalla
 */
public abstract class ControladorMashup<T> extends ControladorBase<DatosMashup<T>> {

    private final SesionMashup sesion;

    protected ControladorMashup(Executor ejecutor, SesionMashup sesion, T valorInicial) {
        super(ejecutor, DatosMashup.de(valorInicial));
        this.sesion = sesion;
    }

    /** Sin sesión (p. ej. el sistema cerró el proceso) la pantalla no tiene sentido: la actividad vuelve al acceso. */
    public boolean haySesion() {
        return sesion.estaActiva();
    }

    /** Estado sin mensaje con ese valor. */
    protected final Estado<DatosMashup<T>> libreCon(T valor) {
        return libre(DatosMashup.de(valor));
    }

    /** Estado de éxito con ese mensaje y ese valor. */
    protected final Estado<DatosMashup<T>> exitoCon(T valor, String mensaje) {
        return exito(DatosMashup.de(valor), mensaje);
    }

    /** Estado de error con ese mensaje y ese valor. */
    protected final Estado<DatosMashup<T>> falloCon(T valor, String mensaje) {
        return fallo(DatosMashup.de(valor), mensaje);
    }

    /** El valor actual de la pantalla. */
    protected final T actual() {
        return getEstado().getValue().datos.valor;
    }

    /** Qué datos se conservan tras un error de la operación; por defecto, todos. Se puede descartar un resultado viejo. */
    protected T alFallar(T valor) {
        return valor;
    }

    @Override
    protected Estado<DatosMashup<T>> manejar(ExcepcionServicio e, DatosMashup<T> datos) {
        if (CodigosMashup.esSesionNoValida(e)) {
            sesion.limpiar();
            return fallo(DatosMashup.conSesionNoValida(datos.valor), CodigosMashup.MENSAJE_SESION_NO_VALIDA);
        }
        return fallo(DatosMashup.de(alFallar(datos.valor)), e.getMessage());
    }
}
