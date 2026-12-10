package ec.edu.monster.ws;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ec.edu.monster.ws.generado.autenticacion.ServicioAutenticacion_Service;
import jakarta.xml.ws.BindingProvider;
import java.util.Properties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

class ConfiguracionServicioTest {

    private final java.util.function.Supplier<Properties> fuenteOriginal = ConfiguracionServicio.fuenteArchivo;

    /** Archivo de configuración simulado: las pruebas no dependen del config.properties real. */
    private static void conArchivo(String url) {
        Properties props = new Properties();
        if (url != null) {
            props.setProperty("servidor.url", url);
        }
        ConfiguracionServicio.fuenteArchivo = () -> props;
    }

    @AfterEach
    void limpiar() {
        ConfiguracionServicio.fuenteArchivo = fuenteOriginal;
        System.clearProperty("ws.url");
        System.clearProperty("ws.url.consulta");
        System.clearProperty("ws.url.autenticacion");
    }

    @Test
    void quitaBarrasFinalesYEspacios() {
        assertEquals("http://h:8080/ctx/Servicio", ConfiguracionServicio.normalizarUrl(" http://h:8080/ctx/Servicio// "));
    }

    @Test
    void laPropiedadWsUrlTienePrioridadYSeNormaliza() {
        System.setProperty("ws.url", " http://otro:5267/RutaLibre/ ");

        assertEquals("http://otro:5267/RutaLibre", ConfiguracionServicio.urlConfigurada());
    }

    @Test
    void sinConfiguracionSeUsaLaUrlPorDefectoCompleta() {
        // Si hay una variable de entorno WS_URL en la máquina de pruebas, esta prueba no aplica.
        Assumptions.assumeTrue(System.getenv("WS_URL") == null);
        conArchivo(null);

        assertEquals(ConfiguracionServicio.URL_POR_DEFECTO, ConfiguracionServicio.urlConfigurada());
    }

    @Test
    void configurarFijaLaUrlCompletaSinAnadirRutas() {
        BindingProvider puerto = (BindingProvider) ConfiguracionServicio.configurar(new ServicioAutenticacion_Service().getServicioAutenticacionPort(), " http://h:1/Ruta// ");

        assertEquals("http://h:1/Ruta", puerto.getRequestContext().get(BindingProvider.ENDPOINT_ADDRESS_PROPERTY));
    }

    // ------------------------------------------------------------------ varios servicios (una URL completa por servicio)

    @Test
    void laPropiedadWsUrlConElNombreDelServicioTienePrioridadYSeNormaliza() {
        Assumptions.assumeTrue(System.getenv("WS_URL_CONSULTA") == null);
        System.setProperty("ws.url.consulta", " http://otro:5267/RutaLibre/ ");

        assertEquals("http://otro:5267/RutaLibre",
                ConfiguracionServicio.urlConfigurada("consulta", "http://h:8080/ctx/Consulta"));
    }

    @Test
    void sinConfiguracionDelServicioSeUsaSuUrlPorDefectoNormalizada() {
        Assumptions.assumeTrue(System.getenv("WS_URL_CONSULTA") == null);

        assertEquals("http://h:8080/ctx/Consulta",
                ConfiguracionServicio.urlConfigurada("consulta", " http://h:8080/ctx/Consulta/ "));
    }

    @Test
    void cadaServicioSeConfiguraPorSeparadoSinAfectarALosDemas() {
        Assumptions.assumeTrue(System.getenv("WS_URL_CONSULTA") == null && System.getenv("WS_URL_OPERACION") == null);
        System.setProperty("ws.url.consulta", "http://uno:1/A");

        assertEquals("http://uno:1/A", ConfiguracionServicio.urlConfigurada("consulta", "http://x/Consulta"));
        assertEquals("http://x/Operacion", ConfiguracionServicio.urlConfigurada("operacion", "http://x/Operacion"));
    }

    // ------------------------------------------------------------------ propias de EurekaBank

