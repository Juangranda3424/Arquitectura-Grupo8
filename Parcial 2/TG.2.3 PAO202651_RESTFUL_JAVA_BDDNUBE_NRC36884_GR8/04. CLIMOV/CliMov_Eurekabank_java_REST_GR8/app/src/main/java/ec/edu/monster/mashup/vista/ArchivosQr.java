package ec.edu.monster.mashup.vista;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.util.Base64;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * Guardar y compartir la imagen del QR de un comercio. No pide ningún permiso: guardar usa el selector de documentos del
 * sistema (el usuario elige dónde) y compartir entrega el archivo a la otra app con un {@link FileProvider}, por un URI temporal
 * de solo lectura sobre la subcarpeta {@code qr/} de la caché.
 */
final class ArchivosQr {

    private static final String CARPETA_CACHE = "qr";

    private ArchivosQr() {
    }

    /** Los bytes del PNG, que el servidor entrega en Base64. */
    static byte[] png(String imagenBase64) {
        return Base64.decode(imagenBase64, Base64.DEFAULT);
    }

    /** Escribe la imagen en el documento que eligió el usuario. */
    static void guardar(ContentResolver resolvedor, Uri destino, byte[] png) throws IOException {
        try (OutputStream salida = resolvedor.openOutputStream(destino)) {
            if (salida == null) {
                throw new IOException("No se pudo abrir el destino");
            }
            salida.write(png);
        }
    }

    /** Abre el selector de aplicaciones para compartir la imagen. */
    static void compartir(Activity actividad, byte[] png, String nombreArchivo, String titulo) throws IOException {
        File carpeta = new File(actividad.getCacheDir(), CARPETA_CACHE);
        if (!carpeta.isDirectory() && !carpeta.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta temporal");
        }
        File archivo = new File(carpeta, nombreArchivo);
        try (FileOutputStream salida = new FileOutputStream(archivo)) {
            salida.write(png);
        }
        Uri uri = FileProvider.getUriForFile(actividad, actividad.getPackageName() + ".fileprovider", archivo);
        Intent envio = new Intent(Intent.ACTION_SEND)
                .setType("image/png")
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        actividad.startActivity(Intent.createChooser(envio, titulo));
    }
}
