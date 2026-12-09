package ec.edu.monster.mashup.vista;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.core.content.ContextCompat;

import ec.edu.monster.R;
import ec.edu.monster.databinding.ActivityMashupMovimientosBinding;
import ec.edu.monster.databinding.ItemMashupMovimientoBinding;
import ec.edu.monster.databinding.ItemMashupTarjetaBinding;
import ec.edu.monster.mashup.controlador.DatosMovimientosMashup;
import ec.edu.monster.mashup.controlador.MovimientosMashupControlador;
import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.MovimientoDetalle;
import ec.edu.monster.mashup.modelo.ResultadoOperacion;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Movimientos: saldo de la cuenta, selector de cuenta, tarjeta de resultado, registro de depósitos y retiros e historial.
 * Solo dibuja el estado del controlador y reenvía los eventos; no conoce {@code api}. Las secciones aparecen al cargar las
 * cuentas; mientras hay una llamada en curso los controles quedan deshabilitados.
 */
public class MashupMovimientosActivity extends PantallaMashupActivity {

    /** Cuenta que se abre al entrar (identificador); sin ella, la primera del cliente. */
    public static final String EXTRA_CUENTA = "ec.edu.monster.mashup.CUENTA";

    private ActivityMashupMovimientosBinding binding;
    private MovimientosMashupControlador controlador;

    // Lo último que se dibujó, para no volver a armar listas y tarjetas que no cambiaron
    private List<CuentaResumen> cuentasMostradas;
    private List<MovimientoDetalle> movimientosMostrados;
    private ResultadoOperacion resultadoMostrado;
    private boolean primeraVez = true;
    private boolean estabaOcupado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        controlador = controlador(MovimientosMashupControlador.class);
        if (sinSesion(controlador.haySesion())) {
            return;
        }
        binding = ActivityMashupMovimientosBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        instalarBarra(binding.barra);

        binding.txtEncabezado.setText(TextosMashup.TITULO_MOVIMIENTOS);
        binding.lblSaldo.setText(TextosMashup.SALDO_DISPONIBLE);
        binding.txtSinCuentas.setText(TextosMashup.SIN_CUENTAS);
        binding.lblCuenta.setText(TextosMashup.CUENTA);
        binding.btnConsultar.setText(TextosMashup.CONSULTAR);
        binding.tituloOperacion.setText(TextosMashup.REGISTRAR_OPERACION);
        binding.txtCuentaInactiva.setText(TextosMashup.CUENTA_INACTIVA);
        binding.lblTipo.setText(TextosMashup.OPERACION);
        binding.lblValor.setText(TextosMashup.VALOR);
        binding.btnRegistrar.setText(TextosMashup.REGISTRAR);
        binding.tituloHistorial.setText(TextosMashup.HISTORIAL);
        binding.txtSinMovimientos.setText(TextosMashup.SIN_MOVIMIENTOS);
        binding.btnVolver.setText(TextosMashup.VOLVER);
        llenarSelector(binding.spTipo, Arrays.asList(TextosMashup.DEPOSITO, TextosMashup.RETIRO), 0);

        binding.btnConsultar.setOnClickListener(v -> consultar());
        binding.btnRegistrar.setOnClickListener(v -> registrar());
        binding.btnVolver.setOnClickListener(v -> finish());
        binding.txtValor.setOnEditorActionListener((v, accion, evento) -> {
            if (accion == EditorInfo.IME_ACTION_DONE) {
                registrar();
                return true;
            }
            return false;
        });

