package ec.edu.monster.mashup.modelo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.util.EnumMap;
import java.util.Map;

import org.junit.Test;

/** «Cargar imagen»: lectura del QR de los píxeles de una imagen, con códigos generados por el propio ZXing. */
public class DecodificadorQrTest {

    private static final String CONTENIDO = "EUREKABANK|PAY|a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0";
    private static final int LADO = 300;

    /** Píxeles ARGB de un QR: negro sobre blanco, o al revés si {@code invertido}. */
    private static int[] imagenQr(String contenido, boolean invertido) throws WriterException {
        Map<EncodeHintType, Object> pistas = new EnumMap<>(EncodeHintType.class);
        pistas.put(EncodeHintType.MARGIN, 2);
        BitMatrix matriz = new QRCodeWriter().encode(contenido, BarcodeFormat.QR_CODE, LADO, LADO, pistas);
        int[] pixeles = new int[LADO * LADO];
        for (int y = 0; y < LADO; y++) {
            for (int x = 0; x < LADO; x++) {
                boolean negro = matriz.get(x, y) != invertido;
                pixeles[y * LADO + x] = negro ? 0xFF000000 : 0xFFFFFFFF;
            }
        }
        return pixeles;
    }

    @Test
    public void leeElContenidoDeUnQrNormal() throws WriterException {
        assertEquals(CONTENIDO, DecodificadorQr.decodificar(imagenQr(CONTENIDO, false), LADO, LADO));
    }

    @Test
    public void leeUnQrClaroSobreFondoOscuro() throws WriterException {
        assertEquals(CONTENIDO, DecodificadorQr.decodificar(imagenQr(CONTENIDO, true), LADO, LADO));
    }

    @Test
    public void elTextoLeidoEsElQueSeAceptaComoCodigoDePago() throws WriterException {
        String leido = DecodificadorQr.decodificar(imagenQr(CONTENIDO, false), LADO, LADO);

        assertEquals("a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0", TokenQr.leer(leido));
    }

    @Test
    public void unaImagenSinQrDevuelveNulo() {
        int[] blanco = new int[LADO * LADO];
        java.util.Arrays.fill(blanco, 0xFFFFFFFF);

        assertNull(DecodificadorQr.decodificar(blanco, LADO, LADO));
    }

    @Test
    public void unQrQueNoEsDeEurekaBankSeLeePeroNoEsUnCodigoDePago() throws WriterException {
        String leido = DecodificadorQr.decodificar(imagenQr("https://ejemplo.com", false), LADO, LADO);

        assertEquals("https://ejemplo.com", leido);
        assertNull("la confirmación solo acepta códigos de pago", TokenQr.leer(leido));
    }
}
