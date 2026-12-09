package ec.edu.monster.vista;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.button.MaterialButton;

import ec.edu.monster.R;

/**
 * Modo claro/oscuro de toda la aplicación (identidad del Grupo 8, S8).
 *
 * <p>El modo se guarda en {@code SharedPreferences} y se aplica con {@link AppCompatDelegate#setDefaultNightMode(int)},
 * así que vale para las pantallas del SOA y las del Mashup: AppCompat vuelve a crear las actividades abiertas y cada
 * recurso toma su variante de {@code values} o {@code values-night}. La primera vez sigue al sistema.</p>
 */
public final class Tema {

    private static final String PREFERENCIAS = "eureka_tema";
    private static final String CLAVE_MODO = "modo";

    private Tema() {
    }

    /** Aplica el modo guardado (o «seguir al sistema» si es la primera vez); se llama al arrancar la aplicación. */
    public static void aplicarGuardado(Context contexto) {
        AppCompatDelegate.setDefaultNightMode(leerModo(contexto));
    }

    /** Cambia entre claro y oscuro, guarda la elección y la aplica (AppCompat recrea la pantalla). */
    public static void alternar(Context contexto) {
        int modo = esOscuro(contexto) ? AppCompatDelegate.MODE_NIGHT_NO : AppCompatDelegate.MODE_NIGHT_YES;
        contexto.getApplicationContext()
                .getSharedPreferences(PREFERENCIAS, Context.MODE_PRIVATE)
                .edit()
                .putInt(CLAVE_MODO, modo)
                .apply();
        AppCompatDelegate.setDefaultNightMode(modo);
    }

    /** Si la pantalla se está dibujando con la paleta oscura. */
    public static boolean esOscuro(Context contexto) {
        int modo = contexto.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return modo == Configuration.UI_MODE_NIGHT_YES;
    }

    /** Deja un botón de la barra listo para cambiar de tema: solo el ícono, con su descripción de accesibilidad. */
    public static void configurarBoton(MaterialButton boton) {
        boton.setText(null);
        boton.setContentDescription(boton.getContext().getString(R.string.accion_tema));
        boton.setOnClickListener(v -> alternar(v.getContext()));
    }

    private static int leerModo(Context contexto) {
        SharedPreferences preferencias = contexto.getApplicationContext()
                .getSharedPreferences(PREFERENCIAS, Context.MODE_PRIVATE);
        return preferencias.getInt(CLAVE_MODO, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }
}
