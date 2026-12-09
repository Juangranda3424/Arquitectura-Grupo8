package ec.edu.monster.vista;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;

import androidx.core.content.ContextCompat;

import ec.edu.monster.R;
import ec.edu.monster.databinding.ItemMovimientoBinding;

import java.util.List;

/**
 * Dibuja la lista de movimientos (docs/PANTALLAS.md §5.5) como una tarjeta compacta por movimiento, en el orden recibido
 * (el del servidor): {@code N.º} e importe, acción (verde si es ingreso, roja si es salida) y tipo, fecha y empleado, y la
 * cuenta de referencia solo si existe. Aplica el formato de {@link Formato}. Una lista vacía deja el contenedor vacío.
 */
final class ListaMovimientos {

    private ListaMovimientos() {
    }

    static void mostrar(LinearLayout contenedor, List<FilaMovimiento> filas) {
        contenedor.removeAllViews();
        LayoutInflater inflador = LayoutInflater.from(contenedor.getContext());
        int separacion = Math.round(12 * contenedor.getResources().getDisplayMetrics().density);
        for (FilaMovimiento f : filas) {
            ItemMovimientoBinding b = ItemMovimientoBinding.inflate(inflador, contenedor, false);
            b.txtNumero.setText(Textos.numeroMovimientoItem(f.numero));
            b.txtImporte.setText(Formato.moneda(f.importe));
            boolean ingreso = "INGRESO".equalsIgnoreCase(f.accion);
            b.txtAccion.setText(Formato.accion(f.accion));
            // Acción como píldora: verde si es ingreso, roja si es salida (S8).
            b.txtAccion.setBackgroundResource(ingreso ? R.drawable.pildora_exito : R.drawable.pildora_error);
            b.txtAccion.setTextColor(ContextCompat.getColor(contenedor.getContext(),
                    ingreso ? R.color.exito_claro : R.color.error_claro));
            b.txtTipo.setText(f.tipo);
            b.txtFechaEmpleado.setText(Textos.fechaEmpleado(Formato.fecha(f.fecha), f.empleado));
            boolean hayReferencia = f.cuentaReferencia != null && !f.cuentaReferencia.isEmpty();
            b.txtReferencia.setVisibility(hayReferencia ? View.VISIBLE : View.GONE);
            if (hayReferencia) {
                b.txtReferencia.setText(Textos.cuentaReferenciaItem(f.cuentaReferencia));
            }
            LinearLayout.LayoutParams parametros = (LinearLayout.LayoutParams) b.getRoot().getLayoutParams();
            parametros.topMargin = separacion;
            contenedor.addView(b.getRoot(), parametros);
        }
    }
}
