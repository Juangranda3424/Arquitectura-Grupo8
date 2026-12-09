package ec.edu.monster.mashup.modelo;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.LuminanceSource;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.RGBLuminanceSource;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.HybridBinarizer;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Lee un código QR de los píxeles de una imagen (galería o foto) con ZXing. Es la parte pura de «Cargar imagen»: convertir
 * la imagen en píxeles es de la vista; aquí solo se decodifica, así que se prueba sin Android.
 */
public final class DecodificadorQr {

    private DecodificadorQr() {
    }

    /**
     * @param pixeles colores ARGB de la imagen, fila por fila
     * @return el texto del código, o {@code null} si la imagen no contiene un QR legible
     */
    public static String decodificar(int[] pixeles, int ancho, int alto) {
        LuminanceSource fuente = new RGBLuminanceSource(ancho, alto, pixeles);
        String texto = intentar(fuente);
        // Un QR claro sobre fondo oscuro necesita la imagen invertida
        return texto != null ? texto : intentar(fuente.invert());
    }

    private static String intentar(LuminanceSource fuente) {
        Map<DecodeHintType, Object> pistas = new EnumMap<>(DecodeHintType.class);
        pistas.put(DecodeHintType.POSSIBLE_FORMATS, Collections.singletonList(BarcodeFormat.QR_CODE));
        pistas.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
        try {
            return new MultiFormatReader().decode(new BinaryBitmap(new HybridBinarizer(fuente)), pistas).getText();
        } catch (NotFoundException e) {
            return null;
        }
    }
}
