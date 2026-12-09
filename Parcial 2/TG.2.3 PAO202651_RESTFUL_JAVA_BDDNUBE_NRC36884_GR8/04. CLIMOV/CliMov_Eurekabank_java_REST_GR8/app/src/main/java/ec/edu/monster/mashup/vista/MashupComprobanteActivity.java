package ec.edu.monster.mashup.vista;

import android.os.Bundle;
import android.view.View;

import ec.edu.monster.databinding.ActivityMashupComprobanteBinding;
import ec.edu.monster.mashup.controlador.ComprobanteMashupControlador;
import ec.edu.monster.mashup.modelo.PagoDetalle;

/** Comprobante de un pago con QR: institución, referencia, cliente, establecimiento, importe, cuenta, estado y fecha. */
public class MashupComprobanteActivity extends PantallaMashupActivity {

    public static final String EXTRA_REFERENCIA = "ec.edu.monster.mashup.REFERENCIA";

    private boolean mostrado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ComprobanteMashupControlador controlador = controlador(ComprobanteMashupControlador.class);
        if (sinSesion(controlador.haySesion())) {
            return;
        }
        ActivityMashupComprobanteBinding binding = ActivityMashupComprobanteBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        instalarBarra(binding.barra);

        binding.txtEncabezado.setText(TextosMashup.TITULO_COMPROBANTE);
        binding.txtNota.setText(TextosMashup.NOTA_COMPROBANTE);
        binding.btnHistorial.setText(TextosMashup.BOTON_HISTORIAL);
        binding.btnVolver.setText(TextosMashup.VOLVER);
        binding.btnHistorial.setOnClickListener(v -> NavegacionMashup.abrir(this, MashupHistorialPagosActivity.class));
        binding.btnVolver.setOnClickListener(v -> NavegacionMashup.irAlPanel(this));

        ZonaEstadoMashup zona = new ZonaEstadoMashup(binding.zonaEstado);
        controlador.getEstado().observe(this, estado -> {
            zona.mostrar(estado.ocupado, estado.mensaje, estado.error);
            if (estado.datos.sesionNoValida) {
                volverPorSesionNoValida(estado.mensaje);
                return;
            }
            PagoDetalle pago = estado.datos.valor;
            int visible = pago == null ? View.GONE : View.VISIBLE;
            binding.panelDatos.setVisibility(visible);
            binding.txtNota.setVisibility(visible);
            binding.btnHistorial.setVisibility(visible);
            if (pago != null && !mostrado) {
                binding.panelDatos.removeAllViews();
                agregarDato(binding.panelDatos, TextosMashup.INSTITUCION, TextosMashup.NOMBRE_BANCO);
                agregarDato(binding.panelDatos, TextosMashup.REFERENCIA, pago.getReferencia());
                agregarDato(binding.panelDatos, TextosMashup.CLIENTE, pago.getCliente());
                agregarDato(binding.panelDatos, TextosMashup.ESTABLECIMIENTO, pago.getComercio());
                agregarDato(binding.panelDatos, TextosMashup.IMPORTE, pago.getImporteTexto());
                agregarDato(binding.panelDatos, TextosMashup.TIPO_OPERACION, TextosMashup.PAGO_QR);
                agregarDato(binding.panelDatos, TextosMashup.CUENTA_ORIGEN, pago.getCuentaOrigen());
                agregarDato(binding.panelDatos, TextosMashup.ESTADO, pago.getEstado());
                agregarDato(binding.panelDatos, TextosMashup.FECHA, pago.getFechaTexto());
                mostrado = true;
            }
        });
        controlador.cargar(getIntent().getStringExtra(EXTRA_REFERENCIA));
    }
}
