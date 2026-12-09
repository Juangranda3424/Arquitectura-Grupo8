package ec.edu.monster.mashup.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import ec.edu.monster.mashup.model.ContenidoQR;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class QRGeneratorTest {

    @Test
    void laImagenGeneradaSeLeeConElMismoContenido() throws Exception {
        String contenido = ContenidoQR.de("a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0");

        BufferedImage imagen = ImageIO.read(new ByteArrayInputStream(new QRGenerator().generarPNG(contenido)));
        String leido = new MultiFormatReader()
                .decode(new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(imagen))))
                .getText();

        assertEquals("EUREKABANK|PAY|a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0", leido);
        assertEquals(300, imagen.getWidth());
    }
}