    @Test
    void lasTresUrlsPorDefectoDeEurekaBankSonCompletasYApuntanAlServidorLocal() {
        Assumptions.assumeTrue(System.getenv("WS_URL_AUTENTICACION") == null
                && System.getenv("WS_URL_TRANSACCION") == null && System.getenv("WS_URL_REPORTE") == null);

        assertEquals("http://localhost:8080/WS_EUREKABANK_SOAP_GR8/ServicioAutenticacion", ConfiguracionServicio.urlAutenticacion());
        assertEquals("http://localhost:8080/WS_EUREKABANK_SOAP_GR8/ServicioTransaccion", ConfiguracionServicio.urlTransaccion());
        assertEquals("http://localhost:8080/WS_EUREKABANK_SOAP_GR8/ServicioReporte", ConfiguracionServicio.urlReporte());
    }

    @Test
    void sobrescribirUnServicioDeEurekaBankNoCambiaLosOtros() {
        Assumptions.assumeTrue(System.getenv("WS_URL_AUTENTICACION") == null && System.getenv("WS_URL_TRANSACCION") == null);
        System.setProperty("ws.url.autenticacion", "http://dotnet:5267/ws/auth/");

        assertEquals("http://dotnet:5267/ws/auth", ConfiguracionServicio.urlAutenticacion());
        assertEquals(ConfiguracionServicio.URL_TRANSACCION, ConfiguracionServicio.urlTransaccion());
    }

    // ------------------------------------------------------------------ config.properties (servidor.url)

    @Test
    void sinPropiedadNiEntornoSeUsaElValorDelArchivoComoBaseDeCadaServicio() {
        Assumptions.assumeTrue(System.getenv("WS_URL_AUTENTICACION") == null && System.getenv("WS_URL_TRANSACCION") == null
                && System.getenv("WS_URL_REPORTE") == null);
        conArchivo(" http://servidor:9090/Otro/ ");

        assertEquals("http://servidor:9090/Otro/ServicioAutenticacion", ConfiguracionServicio.urlAutenticacion());
        assertEquals("http://servidor:9090/Otro/ServicioTransaccion", ConfiguracionServicio.urlTransaccion());
        assertEquals("http://servidor:9090/Otro/ServicioReporte", ConfiguracionServicio.urlReporte());
    }

    @Test
    void sinPropiedadNiEntornoLaUrlGeneralTomaElValorDelArchivo() {
        Assumptions.assumeTrue(System.getenv("WS_URL") == null);
        conArchivo("http://servidor:9090/Otro/");

        assertEquals("http://servidor:9090/Otro", ConfiguracionServicio.urlConfigurada());
    }

    @Test
    void laPropiedadGanaAlArchivo() {
        Assumptions.assumeTrue(System.getenv("WS_URL") == null && System.getenv("WS_URL_AUTENTICACION") == null);
        conArchivo("http://servidor:9090/Otro");
        System.setProperty("ws.url", "http://prop:1/A");
        System.setProperty("ws.url.autenticacion", "http://prop:1/Auth");

        assertEquals("http://prop:1/A", ConfiguracionServicio.urlConfigurada());
        assertEquals("http://prop:1/Auth", ConfiguracionServicio.urlAutenticacion());
        assertEquals("http://servidor:9090/Otro/ServicioTransaccion", ConfiguracionServicio.urlTransaccion());
    }

    @Test
    void sinArchivoOConValorEnBlancoSeMantienenLosValoresPorDefecto() {
        Assumptions.assumeTrue(System.getenv("WS_URL") == null && System.getenv("WS_URL_AUTENTICACION") == null);

        for (String url : new String[] {null, "", "   "}) {
            conArchivo(url);
            assertEquals(ConfiguracionServicio.URL_POR_DEFECTO, ConfiguracionServicio.urlConfigurada());
            assertEquals(ConfiguracionServicio.URL_AUTENTICACION, ConfiguracionServicio.urlAutenticacion());
        }
        ConfiguracionServicio.fuenteArchivo = () -> null;
        assertEquals(ConfiguracionServicio.URL_AUTENTICACION, ConfiguracionServicio.urlAutenticacion());
    }

    @Test
    void elConfigPropertiesEmpaquetadoTraeLaUrlPorDefectoDeLosServicios() {
        Assumptions.assumeTrue(System.getenv("WS_URL_AUTENTICACION") == null);
        ConfiguracionServicio.fuenteArchivo = fuenteOriginal;

        assertEquals("http://localhost:8080/WS_EUREKABANK_SOAP_GR8", ConfiguracionServicio.valorArchivo());
        assertEquals(ConfiguracionServicio.URL_AUTENTICACION, ConfiguracionServicio.urlAutenticacion());
    }
}
