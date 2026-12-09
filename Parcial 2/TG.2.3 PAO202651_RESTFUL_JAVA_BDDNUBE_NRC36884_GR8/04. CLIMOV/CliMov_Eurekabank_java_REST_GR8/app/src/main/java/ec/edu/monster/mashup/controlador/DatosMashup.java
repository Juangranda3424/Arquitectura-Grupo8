package ec.edu.monster.mashup.controlador;

/**
 * Datos de una pantalla del Mashup, inmutables: el valor propio de la pantalla (cuentas, movimientos, perfil...) y si la
 * sesión dejó de ser válida, para que la actividad vuelva al acceso del Mashup.
 *
 * @param <T> el valor propio de la pantalla; puede ser {@code null} mientras no se ha cargado
 */
public final class DatosMashup<T> {

    public final T valor;
    public final boolean sesionNoValida;

    private DatosMashup(T valor, boolean sesionNoValida) {
        this.valor = valor;
        this.sesionNoValida = sesionNoValida;
    }

    public static <T> DatosMashup<T> de(T valor) {
        return new DatosMashup<>(valor, false);
    }

    static <T> DatosMashup<T> conSesionNoValida(T valor) {
        return new DatosMashup<>(valor, true);
    }
}
