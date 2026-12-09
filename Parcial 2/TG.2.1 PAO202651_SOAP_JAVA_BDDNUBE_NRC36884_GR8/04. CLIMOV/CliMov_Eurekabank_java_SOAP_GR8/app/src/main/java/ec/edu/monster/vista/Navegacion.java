package ec.edu.monster.vista;

import android.app.Activity;
import android.content.Intent;

/**
 * Navegación común entre pantallas: la vista decide a dónde ir según lo que el controlador avisa.
 *
 * @author: Frederick Tipán
 */
final class Navegacion {

    private Navegacion() {
    }

    /**
     * Vuelve al login descartando todas las pantallas abiertas; el aviso es opcional (p. ej. sesión cerrada o no
     * válida) y {@code esError} indica cómo se muestra.
     */
    static void irALogin(Activity origen, String aviso, boolean esError) {
        Intent intent = new Intent(origen, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        if (aviso != null) {
            intent.putExtra(LoginActivity.EXTRA_AVISO, aviso);
            intent.putExtra(LoginActivity.EXTRA_AVISO_ES_ERROR, esError);
        }
        origen.startActivity(intent);
        origen.finish();
    }

    /** Pasa al menú principal tras un login correcto; el login no queda en la pila. */
    static void irAMenu(Activity origen) {
        origen.startActivity(new Intent(origen, MenuActivity.class));
        origen.finish();
    }

    /** Abre una pantalla de operación encima del menú; se vuelve con {@code Cancelar} o atrás. */
    static void abrir(Activity origen, Class<? extends Activity> destino) {
        origen.startActivity(new Intent(origen, destino));
    }
}
