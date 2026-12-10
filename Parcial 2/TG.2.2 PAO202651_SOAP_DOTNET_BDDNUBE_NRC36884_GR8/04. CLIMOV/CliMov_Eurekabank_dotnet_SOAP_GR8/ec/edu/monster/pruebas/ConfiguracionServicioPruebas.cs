using System.ServiceModel;
using ec.edu.monster.ws;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>El origen de las variables de entorno se inyecta: las pruebas no tocan el entorno real.</summary>
public class ConfiguracionServicioPruebas
{
    private static Func<string, string?> SinVariables => _ => null;

    private static Func<string, string?> Variables(params (string nombre, string valor)[] definidas) =>
        nombre => definidas.Where(d => d.nombre == nombre).Select(d => d.valor).FirstOrDefault();

    [Fact]
    public void QuitaBarrasFinalesYEspacios()
    {
        Assert.Equal("http://h:8080/ctx/Servicio", ConfiguracionServicio.NormalizarUrl(" http://h:8080/ctx/Servicio// "));
    }

    [Fact]
    public void LaVariableDelServicioTienePrioridadYSeNormaliza()
    {
        string url = ConfiguracionServicio.UrlConfigurada("autenticacion", "http://h:1/Defecto",
            Variables(("WS_URL_AUTENTICACION", " http://otro:5267/RutaLibre/ ")));

        Assert.Equal("http://otro:5267/RutaLibre", url);
    }

    [Fact]
    public void ElNombreDeLaVariableEsWsUrlYElServicioEnMayusculas()
    {
        string? pedida = null;

        ConfiguracionServicio.UrlConfigurada("transaccion", "http://h:1/D", nombre => { pedida = nombre; return null; });

        Assert.Equal("WS_URL_TRANSACCION", pedida);
    }

    [Fact]
    public void SinConfiguracionSeUsaLaUrlPorDefectoNormalizada()
    {
        Assert.Equal("http://h:8080/ctx/Consulta",
            ConfiguracionServicio.UrlConfigurada("consulta", " http://h:8080/ctx/Consulta/ ", SinVariables));
    }

    [Fact]
    public void UnaVariableEnBlancoSeIgnora()
    {
        string url = ConfiguracionServicio.UrlConfigurada("reporte", "http://h:1/Defecto",
            Variables(("WS_URL_REPORTE", "   ")));

        Assert.Equal("http://h:1/Defecto", url);
    }

    [Fact]
    public void CadaServicioSeConfiguraPorSeparadoSinAfectarALosDemas()
    {
        var variables = Variables(("WS_URL_CONSULTA", "http://uno:1/A"));

        Assert.Equal("http://uno:1/A", ConfiguracionServicio.UrlConfigurada("consulta", "http://x/Consulta", variables));
        Assert.Equal("http://x/Operacion", ConfiguracionServicio.UrlConfigurada("operacion", "http://x/Operacion", variables));
    }

    [Fact]
    public void EnWindowsLasUrlPorDefectoSonCompletasYApuntanALocalhost()
    {
        Assert.Equal("http://localhost:5267/ServicioAutenticacion",
            ConfiguracionServicio.UrlPorDefecto(ConfiguracionServicio.RutaAutenticacion, false, false));
        Assert.Equal("http://localhost:5267/ServicioTransaccion",
            ConfiguracionServicio.UrlPorDefecto(ConfiguracionServicio.RutaTransaccion, false, false));
        Assert.Equal("http://localhost:5267/ServicioReporte",
            ConfiguracionServicio.UrlPorDefecto(ConfiguracionServicio.RutaReporte, false, false));
    }

    [Fact]
    public void EnElEmuladorDeAndroidElHostEsLocalhost()
    {
        Assert.Equal("http://localhost:5267/ServicioTransaccion",
            ConfiguracionServicio.UrlPorDefecto(ConfiguracionServicio.RutaTransaccion, true, true));
    }

    [Fact]
    public void EnUnTelefonoFisicoElHostEsLocalhost()
    {
        Assert.Equal("localhost", ConfiguracionServicio.IpPc);
        Assert.Equal($"http://{ConfiguracionServicio.IpPc}:5267/ServicioReporte",
            ConfiguracionServicio.UrlPorDefecto(ConfiguracionServicio.RutaReporte, true, false));
    }