        ZonaEstadoMashup zona = new ZonaEstadoMashup(binding.zonaEstado);
        controlador.getEstado().observe(this, estado -> {
            zona.mostrar(estado.ocupado, estado.mensaje, estado.error);
            habilitar(!estado.ocupado, binding.spCuenta, binding.btnConsultar, binding.spTipo, binding.txtValor,
                    binding.btnRegistrar);
            if (estado.datos.sesionNoValida) {
                volverPorSesionNoValida(estado.mensaje);
                return;
            }
            DatosMovimientosMashup datos = estado.datos.valor;
            binding.seccionDatos.setVisibility(datos.cargado ? View.VISIBLE : View.GONE);
            if (datos.cargado) {
                mostrar(datos);
            }
            // Al terminar una llamada se vuelve arriba, donde están el error, el saldo y la tarjeta de resultado
            if (estabaOcupado && !estado.ocupado) {
                binding.scroll.post(() -> binding.scroll.fullScroll(View.FOCUS_UP));
            }
            estabaOcupado = estado.ocupado;
        });
        controlador.abrir(getIntent().getStringExtra(EXTRA_CUENTA));
    }

    private void consultar() {
        int posicion = binding.spCuenta.getSelectedItemPosition();
        if (cuentasMostradas == null || posicion < 0 || posicion >= cuentasMostradas.size()) {
            return;
        }
        ocultarTeclado();
        controlador.consultar(String.valueOf(cuentasMostradas.get(posicion).getId()));
    }

    private void registrar() {
        ocultarTeclado();
        boolean deposito = binding.spTipo.getSelectedItemPosition() == 0;
        controlador.registrar(deposito, binding.txtValor.getText().toString());
    }

    private void mostrar(DatosMovimientosMashup datos) {
        CuentaResumen cuenta = datos.seleccionada;
        boolean hayCuentas = !datos.cuentas.isEmpty();
        binding.txtSinCuentas.setVisibility(hayCuentas ? View.GONE : View.VISIBLE);
        binding.seccionConsulta.setVisibility(hayCuentas ? View.VISIBLE : View.GONE);

        if (hayCuentas && datos.cuentas != cuentasMostradas) {
            List<String> textos = new ArrayList<>();
            for (CuentaResumen c : datos.cuentas) {
                textos.add(TextosMashup.cuentaItem(c.getNumero(), c.getTipo(), c.getMoneda()));
            }
            llenarSelector(binding.spCuenta, textos, Math.max(0, datos.cuentas.indexOf(cuenta)));
            cuentasMostradas = datos.cuentas;
        }

        binding.panelSaldo.setVisibility(cuenta == null ? View.GONE : View.VISIBLE);
        binding.seccionOperacion.setVisibility(cuenta == null ? View.GONE : View.VISIBLE);
        binding.seccionHistorial.setVisibility(cuenta == null ? View.GONE : View.VISIBLE);
        if (cuenta != null) {
            binding.txtSaldo.setText(TextosMashup.monedaYMonto(cuenta.getMoneda(), cuenta.getSaldoTexto()));
            binding.txtCuentaInactiva.setVisibility(cuenta.isActiva() ? View.GONE : View.VISIBLE);
        }

        mostrarResultado(datos.resultado);
        mostrarHistorial(datos.movimientos);
        primeraVez = false;
    }

    /** Tarjeta del último depósito o retiro; tras uno nuevo se limpia el valor escrito. */
    private void mostrarResultado(ResultadoOperacion resultado) {
        if (resultado == resultadoMostrado) {
            return;
        }
        FrameLayout contenedor = binding.contenedorResultado;
        contenedor.removeAllViews();
        contenedor.setVisibility(resultado == null ? View.GONE : View.VISIBLE);
        if (resultado != null) {
            ItemMashupTarjetaBinding tarjeta = ItemMashupTarjetaBinding.inflate(getLayoutInflater(), contenedor, false);
            tarjeta.txtTitulo.setText(resultado.getTitulo());
            tarjeta.txtMonto.setText(resultado.getMontoTexto());
            tarjeta.txtMonto.setTextColor(ContextCompat.getColor(this,
                    resultado.isSalida() ? R.color.m_error : R.color.m_exito));
            tarjeta.txtVariacion.setText(resultado.getVariacionTexto());
            tarjeta.txtPie.setText(resultado.getPie());
            contenedor.addView(tarjeta.getRoot());
            // La operación se registró: se limpia el valor, salvo al reabrir la pantalla con la tarjeta ya mostrada
            if (!primeraVez) {
                binding.txtValor.setText("");
            }
        }
        resultadoMostrado = resultado;
    }

    private void mostrarHistorial(List<MovimientoDetalle> movimientos) {
        binding.txtSinMovimientos.setVisibility(movimientos.isEmpty() ? View.VISIBLE : View.GONE);
        if (movimientos == movimientosMostrados) {
            return;
        }
        LinearLayout contenedor = binding.contenedorMovimientos;
        contenedor.removeAllViews();
        LayoutInflater inflador = LayoutInflater.from(this);
        int separacion = Math.round(12 * getResources().getDisplayMetrics().density);
        for (MovimientoDetalle m : movimientos) {
            ItemMashupMovimientoBinding item = ItemMashupMovimientoBinding.inflate(inflador, contenedor, false);
            item.txtFecha.setText(m.getFechaTexto());
            item.txtValor.setText(m.getValorTexto());
            item.txtValor.setTextColor(ContextCompat.getColor(this, m.isSalida() ? R.color.m_error : R.color.m_exito));
            item.txtTipo.setText(m.getTipoTexto());
            item.txtDescripcion.setText(m.getDescripcion());
            item.txtSaldo.setText(TextosMashup.saldoTras(m.getSaldoTexto()));
            LinearLayout.LayoutParams parametros = (LinearLayout.LayoutParams) item.getRoot().getLayoutParams();
            parametros.topMargin = separacion;
            contenedor.addView(item.getRoot(), parametros);
        }
        movimientosMostrados = movimientos;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
