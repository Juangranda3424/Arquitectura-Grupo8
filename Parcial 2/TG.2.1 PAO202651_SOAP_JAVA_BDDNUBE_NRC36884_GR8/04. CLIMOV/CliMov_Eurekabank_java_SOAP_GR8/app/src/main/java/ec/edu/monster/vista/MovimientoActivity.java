package ec.edu.monster.vista;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import ec.edu.monster.controlador.MovimientoControlador;
import ec.edu.monster.databinding.ActivityMovimientoBinding;

/**
 * Consultar movimientos (docs/PANTALLAS.md §5.5): código de cuenta · consultar · cancelar · zona de estado · encabezado del
 * resultado · cantidad · lista de movimientos (una tarjeta por movimiento, en el orden del servidor). Solo dibuja el estado del
 * controlador y reenvía los eventos; no conoce {@code ws} ni {@code dto}. El resultado solo se muestra tras una consulta
 * correcta con movimientos; mientras espera, tras un error o sin movimientos queda oculto.
 */
public class MovimientoActivity extends OperacionActivity {

    private ActivityMovimientoBinding binding;
    private MovimientoControlador controlador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        controlador = controlador(MovimientoControlador.class);
        if (sinSesion(controlador)) {
            return;
        }
        binding = ActivityMovimientoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        instalarBarra(binding.barra);

        binding.txtTitulo.setText(Textos.TITULO_MOVIMIENTOS);
        binding.lblCuenta.setText(Textos.CODIGO_CUENTA);
        binding.btnAceptar.setText(Textos.CONSULTAR);
        binding.btnCancelar.setText(Textos.CANCELAR);

        binding.btnAceptar.setOnClickListener(v -> consultar());
        binding.btnCancelar.setOnClickListener(v -> cancelar());
        binding.txtCuenta.setOnEditorActionListener((v, accion, evento) -> {
            if (accion == EditorInfo.IME_ACTION_DONE) {
                consultar();
                return true;
            }
            return false;
        });

        ZonaEstado zona = new ZonaEstado(binding.zonaEstado);
        controlador.getEstado().observe(this, estado -> {
            aplicarOcupado(estado.ocupado, binding.txtCuenta, binding.btnAceptar, binding.btnCancelar);
            zona.mostrar(estado.ocupado, estado.mensaje, estado.error);
            boolean hayResultado = !estado.ocupado && !estado.error && !estado.datos.filas.isEmpty();
            binding.seccionResultado.setVisibility(hayResultado ? View.VISIBLE : View.GONE);
            if (hayResultado) {
                binding.txtMovimientosDe.setText(Textos.movimientosDe(estado.datos.cuenta));
                binding.txtCantidad.setText(Textos.cantidadMovimientos(estado.datos.filas.size()));
                ListaMovimientos.mostrar(binding.contenedorMovimientos, estado.datos.filas);
            }
            if (estado.datos.sesionNoValida) {
                volverPorSesionNoValida(estado.mensaje);
            }
        });
        instalarAtras();
    }

    private void consultar() {
        Teclado.ocultar(this);
        controlador.consultar(binding.txtCuenta.getText().toString());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
