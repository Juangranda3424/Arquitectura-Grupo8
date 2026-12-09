package ec.edu.monster.mashup.vista;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.LinearLayout;

import ec.edu.monster.databinding.ActivityMashupComerciosBinding;
import ec.edu.monster.databinding.ItemMashupComercioBinding;
import ec.edu.monster.mashup.controlador.ComerciosMashupControlador;
import ec.edu.monster.mashup.controlador.DatosComerciosMashup;
import ec.edu.monster.mashup.modelo.ComercioResumen;
import ec.edu.monster.mashup.modelo.SolicitudComercio;

import java.util.List;

/**
 * Comercios (solo el administrador): lista con el acceso a su código QR y formulario de alta. Solo dibuja el estado del
 * controlador y reenvía los eventos. Tras un alta correcta se limpia el formulario; si falla se conserva lo escrito.
 * Al generar un QR se abre su pantalla.
 */
public class MashupComerciosActivity extends PantallaMashupActivity {

    private static final String ESTADO_QR_ABIERTO = "qrAbierto";

    private ActivityMashupComerciosBinding binding;
    private ComerciosMashupControlador controlador;
    private boolean estabaOcupado;
    private Integer registrosVistos;
    /** Último QR generado que ya se abrió: evita abrirlo otra vez al rotar la pantalla. */
    private Long qrAbierto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        controlador = controlador(ComerciosMashupControlador.class);
        if (sinSesion(controlador.haySesion())) {
            return;
        }
        if (savedInstanceState != null && savedInstanceState.containsKey(ESTADO_QR_ABIERTO)) {
            qrAbierto = savedInstanceState.getLong(ESTADO_QR_ABIERTO);
        }
        binding = ActivityMashupComerciosBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        instalarBarra(binding.barra);

        binding.txtEncabezado.setText(TextosMashup.TITULO_COMERCIOS);
        binding.txtSinComercios.setText(TextosMashup.SIN_COMERCIOS);
        binding.tituloRegistro.setText(TextosMashup.REGISTRAR_COMERCIO);
        binding.lblNombre.setText(TextosMashup.NOMBRE_COMERCIO);
        binding.lblRuc.setText(TextosMashup.RUC_13);
        binding.lblDireccion.setText(TextosMashup.DIRECCION);
        binding.lblTelefono.setText(TextosMashup.TELEFONO_OPCIONAL);
        binding.lblCorreo.setText(TextosMashup.CORREO);
        binding.btnRegistrar.setText(TextosMashup.REGISTRAR_COMERCIO);
        binding.btnVolver.setText(TextosMashup.VOLVER);

        binding.btnRegistrar.setOnClickListener(v -> registrar());
        binding.btnVolver.setOnClickListener(v -> finish());
        binding.txtCorreo.setOnEditorActionListener((v, accion, evento) -> {
            if (accion == EditorInfo.IME_ACTION_DONE) {
                registrar();
                return true;
            }
            return false;
        });

