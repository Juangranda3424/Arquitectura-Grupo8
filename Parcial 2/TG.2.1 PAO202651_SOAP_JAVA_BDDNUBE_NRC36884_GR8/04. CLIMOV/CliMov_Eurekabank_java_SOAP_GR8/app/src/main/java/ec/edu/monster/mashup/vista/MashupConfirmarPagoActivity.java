package ec.edu.monster.mashup.vista;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import ec.edu.monster.databinding.ActivityMashupConfirmarPagoBinding;
import ec.edu.monster.mashup.controlador.ConfirmarPagoMashupControlador;
import ec.edu.monster.mashup.controlador.DatosConfirmacionPago;
import ec.edu.monster.mashup.modelo.CuentaResumen;

import java.util.ArrayList;
import java.util.List;

/**
 * Confirmar pago: muestra el comercio identificado, la cuenta de origen y el importe. Nada se cobra hasta «Confirmar
 * pago», que envía la clave de idempotencia de esta solicitud. Si el servidor rechaza el código al abrir, devuelve el
 * motivo a la pantalla de lectura; tras un pago correcto pasa al comprobante.
 */
public class MashupConfirmarPagoActivity extends PantallaMashupActivity {

    /** Token del código leído (ya normalizado). */
    public static final String EXTRA_TOKEN = "ec.edu.monster.mashup.TOKEN";
    /** Resultado con el que se vuelve a la lectura cuando el servidor rechaza el código. */
    public static final int RESULT_RECHAZADO = RESULT_FIRST_USER;
    public static final String EXTRA_MOTIVO = "ec.edu.monster.mashup.MOTIVO";

    private ActivityMashupConfirmarPagoBinding binding;
    private ConfirmarPagoMashupControlador controlador;
    private List<CuentaResumen> cuentasMostradas;
    private boolean comercioMostrado;
    private boolean estabaOcupado;
    private boolean saliendo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        controlador = controlador(ConfirmarPagoMashupControlador.class);
        String token = getIntent().getStringExtra(EXTRA_TOKEN);
        if (sinSesion(controlador.haySesion())) {
            return;
        }
        binding = ActivityMashupConfirmarPagoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        instalarBarra(binding.barra);

        binding.txtEncabezado.setText(TextosMashup.TITULO_CONFIRMAR);
        binding.tituloPago.setText(TextosMashup.DATOS_PAGO);
        binding.lblCuenta.setText(TextosMashup.CUENTA_ORIGEN);
        binding.lblImporte.setText(TextosMashup.IMPORTE_PAGAR);
        binding.txtRevise.setText(TextosMashup.REVISE);
        binding.txtSinCuentas.setText(TextosMashup.SIN_CUENTAS_ACTIVAS);
        binding.btnConfirmar.setText(TextosMashup.CONFIRMAR_PAGO);
        binding.btnCancelar.setText(TextosMashup.CANCELAR);

        binding.btnConfirmar.setOnClickListener(v -> confirmar());
        binding.btnCancelar.setOnClickListener(v -> finish());
        binding.txtImporte.setOnEditorActionListener((v, accion, evento) -> {
            if (accion == EditorInfo.IME_ACTION_DONE) {
                confirmar();
                return true;
            }
            return false;
        });

        ZonaEstadoMashup zona = new ZonaEstadoMashup(binding.zonaEstado);
        controlador.getEstado().observe(this, estado -> {
            if (saliendo) {
                return;
            }
            zona.mostrar(estado.ocupado, estado.mensaje, estado.error);
            habilitar(!estado.ocupado, binding.spCuenta, binding.txtImporte, binding.btnConfirmar, binding.btnCancelar);
            if (estado.datos.sesionNoValida) {
                saliendo = true;
                volverPorSesionNoValida(estado.mensaje);
                return;
            }
            DatosConfirmacionPago datos = estado.datos.valor;
            if (!datos.cargado) {
                // El servidor rechazó el código: se vuelve a la lectura con el motivo
                if (!estado.ocupado && estado.error) {
                    saliendo = true;
                    setResult(RESULT_RECHAZADO, new Intent().putExtra(EXTRA_MOTIVO, estado.mensaje));
                    finish();
                }
                return;
            }
            if (datos.referencia != null) {
                saliendo = true;
                irAlComprobante(datos.referencia);
                return;
            }
            mostrar(datos);
            // Al terminar una llamada se vuelve arriba, donde está el error
            if (estabaOcupado && !estado.ocupado) {
                binding.scroll.post(() -> binding.scroll.fullScroll(View.FOCUS_UP));
            }
            estabaOcupado = estado.ocupado;
        });
        controlador.abrir(token);
    }

    private void confirmar() {
        int posicion = binding.spCuenta.getSelectedItemPosition();
        if (cuentasMostradas == null || posicion < 0 || posicion >= cuentasMostradas.size()) {
            return;
        }
        ocultarTeclado();
        controlador.pagar(String.valueOf(cuentasMostradas.get(posicion).getId()),
                binding.txtImporte.getText().toString());
    }

    private void mostrar(DatosConfirmacionPago datos) {
        if (!comercioMostrado) {
            binding.panelComercio.removeAllViews();
            agregarDato(binding.panelComercio, TextosMashup.ESTABLECIMIENTO, datos.comercio.getNombre());
            agregarDato(binding.panelComercio, TextosMashup.RUC, datos.comercio.getRuc());
            agregarDato(binding.panelComercio, TextosMashup.DIRECCION, datos.comercio.getDireccion());
            comercioMostrado = true;
        }
        binding.panelComercio.setVisibility(View.VISIBLE);

        boolean hayCuentas = !datos.cuentas.isEmpty();
        binding.txtSinCuentas.setVisibility(hayCuentas ? View.GONE : View.VISIBLE);
        binding.seccionPago.setVisibility(hayCuentas ? View.VISIBLE : View.GONE);
        if (hayCuentas && datos.cuentas != cuentasMostradas) {
            List<String> textos = new ArrayList<>();
            for (CuentaResumen c : datos.cuentas) {
                textos.add(TextosMashup.cuentaConSaldo(c.getNumero(), c.getMoneda(), c.getSaldoTexto()));
            }
            llenarSelector(binding.spCuenta, textos, 0);
            cuentasMostradas = datos.cuentas;
        }
    }

    /** Pasa al comprobante; esta pantalla no queda en la pila (no se puede volver a confirmar el mismo pago). */
    private void irAlComprobante(String referencia) {
        startActivity(new Intent(this, MashupComprobanteActivity.class)
                .putExtra(MashupComprobanteActivity.EXTRA_REFERENCIA, referencia));
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
