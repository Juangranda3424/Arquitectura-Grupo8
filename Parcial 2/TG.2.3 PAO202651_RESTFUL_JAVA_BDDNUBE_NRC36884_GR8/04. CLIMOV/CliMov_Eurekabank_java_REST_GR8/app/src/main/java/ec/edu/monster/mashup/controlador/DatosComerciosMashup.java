package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.modelo.ComercioResumen;

import java.util.Collections;
import java.util.List;

/**
 * Lo que muestra la pantalla de comercios, inmutable: la lista, cuántos comercios se han registrado desde esta pantalla (para
 * que la vista limpie el formulario solo tras un alta nueva) y el código QR recién generado que la vista debe mostrar.
 */
public final class DatosComerciosMashup {

    public final boolean cargado;
    public final List<ComercioResumen> comercios;
    /** Altas hechas en esta pantalla; sube en uno con cada registro correcto. */
    public final int registros;
    /** Identificador del QR que acaba de generarse y debe abrirse; {@code null} si no hay. */
    public final Long qrParaAbrir;

    DatosComerciosMashup(boolean cargado, List<ComercioResumen> comercios, int registros, Long qrParaAbrir) {
        this.cargado = cargado;
        this.comercios = Collections.unmodifiableList(comercios);
        this.registros = registros;
        this.qrParaAbrir = qrParaAbrir;
    }

    static DatosComerciosMashup vacio() {
        return new DatosComerciosMashup(false, Collections.<ComercioResumen>emptyList(), 0, null);
    }

    DatosComerciosMashup sinQrParaAbrir() {
        return new DatosComerciosMashup(cargado, comercios, registros, null);
    }
}
