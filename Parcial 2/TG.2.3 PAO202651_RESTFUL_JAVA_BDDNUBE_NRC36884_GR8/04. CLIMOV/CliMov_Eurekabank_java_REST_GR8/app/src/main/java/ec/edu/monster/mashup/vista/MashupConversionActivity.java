package ec.edu.monster.mashup.vista;

import android.os.Bundle;
import android.view.View;

import ec.edu.monster.databinding.ActivityMashupConversionBinding;
import ec.edu.monster.mashup.controlador.ConversionMashupControlador;
import ec.edu.monster.mashup.controlador.DatosConversionMashup;
import ec.edu.monster.mashup.modelo.Conversion;
import ec.edu.monster.mashup.modelo.CuentaResumen;

import java.util.ArrayList;
import java.util.List;

/**
 * Conversión monetaria: convierte el saldo de una cuenta o un importe entre dos monedas, con la tasa de un servicio
 * externo que consulta el servidor. Solo dibuja el estado del controlador y reenvía los eventos; es una consulta, nunca
 * cambia saldos.
 */
public class MashupConversionActivity extends PantallaMashupActivity {

    private ActivityMashupConversionBinding binding;
    private ConversionMashupControlador controlador;
    private List<CuentaResumen> cuentasMostradas;
    private boolean estabaOcupado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        controlador = controlador(ConversionMashupControlador.class);
        if (sinSesion(controlador.haySesion())) {
            return;
        }
        binding = ActivityMashupConversionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        instalarBarra(binding.barra);

        List<String> monedas = ConversionMashupControlador.MONEDAS;
        binding.txtEncabezado.setText(TextosMashup.TITULO_CONVERSION);
        binding.tituloCuenta.setText(TextosMashup.CONVERTIR_SALDO_TITULO);
        binding.lblCuenta.setText(TextosMashup.CUENTA);
        binding.lblDestinoCuenta.setText(TextosMashup.MONEDA_DESTINO);
        binding.btnConvertirSaldo.setText(TextosMashup.CONVERTIR_SALDO);
        binding.tituloImporte.setText(TextosMashup.CONVERTIR_IMPORTE_TITULO);
        binding.lblImporte.setText(TextosMashup.IMPORTE);
        binding.lblOrigen.setText(TextosMashup.MONEDA_ORIGEN);
        binding.lblDestino.setText(TextosMashup.MONEDA_DESTINO);
        binding.btnConvertirImporte.setText(TextosMashup.CONVERTIR_IMPORTE);
        binding.btnVolver.setText(TextosMashup.VOLVER);
        // Como el web: de USD a EUR por defecto
        llenarSelector(binding.spDestinoCuenta, monedas, monedas.indexOf("EUR"));
        llenarSelector(binding.spOrigen, monedas, monedas.indexOf("USD"));
        llenarSelector(binding.spDestino, monedas, monedas.indexOf("EUR"));

        binding.btnConvertirSaldo.setOnClickListener(v -> convertirSaldo());
        binding.btnConvertirImporte.setOnClickListener(v -> convertirImporte());
        binding.btnVolver.setOnClickListener(v -> finish());

        ZonaEstadoMashup zona = new ZonaEstadoMashup(binding.zonaEstado);
        controlador.getEstado().observe(this, estado -> {
            zona.mostrar(estado.ocupado, estado.mensaje, estado.error);
            habilitar(!estado.ocupado, binding.spCuenta, binding.spDestinoCuenta, binding.btnConvertirSaldo,
                    binding.txtImporte, binding.spOrigen, binding.spDestino, binding.btnConvertirImporte);
            if (estado.datos.sesionNoValida) {
                volverPorSesionNoValida(estado.mensaje);
                return;
            }
            mostrar(estado.datos.valor);
            // Al terminar una consulta se vuelve arriba, donde están el saldo, el resultado y el error
            if (estabaOcupado && !estado.ocupado) {
                binding.scroll.post(() -> binding.scroll.fullScroll(View.FOCUS_UP));
            }
            estabaOcupado = estado.ocupado;
        });
        controlador.abrir();
    }

    private void convertirSaldo() {
        int posicion = binding.spCuenta.getSelectedItemPosition();
        if (cuentasMostradas == null || posicion < 0 || posicion >= cuentasMostradas.size()) {
            return;
        }
        ocultarTeclado();
        controlador.convertirCuenta(String.valueOf(cuentasMostradas.get(posicion).getId()),
                (String) binding.spDestinoCuenta.getSelectedItem());
    }

    private void convertirImporte() {
        ocultarTeclado();
        controlador.convertirImporte(binding.txtImporte.getText().toString(),
                (String) binding.spOrigen.getSelectedItem(), (String) binding.spDestino.getSelectedItem());
    }

    private void mostrar(DatosConversionMashup datos) {
        boolean hayCuentas = !datos.cuentas.isEmpty();
        binding.seccionCuenta.setVisibility(hayCuentas ? View.VISIBLE : View.GONE);
        if (hayCuentas && datos.cuentas != cuentasMostradas) {
            List<String> textos = new ArrayList<>();
            for (CuentaResumen c : datos.cuentas) {
                textos.add(TextosMashup.cuentaConSaldo(c.getNumero(), c.getMoneda(), c.getSaldoTexto()));
            }
            llenarSelector(binding.spCuenta, textos, Math.max(0, datos.cuentas.indexOf(datos.seleccionada)));
            cuentasMostradas = datos.cuentas;
        }

        CuentaResumen cuenta = datos.seleccionada;
        binding.panelSaldo.setVisibility(cuenta == null ? View.GONE : View.VISIBLE);
        if (cuenta != null) {
            binding.lblSaldoCuenta.setText(TextosMashup.saldoDeCuenta(cuenta.getNumero()));
            binding.txtSaldoCuenta.setText(TextosMashup.monedaYMonto(cuenta.getMoneda(), cuenta.getSaldoTexto()));
        }

        Conversion conversion = datos.conversion;
        binding.panelResultado.setVisibility(conversion == null ? View.GONE : View.VISIBLE);
        if (conversion != null) {
            binding.txtEquivale.setText(TextosMashup.equivale(conversion.getImporteTexto()));
            binding.txtResultado.setText(conversion.getResultadoTexto());
            binding.txtTasa.setText(conversion.getTasaTexto());
            String fecha = conversion.getFechaTexto();
            binding.txtFechaTasa.setText(fecha == null ? TextosMashup.MISMA_MONEDA : TextosMashup.tasaDel(fecha));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
