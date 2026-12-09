package ec.edu.monster.mashup.api;

/** Código QR de un comercio: su identificador, el texto codificado y la imagen PNG. */
public record ImagenQr(Long idQr, String contenido, byte[] png) {
}