    [Fact]
    public void SobrescribirUnServicioNoCambiaLosOtros()
    {
        var variables = Variables(("WS_URL_AUTENTICACION", "http://otro:9/ws/auth/"));
        string porDefectoAuth = ConfiguracionServicio.UrlPorDefecto(ConfiguracionServicio.RutaAutenticacion, true, true);
        string porDefectoTrans = ConfiguracionServicio.UrlPorDefecto(ConfiguracionServicio.RutaTransaccion, true, true);

        Assert.Equal("http://otro:9/ws/auth", ConfiguracionServicio.UrlConfigurada("autenticacion", porDefectoAuth, variables));
        Assert.Equal(porDefectoTrans, ConfiguracionServicio.UrlConfigurada("transaccion", porDefectoTrans, variables));
    }

    [Fact]
    public void ElBindingParaHttpNoUsaSeguridadYFijaLosTiemposLimite()
    {
        BasicHttpBinding binding = ConfiguracionServicio.CrearBinding("http://localhost:5267/ServicioReporte");

        Assert.Equal(BasicHttpSecurityMode.None, binding.Security.Mode);
        Assert.Equal(TimeSpan.FromSeconds(10), binding.OpenTimeout);
        Assert.Equal(TimeSpan.FromSeconds(10), binding.SendTimeout);
        Assert.Equal(TimeSpan.FromSeconds(10), binding.ReceiveTimeout);
        Assert.Equal(TimeSpan.FromSeconds(10), binding.CloseTimeout);
    }

    [Fact]
    public void ElBindingParaHttpsUsaSeguridadDeTransporte()
    {
        BasicHttpBinding binding = ConfiguracionServicio.CrearBinding("HTTPS://servidor/Servicio");

        Assert.Equal(BasicHttpSecurityMode.Transport, binding.Security.Mode);
    }

    private const string ArchivoOtroServidor = "{ \"Servidor\": { \"Url\": \" http://servidor:8080/ \" } }";

    [Fact]
    public void SinVariableSeUsaLaUrlBaseDelArchivoMasLaRutaDelServicio()
    {
        Assert.Equal("http://servidor:8080/ServicioReporte",
            ConfiguracionServicio.UrlConfigurada("reporte",
                ConfiguracionServicio.UrlPorDefecto(ConfiguracionServicio.RutaReporte, false, false, ArchivoOtroServidor), SinVariables));
    }

    [Fact]
    public void LaVariableDeEntornoTienePrioridadSobreElArchivo()
    {
        string delArchivo = ConfiguracionServicio.UrlPorDefecto(ConfiguracionServicio.RutaReporte, true, true, ArchivoOtroServidor);

        Assert.Equal("http://otro:9/ws/rep",
            ConfiguracionServicio.UrlConfigurada("reporte", delArchivo, Variables(("WS_URL_REPORTE", "http://otro:9/ws/rep/"))));
    }

    [Fact]
    public void SinArchivoOConUrlEnBlancoSeConservaElHostDeLaPlataforma()
    {
        Assert.Equal("http://localhost:5267/ServicioTransaccion",
            ConfiguracionServicio.UrlPorDefecto(ConfiguracionServicio.RutaTransaccion, false, false, null));
        Assert.Equal("http://localhost:5267/ServicioTransaccion",
            ConfiguracionServicio.UrlPorDefecto(ConfiguracionServicio.RutaTransaccion, true, true, "{ \"Servidor\": { \"Url\": \"  \" } }"));
        Assert.Equal($"http://{ConfiguracionServicio.IpPc}:5267/ServicioTransaccion",
            ConfiguracionServicio.UrlPorDefecto(ConfiguracionServicio.RutaTransaccion, true, false, "{ \"Logging\": {} }"));
        Assert.Equal("http://localhost:5267/ServicioTransaccion",
            ConfiguracionServicio.UrlPorDefecto(ConfiguracionServicio.RutaTransaccion, false, false, "esto no es json"));
    }

    [Fact]
    public void ElArchivoIncrustadoTraeLaUrlPorDefectoDelServidorLocal()
    {
        Assert.Equal("http://localhost:5267", ConfiguracionServicio.UrlBaseDelArchivo(ConfiguracionServicio.LeerArchivo()));
    }
}
