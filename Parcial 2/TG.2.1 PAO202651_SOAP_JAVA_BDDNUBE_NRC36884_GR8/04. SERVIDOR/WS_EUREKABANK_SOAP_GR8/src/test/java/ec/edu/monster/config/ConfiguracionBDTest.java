package ec.edu.monster.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ConfiguracionBDTest {

    @Test
    void anadeLosParametrosQueFaltanCuandoLaUrlNoTieneNinguno() {
        assertEquals("jdbc:mysql://h:3306/eurekabank?serverTimezone=UTC&connectTimeout=10000",
                ConfiguracionBD.conParametros("jdbc:mysql://h:3306/eurekabank",
                        "serverTimezone=UTC", "connectTimeout=10000"));
    }

    @Test
    void conservaLosParametrosPropiosDeLaUrl() {
        assertEquals("jdbc:mysql://h/eurekabank?sslMode=REQUIRED&connectTimeout=10000",
                ConfiguracionBD.conParametros("jdbc:mysql://h/eurekabank?sslMode=REQUIRED", "connectTimeout=10000"));
    }

    @Test
    void reemplazaUnParametroQueYaEstaba() {
        assertEquals("jdbc:mysql://h/eurekabank?useSSL=false&connectTimeout=5",
                ConfiguracionBD.conParametros("jdbc:mysql://h/eurekabank?connectTimeout=99&useSSL=false",
                        "connectTimeout=5"));
    }

    @Test
    void serverTimezoneYConnectionTimeZoneSonElMismoParametro() {
        // Cada capa impone su zona horaria aunque el .env traiga la otra forma
        assertEquals("jdbc:mysql://h/eurekabank?connectionTimeZone=America/Guayaquil",
                ConfiguracionBD.conParametros("jdbc:mysql://h/eurekabank?serverTimezone=UTC",
                        "connectionTimeZone=America/Guayaquil"));
        assertEquals("jdbc:mysql://h/eurekabank?serverTimezone=UTC",
                ConfiguracionBD.conParametros("jdbc:mysql://h/eurekabank?connectionTimeZone=America/Guayaquil",
                        "serverTimezone=UTC"));
    }

    @Test
    void unaUrlConInterrogacionFinalNoDejaSeparadoresSobrantes() {
        assertEquals("jdbc:mysql://h/eurekabank?a=1", ConfiguracionBD.conParametros("jdbc:mysql://h/eurekabank?", "a=1"));
    }
}
