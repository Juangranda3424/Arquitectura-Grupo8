package ec.edu.monster.mashup.vista;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;

import ec.edu.monster.databinding.ActivityMashupCuentasBinding;
import ec.edu.monster.databinding.ItemMashupCuentaBinding;
import ec.edu.monster.mashup.controlador.CuentasMashupControlador;
import ec.edu.monster.mashup.modelo.CuentaResumen;

import java.util.List;

/** Mis cuentas: una tarjeta por cuenta (número, saldo, tipo, estado) con acceso a sus movimientos. */
public class MashupCuentasActivity extends PantallaMashupActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        CuentasMashupControlador controlador = controlador(CuentasMashupControlador.class);
        if (sinSesion(controlador.haySesion())) {
            return;
        }

        ActivityMashupCuentasBinding binding = ActivityMashupCuentasBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        instalarBarra(binding.barra);

        binding.txtEncabezado.setText(TextosMashup.TITULO_CUENTAS);
        binding.txtSinCuentas.setText(TextosMashup.SIN_CUENTAS);
        binding.btnVolver.setText(TextosMashup.VOLVER);
        binding.btnVolver.setOnClickListener(v -> finish());

        ZonaEstadoMashup zona = new ZonaEstadoMashup(binding.zonaEstado);
        controlador.getEstado().observe(this, estado -> {
            zona.mostrar(estado.ocupado, estado.mensaje, estado.error);
            if (estado.datos.sesionNoValida) {
                volverPorSesionNoValida(estado.mensaje);
                return;
            }
            List<CuentaResumen> cuentas = estado.datos.valor;
            binding.txtSinCuentas.setVisibility(cuentas != null && cuentas.isEmpty() ? View.VISIBLE : View.GONE);
            mostrar(binding.contenedorCuentas, cuentas);
        });
        controlador.cargar();
    }

    private void mostrar(LinearLayout contenedor, List<CuentaResumen> cuentas) {
        contenedor.removeAllViews();
        if (cuentas == null) {
            return;
        }
        LayoutInflater inflador = LayoutInflater.from(this);
        int separacion = Math.round(12 * getResources().getDisplayMetrics().density);
        for (CuentaResumen cuenta : cuentas) {
            ItemMashupCuentaBinding item = ItemMashupCuentaBinding.inflate(inflador, contenedor, false);
            item.txtNumero.setText(cuenta.getNumero());
            item.txtSaldo.setText(TextosMashup.monedaYMonto(cuenta.getMoneda(), cuenta.getSaldoTexto()));
            item.txtDetalle.setText(TextosMashup.detalleCuenta(cuenta.getTipo(), cuenta.getEstado()));
            item.btnMovimientos.setText(TextosMashup.VER_MOVIMIENTOS);
            item.btnMovimientos.setOnClickListener(v -> {
                Intent intent = new Intent(this, MashupMovimientosActivity.class);
                intent.putExtra(MashupMovimientosActivity.EXTRA_CUENTA, String.valueOf(cuenta.getId()));
                startActivity(intent);
            });
            LinearLayout.LayoutParams parametros = (LinearLayout.LayoutParams) item.getRoot().getLayoutParams();
            parametros.topMargin = separacion;
            contenedor.addView(item.getRoot(), parametros);
        }
    }
}
