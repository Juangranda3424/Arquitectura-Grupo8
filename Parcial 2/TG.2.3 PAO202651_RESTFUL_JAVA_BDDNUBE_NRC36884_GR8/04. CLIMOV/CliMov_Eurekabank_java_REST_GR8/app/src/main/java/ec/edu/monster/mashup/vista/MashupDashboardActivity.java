package ec.edu.monster.mashup.vista;

import android.app.Activity;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.text.style.TypefaceSpan;
import android.view.LayoutInflater;
import android.widget.GridLayout;

import androidx.core.content.ContextCompat;

import ec.edu.monster.R;
import ec.edu.monster.databinding.ActivityMashupDashboardBinding;
import ec.edu.monster.databinding.ItemMashupOpcionBinding;
import ec.edu.monster.mashup.controlador.DashboardMashupControlador;
import ec.edu.monster.mashup.controlador.OpcionMashup;

import java.util.HashMap;
import java.util.Map;

/**
 * Panel principal del Mashup: barra superior, bienvenida y los módulos del rol (cuadrícula de botones con ícono). Solo se
 * muestran los módulos que ya tienen pantalla ({@link #DESTINOS}). Sin sesión (p. ej. el sistema cerró el proceso)
 * vuelve al acceso del Mashup.
 */
public class MashupDashboardActivity extends PantallaMashupActivity {

    /** A qué pantalla lleva cada módulo; los módulos sin pantalla todavía no aparecen. */
    private static final Map<String, Class<? extends Activity>> DESTINOS = new HashMap<>();

    static {
        DESTINOS.put(OpcionMashup.CUENTAS, MashupCuentasActivity.class);
        DESTINOS.put(OpcionMashup.MOVIMIENTOS, MashupMovimientosActivity.class);
        DESTINOS.put(OpcionMashup.CONVERSION, MashupConversionActivity.class);
        DESTINOS.put(OpcionMashup.PAGO_QR, MashupPagoQrActivity.class);
        DESTINOS.put(OpcionMashup.HISTORIAL_PAGOS, MashupHistorialPagosActivity.class);
        DESTINOS.put(OpcionMashup.COMERCIOS, MashupComerciosActivity.class);
        DESTINOS.put(OpcionMashup.AGENCIAS, MashupAgenciasActivity.class);
        DESTINOS.put(OpcionMashup.PERFIL, MashupPerfilActivity.class);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DashboardMashupControlador controlador = controlador(DashboardMashupControlador.class);
        if (sinSesion(controlador.haySesion())) {
            return;
        }

        ActivityMashupDashboardBinding binding = ActivityMashupDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        instalarBarra(binding.barra);

        binding.txtEncabezado.setText(TextosMashup.TITULO_PANEL);
        binding.txtBienvenida.setText(controlador.saludo());
        mostrarOpciones(binding.gridOpciones, controlador);
    }

    private void mostrarOpciones(GridLayout grilla, DashboardMashupControlador controlador) {
        // Una columna en teléfono y dos en pantallas anchas, como el web
        grilla.setColumnCount(getResources().getConfiguration().screenWidthDp >= 600 ? 2 : 1);
        LayoutInflater inflador = LayoutInflater.from(this);
        int margen = Math.round(8 * getResources().getDisplayMetrics().density);
        for (OpcionMashup opcion : controlador.opciones()) {
            Class<? extends Activity> destino = DESTINOS.get(opcion.clave);
            if (destino == null) {
                continue;
            }
            ItemMashupOpcionBinding boton = ItemMashupOpcionBinding.inflate(inflador, grilla, false);
            boton.getRoot().setText(textoOpcion(opcion));
            boton.getRoot().setIcon(ContextCompat.getDrawable(this, icono(opcion.icono)));
            boton.getRoot().setOnClickListener(v -> NavegacionMashup.abrir(this, destino));

            GridLayout.LayoutParams parametros = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED), GridLayout.spec(GridLayout.UNDEFINED, 1f));
            parametros.width = 0;
            parametros.setMargins(margen, margen, margen, margen);
            grilla.addView(boton.getRoot(), parametros);
        }
    }

    /** Título en negrita y, debajo, la descripción más pequeña y normal (como {@code .opcion small}). */
    private static CharSequence textoOpcion(OpcionMashup opcion) {
        SpannableStringBuilder texto = new SpannableStringBuilder(opcion.titulo);
        texto.append('\n');
        int inicio = texto.length();
        texto.append(opcion.descripcion);
        texto.setSpan(new RelativeSizeSpan(0.85f), inicio, texto.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        texto.setSpan(new TypefaceSpan("sans-serif"), inicio, texto.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return texto;
    }

    /** Ícono de un módulo por su nombre (Lucide). */
    private static int icono(String nombre) {
        switch (nombre) {
            case "wallet":
                return R.drawable.ic_m_wallet;
            case "arrow_left_right":
                return R.drawable.ic_m_arrow_left_right;
            case "coins":
                return R.drawable.ic_m_coins;
            case "qr_code":
                return R.drawable.ic_m_qr_code;
            case "history":
                return R.drawable.ic_m_history;
            case "store":
                return R.drawable.ic_m_store;
            case "map_pin":
                return R.drawable.ic_m_map_pin;
            case "user":
                return R.drawable.ic_m_user;
            default:
                throw new IllegalArgumentException("Ícono desconocido: " + nombre);
        }
    }
}
