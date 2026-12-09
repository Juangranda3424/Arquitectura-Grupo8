package ec.edu.monster.mashup.vista;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import ec.edu.monster.AplicacionCliente;
import ec.edu.monster.databinding.ActivityMashupLoginBinding;
import ec.edu.monster.mashup.controlador.LoginMashupControlador;
import ec.edu.monster.vista.TemaApp;
import ec.edu.monster.vista.Textos;

/**
 * Acceso del Mashup. Solo dibuja el estado del controlador y reenvía los eventos; no conoce {@code api}. Si ya hay una
 * sesión del Mashup activa pasa directo al panel. Tras un error conserva el usuario y limpia la contraseña. «SOA»
 * regresa al acceso del SOA.
 */
public class MashupLoginActivity extends AppCompatActivity {

    /** Aviso opcional al abrir (p. ej. «Sesión cerrada correctamente») y si se muestra como error. */
    public static final String EXTRA_AVISO = "ec.edu.monster.mashup.AVISO";
    public static final String EXTRA_AVISO_ES_ERROR = "ec.edu.monster.mashup.AVISO_ES_ERROR";

    private ActivityMashupLoginBinding binding;
    private LoginMashupControlador controlador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMashupLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.txtTitulo.setText(TextosMashup.TITULO_LOGIN);
        binding.txtSubtitulo.setText(Textos.SUBTITULO_GRUPO);
        binding.txtIntegrantes.setText(Textos.INTEGRANTES);
        TemaApp.instalar(binding.btnTema);
        binding.lblUsuario.setText(TextosMashup.USUARIO);
        binding.lblClave.setText(TextosMashup.CLAVE);
        binding.btnIniciarSesion.setText(TextosMashup.INICIAR_SESION);
        binding.btnSoa.setText(TextosMashup.BOTON_SOA);

        AplicacionCliente app = (AplicacionCliente) getApplication();
        controlador = new ViewModelProvider(this, app.getFabricaMashup()).get(LoginMashupControlador.class);

        binding.btnIniciarSesion.setOnClickListener(v -> enviar());
        binding.btnSoa.setOnClickListener(v -> NavegacionMashup.irASoa(this));
        binding.txtClave.setOnEditorActionListener((v, accion, evento) -> {
            if (accion == EditorInfo.IME_ACTION_DONE) {
                enviar();
                return true;
            }
            return false;
        });

        ZonaEstadoMashup zona = new ZonaEstadoMashup(binding.zonaEstado);
        controlador.getEstado().observe(this, estado -> {
            zona.mostrar(estado.ocupado, estado.mensaje, estado.error);
            View[] controles = {binding.txtUsuario, binding.txtClave, binding.btnIniciarSesion, binding.btnSoa};
            for (View control : controles) {
                control.setEnabled(!estado.ocupado);
            }
            if (!estado.ocupado && estado.error) {
                binding.txtClave.setText("");
            }
            if (estado.datos) {
                NavegacionMashup.irAPanel(this);
            }
        });

        String aviso = getIntent().getStringExtra(EXTRA_AVISO);
        if (savedInstanceState == null && aviso != null) {
            controlador.avisar(aviso, getIntent().getBooleanExtra(EXTRA_AVISO_ES_ERROR, false));
        }
    }

    private void enviar() {
        ocultarTeclado();
        controlador.iniciarSesion(binding.txtUsuario.getText().toString(), binding.txtClave.getText().toString());
    }

    /** Oculta el teclado para que la zona de estado, bajo los botones, quede a la vista. */
    private void ocultarTeclado() {
        View enfocada = getCurrentFocus();
        InputMethodManager manager = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (enfocada != null && manager != null) {
            manager.hideSoftInputFromWindow(enfocada.getWindowToken(), 0);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
