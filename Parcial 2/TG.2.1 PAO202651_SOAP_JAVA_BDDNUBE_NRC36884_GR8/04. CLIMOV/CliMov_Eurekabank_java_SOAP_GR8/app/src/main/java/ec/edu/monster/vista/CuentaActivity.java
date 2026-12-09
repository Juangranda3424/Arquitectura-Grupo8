package ec.edu.monster.vista;

import android.os.Bundle;
import android.view.inputmethod.EditorInfo;

import ec.edu.monster.controlador.DatosOperacion;
import ec.edu.monster.controlador.OperacionControlador;
import ec.edu.monster.databinding.ActivityCuentaBinding;

/**
 * Depósito y retiro (docs/PANTALLAS.md §5.3): la misma pantalla; cada subclase dice su título, su botón, su controlador
 * y qué llamar al aceptar. Orden: encabezado · código de cuenta · importe · botón principal · cancelar · zona de estado ·
 * tarjeta. Solo dibuja el estado del controlador y reenvía los eventos.
 */
abstract class CuentaActivity extends OperacionActivity {

    private ActivityCuentaBinding binding;

    protected abstract String titulo();

    protected abstract String textoBoton();

    protected abstract OperacionControlador<DatosOperacion> crearControlador();

    /** Reenvía lo escrito al controlador (que valida los vacíos y llama al servicio). */
    protected abstract void aceptar(String cuenta, String importe);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        OperacionControlador<DatosOperacion> controlador = crearControlador();
        if (sinSesion(controlador)) {
            return;
        }
        binding = ActivityCuentaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        instalarBarra(binding.barra);

        binding.txtTitulo.setText(titulo());
        binding.lblCuenta.setText(Textos.CODIGO_CUENTA);
        binding.lblImporte.setText(Textos.IMPORTE);
        binding.btnAceptar.setText(textoBoton());
        binding.btnCancelar.setText(Textos.CANCELAR);

        binding.btnAceptar.setOnClickListener(v -> enviar());
        binding.btnCancelar.setOnClickListener(v -> cancelar());
        binding.txtImporte.setOnEditorActionListener((v, accion, evento) -> {
            if (accion == EditorInfo.IME_ACTION_DONE) {
                enviar();
                return true;
            }
            return false;
        });

        enlazar(controlador, binding.zonaEstado, binding.contenedorTarjetas, () -> {
            binding.txtCuenta.setText("");
            binding.txtImporte.setText("");
        }, binding.txtCuenta, binding.txtImporte, binding.btnAceptar, binding.btnCancelar);
    }

    private void enviar() {
        Teclado.ocultar(this);
        aceptar(binding.txtCuenta.getText().toString(), binding.txtImporte.getText().toString());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
