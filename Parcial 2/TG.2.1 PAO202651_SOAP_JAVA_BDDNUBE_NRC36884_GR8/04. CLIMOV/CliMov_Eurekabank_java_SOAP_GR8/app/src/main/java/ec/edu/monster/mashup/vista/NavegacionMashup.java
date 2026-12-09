package ec.edu.monster.mashup.vista;

import android.app.Activity;
import android.content.Intent;

import ec.edu.monster.vista.LoginActivity;

/**
 * Navegación entre el SOA y el Mashup, y dentro del Mashup. Las dos partes comparten la pila de pantallas: el acceso
 * del SOA queda debajo del acceso del Mashup, de modo que «SOA» (o «atrás») regresa a él.
 */
public final class NavegacionMashup {

    private NavegacionMashup() {
    }

    /** Abre el acceso del Mashup encima del acceso del SOA (que se conserva debajo). */
    public static void abrirLogin(Activity origen) {
        origen.startActivity(new Intent(origen, MashupLoginActivity.class));
    }

    /** Vuelve al acceso del Mashup; el aviso es opcional (p. ej. sesión cerrada o no válida). */
    static void irALogin(Activity origen, String aviso, boolean esError) {
        Intent intent = new Intent(origen, MashupLoginActivity.class);
        if (aviso != null) {
            intent.putExtra(MashupLoginActivity.EXTRA_AVISO, aviso);
            intent.putExtra(MashupLoginActivity.EXTRA_AVISO_ES_ERROR, esError);
        }
        origen.startActivity(intent);
        origen.finish();
    }

    /** Vuelve al panel desde una pantalla interna: reutiliza el que está en la pila y cierra lo que haya encima. */
    static void irAlPanel(Activity origen) {
        Intent intent = new Intent(origen, MashupDashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        origen.startActivity(intent);
    }

    /** Abre una pantalla del Mashup encima de la actual; se vuelve con «Volver» o atrás. */
    static void abrir(Activity origen, Class<? extends Activity> destino) {
        origen.startActivity(new Intent(origen, destino));
    }

    /** Pasa al panel tras un acceso correcto; el acceso no queda en la pila. */
    static void irAPanel(Activity origen) {
        origen.startActivity(new Intent(origen, MashupDashboardActivity.class));
        origen.finish();
    }

    /** Regresa al acceso del SOA: reutiliza el que está en la pila o abre uno nuevo. */
    static void irASoa(Activity origen) {
        Intent intent = new Intent(origen, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        origen.startActivity(intent);
        origen.finish();
    }
}
