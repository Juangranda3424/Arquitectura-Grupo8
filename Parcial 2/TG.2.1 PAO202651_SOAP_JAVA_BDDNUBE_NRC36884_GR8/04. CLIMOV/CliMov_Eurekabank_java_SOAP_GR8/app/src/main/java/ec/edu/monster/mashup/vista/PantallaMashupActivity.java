package ec.edu.monster.mashup.vista;

import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import ec.edu.monster.AplicacionCliente;
import ec.edu.monster.R;
import ec.edu.monster.databinding.ItemMashupDatoBinding;
import ec.edu.monster.databinding.MashupBarraBinding;
import ec.edu.monster.mashup.controlador.DashboardMashupControlador;
import ec.edu.monster.vista.MarcaEureka;
import ec.edu.monster.vista.Textos;

import java.util.List;

/**
 * Base de las pantallas internas del Mashup: obtiene los controladores de la fábrica del Mashup, instala la barra superior
 * (marca que lleva al panel y «Cerrar sesión»), y ofrece lo común: volver por sesión no válida, ocultar el teclado y los
 * selectores. Solo dibuja; las reglas son de los controladores.
 */
abstract class PantallaMashupActivity extends AppCompatActivity {

    private DashboardMashupControlador sesion;

    /** Controlador de esta pantalla, creado por la fábrica del Mashup y conservado al rotar. */
    protected <C extends ViewModel> C controlador(Class<C> clase) {
        AplicacionCliente app = (AplicacionCliente) getApplication();
        return new ViewModelProvider(this, app.getFabricaMashup()).get(clase);
    }

    /**
     * Si no hay sesión del Mashup (p. ej. el sistema cerró el proceso) vuelve al acceso y devuelve {@code true}: la pantalla no
     * debe seguir armándose.
     */
    protected boolean sinSesion(boolean haySesion) {
        if (haySesion) {
            return false;
        }
        NavegacionMashup.irALogin(this, null, false);
        return true;
    }

    /** Barra superior: la marca lleva al panel, el interruptor cambia el tema y «Cerrar sesión» cierra la sesión. */
    protected void instalarBarra(MashupBarraBinding barra) {
        sesion = controlador(DashboardMashupControlador.class);
        barra.txtMarca.setText(TextosMashup.NOMBRE_APLICACION);
        barra.txtSubtitulo.setText(Textos.SUBTITULO_GRUPO);
        MarcaEureka.tema(barra.btnTema);
        barra.btnCerrarSesion.setText(TextosMashup.CERRAR_SESION);
        barra.txtMarca.setOnClickListener(v -> NavegacionMashup.irAlPanel(this));
        barra.btnCerrarSesion.setOnClickListener(v -> {
            sesion.cerrarSesion();
            NavegacionMashup.irALogin(this, TextosMashup.SESION_CERRADA, false);
        });
    }

    /** La sesión dejó de ser válida: se vuelve al acceso con el aviso. */
    protected void volverPorSesionNoValida(String mensaje) {
        NavegacionMashup.irALogin(this, mensaje, true);
    }

    /** Oculta el teclado para que la zona de estado quede a la vista. */
    protected void ocultarTeclado() {
        View enfocada = getCurrentFocus();
        InputMethodManager manager = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (enfocada != null && manager != null) {
            manager.hideSoftInputFromWindow(enfocada.getWindowToken(), 0);
        }
    }

    /** Llena un selector con los textos dados, con el estilo del Mashup, y deja marcada la posición indicada. */
    protected void llenarSelector(Spinner selector, List<String> textos, int seleccion) {
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this, R.layout.item_mashup_spinner, textos);
        adaptador.setDropDownViewResource(R.layout.item_mashup_spinner);
        selector.setAdapter(adaptador);
        if (seleccion >= 0 && seleccion < textos.size()) {
            selector.setSelection(seleccion);
        }
    }

    /** Agrega a un panel un dato con su etiqueta en negrita y su valor debajo (dt y dd del web). */
    protected void agregarDato(LinearLayout panel, String etiqueta, String valor) {
        ItemMashupDatoBinding dato = ItemMashupDatoBinding.inflate(getLayoutInflater(), panel, false);
        dato.txtEtiqueta.setText(etiqueta);
        dato.txtValor.setText(valor);
        panel.addView(dato.getRoot());
    }

    /** Habilita o deshabilita los controles mientras hay una llamada en curso. */
    protected static void habilitar(boolean habilitado, View... controles) {
        for (View control : controles) {
            control.setEnabled(habilitado);
        }
    }
}
