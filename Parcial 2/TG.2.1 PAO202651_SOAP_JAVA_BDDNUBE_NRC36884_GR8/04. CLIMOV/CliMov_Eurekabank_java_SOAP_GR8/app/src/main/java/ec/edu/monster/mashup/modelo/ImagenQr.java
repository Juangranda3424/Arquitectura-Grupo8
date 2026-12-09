package ec.edu.monster.mashup.modelo;

/**
 * Código QR de un comercio: su identificador, el texto codificado y la imagen PNG en Base64. La decodificación a
 * imagen es de la capa de vista ({@code android.util.Base64} no funciona en las pruebas locales).
 */
public final class ImagenQr {

    private final Long idQr;
    private final String contenido;
    private final String imagenBase64;

    public ImagenQr(Long idQr, String contenido, String imagenBase64) {
        this.idQr = idQr;
        this.contenido = contenido;
        this.imagenBase64 = imagenBase64;
    }

    public Long getIdQr() { return idQr; }
    public String getContenido() { return contenido; }
    public String getImagenBase64() { return imagenBase64; }

    /** Nombre sugerido al guardar o compartir la imagen, el mismo del web: {@code qr-comercio-<id>.png}. */
    public String nombreArchivo() {
        return "qr-comercio-" + idQr + ".png";
    }
}
