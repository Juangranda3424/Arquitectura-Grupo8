package ec.edu.monster.vista;

import android.os.Bundle;
import android.view.inputmethod.EditorInfo;

import ec.edu.monster.controlador.TransferenciaControlador;
import ec.edu.monster.databinding.ActivityTransferenciaBinding;

/**
 * Transferencia (docs/PANTALLAS.md §5.4): campos apilados (origen, flecha hacia abajo, destino, importe) · botón
 * principal · cancelar · zona de estado · las dos tarjetas apiladas. Solo dibuja el estado del controlador y reenvía los eventos.
 */
public class TransferenciaActivity extends OperacionActivity {

    private ActivityTransferenciaBinding binding;
    private TransferenciaControlador controlador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        controlador = controlador(TransferenciaControlador.class);
        if (sinSesion(controlador)) {
            return;
        }
        binding = ActivityTransferenciaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        instalarBarra(binding.barra);

        binding.txtTitulo.setText(Textos.TITULO_TRANSFERENCIA);
        binding.lblOrigen.setText(Textos.CUENTA_ORIGEN);
        binding.lblDestino.setText(Textos.CUENTA_DESTINO);
        binding.lblImporte.setText(Textos.IMPORTE);
        binding.btnAceptar.setText(Textos.TRANSFERIR);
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
            binding.txtOrigen.setText("");
            binding.txtDestino.setText("");
            binding.txtImporte.setText("");
        }, binding.txtOrigen, binding.txtDestino, binding.txtImporte, binding.btnAceptar, binding.btnCancelar);
    }

    private void enviar() {
        Teclado.ocultar(this);
        controlador.transferir(binding.txtOrigen.getText().toString(), binding.txtDestino.getText().toString(),
                binding.txtImporte.getText().toString());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