        ZonaEstadoMashup zona = new ZonaEstadoMashup(binding.zonaEstado);
        controlador.getEstado().observe(this, estado -> {
            zona.mostrar(estado.ocupado, estado.mensaje, estado.error);
            habilitar(!estado.ocupado, binding.txtNombre, binding.txtRuc, binding.txtDireccion, binding.txtTelefono,
                    binding.txtCorreo, binding.btnRegistrar);
            if (estado.datos.sesionNoValida) {
                volverPorSesionNoValida(estado.mensaje);
                return;
            }
            DatosComerciosMashup datos = estado.datos.valor;
            binding.txtSinComercios.setVisibility(datos.cargado && datos.comercios.isEmpty() ? View.VISIBLE : View.GONE);
            mostrarLista(datos.comercios, !estado.ocupado);
            limpiarFormularioSiHuboAlta(datos.registros);
            abrirQrGenerado(datos);
            // Al terminar una llamada se vuelve arriba, donde está el mensaje
            if (estabaOcupado && !estado.ocupado) {
                binding.scroll.post(() -> binding.scroll.fullScroll(View.FOCUS_UP));
            }
            estabaOcupado = estado.ocupado;
        });
        controlador.abrir();
    }

    @Override
    protected void onSaveInstanceState(Bundle salida) {
        super.onSaveInstanceState(salida);
        if (qrAbierto != null) {
            salida.putLong(ESTADO_QR_ABIERTO, qrAbierto);
        }
    }

    private void registrar() {
        ocultarTeclado();
        controlador.registrar(new SolicitudComercio(
                binding.txtNombre.getText().toString(), binding.txtRuc.getText().toString(),
                binding.txtDireccion.getText().toString(), binding.txtTelefono.getText().toString(),
                binding.txtCorreo.getText().toString()));
    }

    /** Tras un alta nueva se vacía el formulario; al reabrir la pantalla con altas anteriores no se toca. */
    private void limpiarFormularioSiHuboAlta(int registros) {
        if (registrosVistos != null && registros > registrosVistos) {
            binding.txtNombre.setText("");
            binding.txtRuc.setText("");
            binding.txtDireccion.setText("");
            binding.txtTelefono.setText("");
            binding.txtCorreo.setText("");
        }
        registrosVistos = registros;
    }

    /** Abre la pantalla del QR recién generado, una sola vez. */
    private void abrirQrGenerado(DatosComerciosMashup datos) {
        Long idQr = datos.qrParaAbrir;
        if (idQr == null || idQr.equals(qrAbierto)) {
            return;
        }
        qrAbierto = idQr;
        for (ComercioResumen c : datos.comercios) {
            if (idQr.equals(c.getIdQr())) {
                abrirQr(c);
                return;
            }
        }
    }

    private void abrirQr(ComercioResumen comercio) {
        startActivity(new Intent(this, MashupQrComercioActivity.class)
                .putExtra(MashupQrComercioActivity.EXTRA_ID_QR, String.valueOf(comercio.getIdQr()))
                .putExtra(MashupQrComercioActivity.EXTRA_COMERCIO, comercio.getNombre()));
    }

    private void mostrarLista(List<ComercioResumen> comercios, boolean habilitado) {
        LinearLayout contenedor = binding.contenedorComercios;
        contenedor.removeAllViews();
        LayoutInflater inflador = LayoutInflater.from(this);
        int separacion = Math.round(12 * getResources().getDisplayMetrics().density);
        for (ComercioResumen comercio : comercios) {
            ItemMashupComercioBinding item = ItemMashupComercioBinding.inflate(inflador, contenedor, false);
            item.txtNombre.setText(comercio.getNombre());
            item.txtEstado.setText(comercio.getEstado());
            item.txtRuc.setText(TextosMashup.etiquetaValor(TextosMashup.RUC, comercio.getRuc()));
            item.txtCuenta.setText(TextosMashup.etiquetaValor(TextosMashup.CUENTA_RECEPTORA, comercio.getNumeroCuenta()));
            if (comercio.getIdQr() != null) {
                item.btnQr.setText(TextosMashup.VER_QR);
                item.btnQr.setVisibility(View.VISIBLE);
                item.btnQr.setOnClickListener(v -> abrirQr(comercio));
            } else if (comercio.isActivo()) {
                item.btnQr.setText(TextosMashup.GENERAR_QR);
                item.btnQr.setVisibility(View.VISIBLE);
                item.btnQr.setOnClickListener(v -> controlador.generarQr(String.valueOf(comercio.getId())));
            } else {
                item.txtSinQr.setText(TextosMashup.QR_NO_DISPONIBLE);
                item.txtSinQr.setVisibility(View.VISIBLE);
            }
            item.btnQr.setEnabled(habilitado);
            LinearLayout.LayoutParams parametros = (LinearLayout.LayoutParams) item.getRoot().getLayoutParams();
            parametros.topMargin = separacion;
            contenedor.addView(item.getRoot(), parametros);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
