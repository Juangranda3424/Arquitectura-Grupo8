// WPF quita System.IO de los using implícitos (choca con System.Windows.Shapes.Path).
using System.IO;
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
    public void LasTresUrlPorDefectoSonCompletasYApuntanAlServidorLocal()
    {
        Assert.Equal("http://localhost:5267/ServicioAutenticacion", ConfiguracionServicio.UrlAutenticacionPorDefecto);
        Assert.Equal("http://localhost:5267/ServicioTransaccion", ConfiguracionServicio.UrlTransaccionPorDefecto);
        Assert.Equal("http://localhost:5267/ServicioReporte", ConfiguracionServicio.UrlReportePorDefecto);
    }

    [Fact]
    public void SobrescribirUnServicioNoCambiaLosOtros()
    {
        var variables = Variables(("WS_URL_AUTENTICACION", "http://otro:9/ws/auth/"));

        Assert.Equal("http://otro:9/ws/auth",
            ConfiguracionServicio.UrlConfigurada("autenticacion", ConfiguracionServicio.UrlAutenticacionPorDefecto, variables));
        Assert.Equal(ConfiguracionServicio.UrlTransaccionPorDefecto,
            ConfiguracionServicio.UrlConfigurada("transaccion", ConfiguracionServicio.UrlTransaccionPorDefecto, variables));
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
            ConfiguracionServicio.UrlConfigurada("reporte", ConfiguracionServicio.UrlReportePorDefecto, SinVariables, ArchivoOtroServidor));
    }

    [Fact]
    public void LaVariableDeEntornoTienePrioridadSobreElArchivo()
    {
        Assert.Equal("http://otro:9/ws/rep",
            ConfiguracionServicio.UrlConfigurada("reporte", ConfiguracionServicio.UrlReportePorDefecto,
                Variables(("WS_URL_REPORTE", "http://otro:9/ws/rep/")), ArchivoOtroServidor));
    }

    [Fact]
    public void SinArchivoOConUrlEnBlancoSeConservaLaUrlPorDefecto()
    {
        string porDefecto = ConfiguracionServicio.UrlTransaccionPorDefecto;

        Assert.Equal(porDefecto, ConfiguracionServicio.UrlConfigurada("transaccion", porDefecto, SinVariables, null));
        Assert.Equal(porDefecto, ConfiguracionServicio.UrlConfigurada("transaccion", porDefecto, SinVariables, "{ \"Servidor\": { \"Url\": \"  \" } }"));
        Assert.Equal(porDefecto, ConfiguracionServicio.UrlConfigurada("transaccion", porDefecto, SinVariables, "{ \"Logging\": {} }"));
        Assert.Equal(porDefecto, ConfiguracionServicio.UrlConfigurada("transaccion", porDefecto, SinVariables, "esto no es json"));
    }

    [Fact]
    public void ElArchivoAplicaAtodosLosServiciosConSuPropiaRuta()
    {
        Assert.Equal("http://servidor:8080/ServicioAutenticacion",
            ConfiguracionServicio.UrlConfigurada("autenticacion", ConfiguracionServicio.UrlAutenticacionPorDefecto, SinVariables, ArchivoOtroServidor));
        Assert.Equal("http://servidor:8080/ServicioTransaccion",
            ConfiguracionServicio.UrlConfigurada("transaccion", ConfiguracionServicio.UrlTransaccionPorDefecto, SinVariables, ArchivoOtroServidor));
    }

    [Fact]
    public void ElArchivoVersionadoTraeLaUrlPorDefectoDelServidorLocal()
    {
        string texto = File.ReadAllText(Path.Combine(AppContext.BaseDirectory, ConfiguracionServicio.ArchivoConfiguracion));

        Assert.Equal("http://localhost:5267", ConfiguracionServicio.UrlBaseDelArchivo(texto));
    }
}
