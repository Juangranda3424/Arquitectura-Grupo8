package ec.edu.monster.vista;

import android.view.LayoutInflater;
import android.widget.LinearLayout;

import androidx.core.content.ContextCompat;

import ec.edu.monster.R;
import ec.edu.monster.databinding.ItemTarjetaResultadoBinding;

import java.util.List;

/**
 * Dibuja las tarjetas de resultado (docs/PANTALLAS.md §2.1) dentro de un contenedor vertical: título centrado, monto con
 * signo (verde si suma, rojo si resta), variación {@code antes → después}, divisor y pie. Aplica el formato de {@link Formato}
 * a los textos que entrega el servidor. Una lista vacía deja el contenedor vacío.
 */
final class TarjetasResultado {

    private TarjetasResultado() {
    }

    static void mostrar(LinearLayout contenedor, List<DatosMovimiento> tarjetas) {
        contenedor.removeAllViews();
        LayoutInflater inflador = LayoutInflater.from(contenedor.getContext());
        int separacion = Math.round(16 * contenedor.getResources().getDisplayMetrics().density);
        for (DatosMovimiento t : tarjetas) {
            ItemTarjetaResultadoBinding b = ItemTarjetaResultadoBinding.inflate(inflador, contenedor, false);
            b.txtTitulo.setText(t.titulo);
            b.txtMonto.setText(Formato.monedaConSigno(t.importe, t.suma));
            b.txtMonto.setTextColor(ContextCompat.getColor(contenedor.getContext(),
                    t.suma ? R.color.exito_claro : R.color.error_claro));
            b.txtVariacion.setText(Textos.variacion(Formato.moneda(t.saldoAnterior), Formato.moneda(t.saldoNuevo)));
            b.txtPie.setText(Textos.pieMovimiento(t.cuenta, t.numeroMovimiento));
            LinearLayout.LayoutParams parametros = (LinearLayout.LayoutParams) b.getRoot().getLayoutParams();
            parametros.topMargin = separacion;
            contenedor.addView(b.getRoot(), parametros);
        }
    }
}
