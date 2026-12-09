package ec.edu.monster.mashup.vista;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;

import ec.edu.monster.databinding.ActivityMashupHistorialPagosBinding;
import ec.edu.monster.databinding.ItemMashupPagoBinding;
import ec.edu.monster.mashup.controlador.HistorialPagosMashupControlador;
import ec.edu.monster.mashup.modelo.PagoDetalle;

import java.util.List;

/** Historial de pagos con QR: una tarjeta por pago, con acceso a su comprobante. */
public class MashupHistorialPagosActivity extends PantallaMashupActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        HistorialPagosMashupControlador controlador = controlador(HistorialPagosMashupControlador.class);
        if (sinSesion(controlador.haySesion())) {
            return;
        }
        ActivityMashupHistorialPagosBinding binding =
                ActivityMashupHistorialPagosBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        instalarBarra(binding.barra);

        binding.txtEncabezado.setText(TextosMashup.TITULO_HISTORIAL_PAGOS);
        binding.txtSinPagos.setText(TextosMashup.SIN_PAGOS);
        binding.btnVolver.setText(TextosMashup.VOLVER);
        binding.btnVolver.setOnClickListener(v -> finish());

        ZonaEstadoMashup zona = new ZonaEstadoMashup(binding.zonaEstado);
        controlador.getEstado().observe(this, estado -> {
            zona.mostrar(estado.ocupado, estado.mensaje, estado.error);
            if (estado.datos.sesionNoValida) {
                volverPorSesionNoValida(estado.mensaje);
                return;
            }
            List<PagoDetalle> pagos = estado.datos.valor;
            binding.txtSinPagos.setVisibility(pagos != null && pagos.isEmpty() ? View.VISIBLE : View.GONE);
            mostrar(binding.contenedorPagos, pagos);
        });
        controlador.cargar();
    }

    private void mostrar(LinearLayout contenedor, List<PagoDetalle> pagos) {
        contenedor.removeAllViews();
        if (pagos == null) {
            return;
        }
        LayoutInflater inflador = LayoutInflater.from(this);
        int separacion = Math.round(12 * getResources().getDisplayMetrics().density);
        for (PagoDetalle pago : pagos) {
            ItemMashupPagoBinding item = ItemMashupPagoBinding.inflate(inflador, contenedor, false);
            item.txtFecha.setText(pago.getFechaTexto());
            item.txtImporte.setText(pago.getImporteTexto());
            item.txtComercio.setText(pago.getComercio());
            item.txtEstado.setText(pago.getEstado());
            item.btnVer.setText(TextosMashup.VER_COMPROBANTE);
            item.btnVer.setOnClickListener(v -> startActivity(new Intent(this, MashupComprobanteActivity.class)
                    .putExtra(MashupComprobanteActivity.EXTRA_REFERENCIA, pago.getReferencia())));
            LinearLayout.LayoutParams parametros = (LinearLayout.LayoutParams) item.getRoot().getLayoutParams();
            parametros.topMargin = separacion;
            contenedor.addView(item.getRoot(), parametros);
        }
    }
}
