package ec.edu.monster.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class ConfiguracionBDTest {

    private static final Function<String, String> SIN_PROPIEDADES = nombre -> null;

    @AfterEach
    void olvidarElEntorno() {
        ConfiguracionBD.reiniciar();
    }

    @Test
    void laUrlDelDriverPideAlDriverQueNoPresenteCertificadoDeCliente() {
        ConfiguracionBD.usarEntorno(Entorno.cargar(List.of(), SIN_PROPIEDADES, Map.of(
                ConfiguracionBD.VARIABLE_URL, "jdbc:mysql://h:3306/eurekabank_tg23",
                ConfiguracionBD.VARIABLE_USUARIO, "usuario",
                ConfiguracionBD.VARIABLE_CLAVE, "clave")));

        String url = ConfiguracionBD.urlParaElDriver("serverTimezone=UTC", "connectTimeout=10000");

        // El servidor de aplicaciones deja javax.net.ssl.keyStore con su almacén: sin esto el driver
        // presenta ese certificado de cliente y el MySQL de AWS corta el saludo TLS (unknown_ca).
        assertTrue(url.startsWith("jdbc:mysql://h:3306/eurekabank_tg23"
                + "?serverTimezone=UTC&connectTimeout=10000&clientCertificateKeyStoreUrl=file:"), url);
        assertTrue(url.endsWith("/lib/security/cacerts&clientCertificateKeyStorePassword=changeit"), url);
    }

    @Test
    void elAlmacenSinClavesPrivadasEsElDeAutoridadesDelJdk() {
        assertTrue(ConfiguracionBD.PARAMETRO_ALMACEN_SIN_CLAVES
                .startsWith("clientCertificateKeyStoreUrl=file:"));
        assertTrue(ConfiguracionBD.PARAMETRO_ALMACEN_SIN_CLAVES.endsWith("/lib/security/cacerts"));
        assertEquals("clientCertificateKeyStorePassword=changeit",
                ConfiguracionBD.PARAMETRO_CLAVE_ALMACEN_SIN_CLAVES);
    }

    @Test
    void anadeLosParametrosQueFaltanCuandoLaUrlNoTieneNinguno() {
        assertEquals("jdbc:mysql://h:3306/eurekabank_tg23?serverTimezone=UTC&connectTimeout=10000",
                ConfiguracionBD.conParametros("jdbc:mysql://h:3306/eurekabank_tg23",
                        "serverTimezone=UTC", "connectTimeout=10000"));
    }

    @Test
    void conservaLosParametrosPropiosDeLaUrl() {
        assertEquals("jdbc:mysql://h/eurekabank_tg23?sslMode=REQUIRED&connectTimeout=10000",
                ConfiguracionBD.conParametros("jdbc:mysql://h/eurekabank_tg23?sslMode=REQUIRED", "connectTimeout=10000"));
    }

    @Test
    void reemplazaUnParametroQueYaEstaba() {
        assertEquals("jdbc:mysql://h/eurekabank_tg23?useSSL=false&connectTimeout=5",
                ConfiguracionBD.conParametros("jdbc:mysql://h/eurekabank_tg23?connectTimeout=99&useSSL=false",
                        "connectTimeout=5"));
    }

    @Test
    void serverTimezoneYConnectionTimeZoneSonElMismoParametro() {
        // Cada capa impone su zona horaria aunque el .env traiga la otra forma
        assertEquals("jdbc:mysql://h/eurekabank_tg23?connectionTimeZone=America/Guayaquil",
                ConfiguracionBD.conParametros("jdbc:mysql://h/eurekabank_tg23?serverTimezone=UTC",
                        "connectionTimeZone=America/Guayaquil"));
        assertEquals("jdbc:mysql://h/eurekabank_tg23?serverTimezone=UTC",
                ConfiguracionBD.conParametros("jdbc:mysql://h/eurekabank_tg23?connectionTimeZone=America/Guayaquil",
                        "serverTimezone=UTC"));
    }

    @Test
    void unaUrlConInterrogacionFinalNoDejaSeparadoresSobrantes() {
        assertEquals("jdbc:mysql://h/eurekabank_tg23?a=1", ConfiguracionBD.conParametros("jdbc:mysql://h/eurekabank_tg23?", "a=1"));
    }
}
