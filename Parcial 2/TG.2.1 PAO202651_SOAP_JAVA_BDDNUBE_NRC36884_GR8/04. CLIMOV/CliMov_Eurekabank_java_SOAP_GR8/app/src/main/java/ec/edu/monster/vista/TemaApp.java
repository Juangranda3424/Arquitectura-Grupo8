package ec.edu.monster.vista;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatDelegate;

import ec.edu.monster.R;

/**
 * Modo claro/oscuro del cliente (S8). El modo elegido con el interruptor de tema se guarda en {@link SharedPreferences}
 * y se aplica al arrancar; mientras el usuario no elija, el cliente sigue el ajuste del sistema (Material3 DayNight).
 * Es solo presentación: no toca sesión, servicios ni controladores.
 */
public final class TemaApp {

    private static final String PREFERENCIAS = "eurekabank_preferencias";
    private static final String CLAVE_MODO = "modo";
    private static final String MODO_CLARO = "claro";
    private static final String MODO_OSCURO = "oscuro";

    private TemaApp() {
    }

    /** Aplica el modo guardado (o el del sistema si el usuario todavía no eligió). Se llama al crear la aplicación. */
    public static void aplicar(Context contexto) {
        AppCompatDelegate.setDefaultNightMode(modoGuardado(contexto));
    }

    /** Si el cliente se está mostrando en modo oscuro ahora mismo. */
    public static boolean esOscuro(Context contexto) {
        int modo = contexto.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return modo == Configuration.UI_MODE_NIGHT_YES;
    }

    /** Cambia entre claro y oscuro y lo guarda; AppCompat vuelve a crear las pantallas con el otro tema. */
    public static void alternar(Context contexto) {
        boolean oscuro = esOscuro(contexto);
        guardar(contexto, oscuro ? MODO_CLARO : MODO_OSCURO);
        AppCompatDelegate.setDefaultNightMode(oscuro
                ? AppCompatDelegate.MODE_NIGHT_NO : AppCompatDelegate.MODE_NIGHT_YES);
    }

    /**
     * Deja el botón del interruptor listo: ícono del modo al que se pasaría (luna si está claro, sol si está oscuro),
     * descripción accesible y la acción de alternar.
     */
    public static void instalar(ImageButton boton) {
        if (boton == null) {
            return;
        }
        boolean oscuro = esOscuro(boton.getContext());
        boton.setImageResource(oscuro ? R.drawable.ic_tema_claro : R.drawable.ic_tema_oscuro);
        boton.setContentDescription(boton.getContext().getString(R.string.cambiar_tema));
        boton.setOnClickListener(v -> alternar(v.getContext()));
    }

    private static int modoGuardado(Context contexto) {
        String modo = preferencias(contexto).getString(CLAVE_MODO, null);
        if (MODO_OSCURO.equals(modo)) {
            return AppCompatDelegate.MODE_NIGHT_YES;
        }
        if (MODO_CLARO.equals(modo)) {
            return AppCompatDelegate.MODE_NIGHT_NO;
        }
        return AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
    }

    private static void guardar(Context contexto, String modo) {
        preferencias(contexto).edit().putString(CLAVE_MODO, modo).apply();
    }

    private static SharedPreferences preferencias(Context contexto) {
        return contexto.getApplicationContext().getSharedPreferences(PREFERENCIAS, Context.MODE_PRIVATE);
    }
}
