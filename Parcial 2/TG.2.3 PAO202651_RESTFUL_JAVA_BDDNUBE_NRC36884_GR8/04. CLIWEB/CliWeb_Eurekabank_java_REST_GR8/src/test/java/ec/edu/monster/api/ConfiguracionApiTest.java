package ec.edu.monster.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfiguracionApiTest {

    @AfterEach
    void limpiar() {
        System.clearProperty("api.base.url");
    }

    @Test
    void normalizaConUnaSolaBarraFinalYSinEspacios() {
        assertEquals("http://h:8080/ctx/api/", ConfiguracionApi.normalizarUrl("  http://h:8080/ctx/api  "));
        assertEquals("http://h:8080/ctx/api/", ConfiguracionApi.normalizarUrl("http://h:8080/ctx/api///"));
        assertEquals("http://h:8080/ctx/api/", ConfiguracionApi.normalizarUrl("http://h:8080/ctx/api/"));
    }

    @Test
    void laPropiedadSobrescribeLaUrlPorDefecto() {
        System.setProperty("api.base.url", "http://otro:9090/X/api");

        assertEquals("http://otro:9090/X/api/", ConfiguracionApi.urlBase());
    }

    @Test
    void sinPropiedadLaUrlTerminaEnBarraYLlevaElPrefijoApi() {
        System.setProperty("api.base.url", " ");

        String url = ConfiguracionApi.urlBase();

        assertTrue(url.endsWith("/"));
        assertTrue(url.endsWith("/api/"));
    }

    private static final String RECURSO_INEXISTENTE = "no-existe-config.properties";

    private static String resolver(String propiedad, String entorno, Path local, String recurso) {
        return ConfiguracionApi.urlBase(k -> propiedad, k -> entorno, local, recurso);
    }

    private static Path archivo(Path dir, String contenido) throws IOException {
        Path f = dir.resolve("config.properties");
        Files.writeString(f, contenido);
        return f;
    }

    @Test
    void sinPropiedadNiEntornoSeUsaElValorDelArchivoLocal(@TempDir Path dir) throws IOException {
        Path f = archivo(dir, "servidor.url=http://archivo:7070/Y/api\n");

        assertEquals("http://archivo:7070/Y/api/", resolver(null, null, f, RECURSO_INEXISTENTE));
    }

    @Test
    void laPropiedadYElEntornoGananAlArchivo(@TempDir Path dir) throws IOException {
        Path f = archivo(dir, "servidor.url=http://archivo:7070/Y/api\n");

        assertEquals("http://prop:1/api/", resolver("http://prop:1/api", "http://env:2/api", f, RECURSO_INEXISTENTE));
        assertEquals("http://env:2/api/", resolver(" ", "http://env:2/api", f, RECURSO_INEXISTENTE));
    }

    @Test
    void archivoAusenteOEnBlancoMantieneLaUrlPorDefecto(@TempDir Path dir) throws IOException {
        Path ausente = dir.resolve("nada.properties");
        Path blanco = archivo(dir, "servidor.url=   \n");

        assertEquals(ConfiguracionApi.URL_BASE_POR_DEFECTO, resolver(null, null, ausente, RECURSO_INEXISTENTE));
        assertEquals(ConfiguracionApi.URL_BASE_POR_DEFECTO, resolver(null, null, blanco, RECURSO_INEXISTENTE));
    }

    @Test
    void elArchivoLocalGanaAlEmpaquetadoYElEmpaquetadoCoincideConElDefecto(@TempDir Path dir) throws IOException {
        Path ausente = dir.resolve("nada.properties");
        Path f = archivo(dir, "servidor.url=http://local:5/Z/api\n");

        assertEquals("http://local:5/Z/api/", resolver(null, null, f, "config.properties"));
        assertEquals(ConfiguracionApi.URL_BASE_POR_DEFECTO, resolver(null, null, ausente, "config.properties"));
    }
}
