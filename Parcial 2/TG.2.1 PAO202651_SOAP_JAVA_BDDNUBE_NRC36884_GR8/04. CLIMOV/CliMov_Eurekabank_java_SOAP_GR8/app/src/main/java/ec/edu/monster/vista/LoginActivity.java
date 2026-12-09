package ec.edu.monster.vista;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import ec.edu.monster.AplicacionCliente;
import ec.edu.monster.controlador.LoginControlador;
import ec.edu.monster.databinding.ActivityLoginBinding;
import ec.edu.monster.mashup.vista.NavegacionMashup;
import ec.edu.monster.mashup.vista.TextosMashup;

/**
 * Pantalla de acceso (docs/PANTALLAS.md §5.1): imagen · título · usuario · clave · iniciar sesión · zona de estado.
 * Solo dibuja el estado del controlador y reenvía los eventos; no conoce {@code ws} ni {@code dto}. Es la entrada de la
 * aplicación: si ya hay una sesión activa pasa directo al menú. Tras un error conserva el usuario y limpia la clave.
 */
public class LoginActivity extends AppCompatActivity {

    /** Aviso opcional al abrir (p. ej. «Sesión cerrada») y si se muestra como error. */
    public static final String EXTRA_AVISO = "ec.edu.monster.AVISO";
    public static final String EXTRA_AVISO_ES_ERROR = "ec.edu.monster.AVISO_ES_ERROR";

    private ActivityLoginBinding binding;
    private LoginControlador controlador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.txtTitulo.setText(Textos.TITULO_LOGIN);
        binding.txtSubtitulo.setText(Textos.SUBTITULO_GRUPO);
        binding.txtIntegrantes.setText(Textos.INTEGRANTES);
        TemaApp.instalar(binding.btnTema);
        binding.lblUsuario.setText(Textos.USUARIO);
        binding.lblClave.setText(Textos.CLAVE);
        binding.btnIniciarSesion.setText(Textos.INICIAR_SESION);
        binding.btnMashup.setText(TextosMashup.BOTON_MASHUP);

        AplicacionCliente app = (AplicacionCliente) getApplication();
        controlador = new ViewModelProvider(this, app.getFabrica()).get(LoginControlador.class);

        binding.btnIniciarSesion.setOnClickListener(v -> enviar());
        // El Mashup tiene su propio acceso y sus propias credenciales
        binding.btnMashup.setOnClickListener(v -> NavegacionMashup.abrirLogin(this));
        binding.txtClave.setOnEditorActionListener((v, accion, evento) -> {
            if (accion == EditorInfo.IME_ACTION_DONE) {
                enviar();
                return true;
            }
            return false;
        });

        ZonaEstado zona = new ZonaEstado(binding.zonaEstado);
        controlador.getEstado().observe(this, estado -> {
            zona.mostrar(estado.ocupado, estado.mensaje, estado.error);
            View[] controles = {binding.txtUsuario, binding.txtClave, binding.btnIniciarSesion, binding.btnMashup};
            for (View control : controles) {
                control.setEnabled(!estado.ocupado);
            }
            if (!estado.ocupado && estado.error) {
                binding.txtClave.setText("");
            }
            if (estado.datos) {
                Navegacion.irAMenu(this);
            }
        });

        String aviso = getIntent().getStringExtra(EXTRA_AVISO);
        if (savedInstanceState == null && aviso != null) {
            controlador.avisar(aviso, getIntent().getBooleanExtra(EXTRA_AVISO_ES_ERROR, false));
        }
    }

    private void enviar() {
        Teclado.ocultar(this);
        controlador.iniciarSesion(binding.txtUsuario.getText().toString(), binding.txtClave.getText().toString());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
