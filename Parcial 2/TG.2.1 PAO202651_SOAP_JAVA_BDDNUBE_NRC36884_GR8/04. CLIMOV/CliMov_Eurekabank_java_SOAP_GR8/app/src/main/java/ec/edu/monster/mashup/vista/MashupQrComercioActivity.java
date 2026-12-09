package ec.edu.monster.mashup.vista;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import ec.edu.monster.databinding.ActivityMashupQrComercioBinding;
import ec.edu.monster.mashup.controlador.QrComercioMashupControlador;
import ec.edu.monster.mashup.modelo.ImagenQr;

import java.io.IOException;

/**
 * Código QR de un comercio: la imagen que genera el servidor, el texto que codifica y dos acciones: guardar la imagen donde el
 * usuario elija o compartirla con otra aplicación. Solo el administrador.
 */
public class MashupQrComercioActivity extends PantallaMashupActivity {

    /** Identificador del código (del servidor) y nombre del comercio que se muestra sobre la imagen. */
    public static final String EXTRA_ID_QR = "ec.edu.monster.mashup.ID_QR";
    public static final String EXTRA_COMERCIO = "ec.edu.monster.mashup.COMERCIO";

    private ActivityMashupQrComercioBinding binding;
    private ZonaEstadoMashup zona;
    private byte[] png;
    private ImagenQr qr;

    private final ActivityResultLauncher<String> guardar =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("image/png"), destino -> {
                if (destino == null || png == null) {
                    return;
                }
                try {
                    ArchivosQr.guardar(getContentResolver(), destino, png);
                    zona.mostrar(false, TextosMashup.IMAGEN_GUARDADA, false);
                } catch (IOException | RuntimeException e) {
                    zona.mostrar(false, TextosMashup.IMAGEN_NO_GUARDADA, true);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        QrComercioMashupControlador controlador = controlador(QrComercioMashupControlador.class);
        if (sinSesion(controlador.haySesion())) {
            return;
        }
        binding = ActivityMashupQrComercioBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        instalarBarra(binding.barra);

        binding.txtEncabezado.setText(TextosMashup.TITULO_QR);
        binding.txtComercio.setText(getIntent().getStringExtra(EXTRA_COMERCIO));
        binding.imgQr.setContentDescription(TextosMashup.QR_ALT);
        binding.btnDescargar.setText(TextosMashup.DESCARGAR_IMAGEN);
        binding.btnCompartir.setText(TextosMashup.COMPARTIR);
        binding.btnVolver.setText(TextosMashup.VOLVER);
        binding.btnVolver.setOnClickListener(v -> finish());
        binding.btnDescargar.setOnClickListener(v -> {
            if (qr != null) {
                guardar.launch(qr.nombreArchivo());
            }
        });
        binding.btnCompartir.setOnClickListener(v -> compartir());

        zona = new ZonaEstadoMashup(binding.zonaEstado);
        controlador.getEstado().observe(this, estado -> {
            zona.mostrar(estado.ocupado, estado.mensaje, estado.error);
            if (estado.datos.sesionNoValida) {
                volverPorSesionNoValida(estado.mensaje);
                return;
            }
            ImagenQr datos = estado.datos.valor;
            int visible = datos == null ? View.GONE : View.VISIBLE;
            binding.panelQr.setVisibility(visible);
            binding.btnDescargar.setVisibility(visible);
            binding.btnCompartir.setVisibility(visible);
            if (datos != null && qr == null) {
                mostrar(datos);
            }
        });
        controlador.cargar(getIntent().getStringExtra(EXTRA_ID_QR));
    }

    private void mostrar(ImagenQr datos) {
        byte[] bytes = ArchivosQr.png(datos.getImagenBase64());
        Bitmap imagen = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        if (imagen == null) {
            zona.mostrar(false, TextosMashup.IMAGEN_ILEGIBLE, true);
            return;
        }
        qr = datos;
        png = bytes;
        binding.imgQr.setImageBitmap(imagen);
        binding.txtContenido.setText(datos.getContenido());
    }

    private void compartir() {
        if (qr == null || png == null) {
            return;
        }
        try {
            ArchivosQr.compartir(this, png, qr.nombreArchivo(), TextosMashup.COMPARTIR_QR);
        } catch (IOException | RuntimeException e) {
            zona.mostrar(false, TextosMashup.IMAGEN_NO_COMPARTIDA, true);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
