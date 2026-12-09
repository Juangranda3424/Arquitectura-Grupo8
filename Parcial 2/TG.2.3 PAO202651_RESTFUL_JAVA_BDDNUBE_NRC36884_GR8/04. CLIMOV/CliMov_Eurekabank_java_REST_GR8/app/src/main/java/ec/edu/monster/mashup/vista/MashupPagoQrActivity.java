package ec.edu.monster.mashup.vista;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import ec.edu.monster.databinding.ActivityMashupPagoQrBinding;
import ec.edu.monster.mashup.controlador.PagoQrMashupControlador;
import ec.edu.monster.mashup.modelo.DecodificadorQr;

import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Pagar con QR: lectura del código con la cámara (ZXing), desde una imagen o escrito a mano. Leer un código nunca paga:
 * solo abre la confirmación, que identifica al comercio. Si la confirmación no puede identificarlo (código inactivo,
 * expirado, inexistente...) vuelve aquí con el motivo.
 */
public class MashupPagoQrActivity extends PantallaMashupActivity {

    /** Lado máximo, en píxeles, al que se reduce una imagen cargada antes de leerla. */
    private static final int LADO_MAXIMO = 1600;

    private ActivityMashupPagoQrBinding binding;
    private PagoQrMashupControlador controlador;
    private final ExecutorService lector = Executors.newSingleThreadExecutor();

    private final ActivityResultLauncher<ScanOptions> camara =
            registerForActivityResult(new ScanContract(), resultado -> {
                if (resultado.getContents() != null) {
                    abrirConfirmacion(resultado.getContents());
                }
            });

    private final ActivityResultLauncher<String> galeria =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    leerImagen(uri);
                }
            });

    private final ActivityResultLauncher<Intent> confirmacion =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), resultado -> {
                Intent datos = resultado.getData();
                if (resultado.getResultCode() == MashupConfirmarPagoActivity.RESULT_RECHAZADO && datos != null) {
                    controlador.rechazado(datos.getStringExtra(MashupConfirmarPagoActivity.EXTRA_MOTIVO));
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        controlador = controlador(PagoQrMashupControlador.class);
        if (sinSesion(controlador.haySesion())) {
            return;
        }
        binding = ActivityMashupPagoQrBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        instalarBarra(binding.barra);

        binding.txtEncabezado.setText(TextosMashup.TITULO_PAGO_QR);
        binding.txtInstruccion.setText(TextosMashup.INSTRUCCION_QR);
        binding.btnEscanear.setText(TextosMashup.ESCANEAR);
        binding.btnImagen.setText(TextosMashup.CARGAR_IMAGEN);
        binding.tituloManual.setText(TextosMashup.MANUAL_TITULO);
        binding.lblToken.setText(TextosMashup.CODIGO_ESTABLECIMIENTO);
        binding.btnBuscar.setText(TextosMashup.BUSCAR_ESTABLECIMIENTO);
        binding.btnVolver.setText(TextosMashup.VOLVER);

        binding.btnEscanear.setOnClickListener(v -> escanear());
        binding.btnImagen.setOnClickListener(v -> galeria.launch("image/*"));
        binding.btnBuscar.setOnClickListener(v -> buscar());
        binding.btnVolver.setOnClickListener(v -> finish());
        binding.txtToken.setOnEditorActionListener((v, accion, evento) -> {
            if (accion == EditorInfo.IME_ACTION_DONE) {
                buscar();
                return true;
            }
            return false;
        });

        ZonaEstadoMashup zona = new ZonaEstadoMashup(binding.zonaEstado);
        controlador.getMensaje().observe(this, mensaje -> zona.mostrar(false, mensaje, true));
    }

    private void escanear() {
        ScanOptions opciones = new ScanOptions()
                .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                .setPrompt(TextosMashup.PROMPT_ESCANER)
                .setBeepEnabled(false)
                .setOrientationLocked(false);
        camara.launch(opciones);
    }

    private void buscar() {
        ocultarTeclado();
        abrirConfirmacion(binding.txtToken.getText().toString());
    }

    /** Comprueba la forma del código y abre la confirmación; un código mal formado muestra su error. */
    private void abrirConfirmacion(String texto) {
        String token = controlador.leer(texto);
        if (token != null) {
            confirmacion.launch(new Intent(this, MashupConfirmarPagoActivity.class)
                    .putExtra(MashupConfirmarPagoActivity.EXTRA_TOKEN, token));
        }
    }

    /** Lee el QR de una imagen de la galería fuera del hilo principal. */
    private void leerImagen(Uri uri) {
        lector.execute(() -> {
            String texto;
            try {
                texto = leerQr(uri);
            } catch (IOException | RuntimeException e) {
                runOnUiThread(() -> controlador.rechazado(TextosMashup.IMAGEN_ILEGIBLE));
                return;
            }
            runOnUiThread(() -> {
                if (texto == null) {
                    controlador.rechazado(TextosMashup.IMAGEN_SIN_QR);
                } else {
                    abrirConfirmacion(texto);
                }
            });
        });
    }

    /** Decodifica el QR de la imagen (reducida si es muy grande, para no agotar la memoria). */
    private String leerQr(Uri uri) throws IOException {
        BitmapFactory.Options medidas = new BitmapFactory.Options();
        medidas.inJustDecodeBounds = true;
        try (InputStream entrada = getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(entrada, null, medidas);
        }
        int reduccion = 1;
        while (Math.max(medidas.outWidth, medidas.outHeight) / reduccion > LADO_MAXIMO) {
            reduccion *= 2;
        }
        BitmapFactory.Options opciones = new BitmapFactory.Options();
        opciones.inSampleSize = reduccion;
        Bitmap imagen;
        try (InputStream entrada = getContentResolver().openInputStream(uri)) {
            imagen = BitmapFactory.decodeStream(entrada, null, opciones);
        }
        if (imagen == null) {
            throw new IOException("Imagen no válida");
        }
        int[] pixeles = new int[imagen.getWidth() * imagen.getHeight()];
        imagen.getPixels(pixeles, 0, imagen.getWidth(), 0, 0, imagen.getWidth(), imagen.getHeight());
        String texto = DecodificadorQr.decodificar(pixeles, imagen.getWidth(), imagen.getHeight());
        imagen.recycle();
        return texto;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        lector.shutdownNow();
        binding = null;
    }
}
