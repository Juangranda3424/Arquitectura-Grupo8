package ec.edu.monster.api;

/**
 * Puente público hacia las utilidades de {@link TraductorApi} (que es privada del paquete) para los clientes de otros
 * paquetes, como el del Mashup. No agrega lógica: reutiliza la codificación de rutas y el Basic ya probados, sin
 * duplicarlos ni modificar los archivos copiados del núcleo.
 */
public final class AyudasApi {

    private AyudasApi() {
    }

    /** Codifica un valor de ruta o de consulta (los espacios salen como %20). */
    public static String codificar(String valor) {
        return TraductorApi.codificar(valor == null ? "" : valor);
    }

    /** Valor completo de la cabecera {@code Authorization: Basic}. */
    public static String autorizacionBasic(String usuario, String clave) {
        return TraductorApi.autorizacionBasic(usuario, clave);
    }
}
