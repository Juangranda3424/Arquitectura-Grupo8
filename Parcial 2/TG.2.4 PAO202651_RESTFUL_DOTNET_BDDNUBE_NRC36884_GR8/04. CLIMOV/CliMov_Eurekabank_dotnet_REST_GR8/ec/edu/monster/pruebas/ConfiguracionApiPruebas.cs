using ec.edu.monster.api;
using Xunit;

namespace ec.edu.monster.pruebas;

public class ConfiguracionApiPruebas
{
    private static readonly string PorDefecto = ConfiguracionApi.UrlPorDefecto(false, false);

    [Theory]
    [InlineData("http://h:1/api", "http://h:1/api/")]
    [InlineData("http://h:1/api/", "http://h:1/api/")]
    [InlineData("  http://h:1/api///  ", "http://h:1/api/")]
    public void LaUrlSeNormalizaConUnaSolaBarraFinal(string entrada, string esperado)
    {
        Assert.Equal(esperado, ConfiguracionApi.NormalizarUrl(entrada));
    }

    [Fact]
    public void EnUnaPlataformaQueNoEsAndroidElHostEsLocalhost()
    {
        Assert.Equal("http://localhost:5267/api/", ConfiguracionApi.UrlPorDefecto(false, false));
        Assert.Equal("http://localhost:5267/api/", ConfiguracionApi.UrlPorDefecto(false, true));
    }

    [Fact]
    public void EnElEmuladorDeAndroidElHostEsElAliasDelPc()
    {
        Assert.Equal("http://10.0.2.2:5267/api/", ConfiguracionApi.UrlPorDefecto(true, true));
    }

    [Fact]
    public void EnUnTelefonoFisicoElHostEsLaIpDelPc()
    {
        // IpPc es una constante del proyecto (la IP del PC en la red local): la prueba no fija su valor.
        Assert.False(string.IsNullOrWhiteSpace(ConfiguracionApi.IpPc));
        Assert.Equal($"http://{ConfiguracionApi.IpPc}:5267/api/", ConfiguracionApi.UrlPorDefecto(true, false));
        Assert.DoesNotContain("10.0.2.2", ConfiguracionApi.UrlPorDefecto(true, false));
    }

    [Fact]
    public void LasConstantesDelProyectoSonLasDelServidor()
    {
        Assert.Equal(5267, ConfiguracionApi.Puerto);
        Assert.Equal("api", ConfiguracionApi.Ruta);
        Assert.Equal("API_BASE_URL", ConfiguracionApi.VariableUrlBase);
    }

    [Fact]
    public void SinVariableSeUsaLaUrlPorDefectoNormalizada()
    {
        Assert.Equal(PorDefecto, ConfiguracionApi.UrlBase(PorDefecto, _ => null));
    }

    [Fact]
    public void LaVariableApiBaseUrlSobrescribeLaUrlSinRecompilar()
    {
        string pedida = "";

        string url = ConfiguracionApi.UrlBase(PorDefecto, nombre =>
        {
            pedida = nombre;
            return "http://otro:9/api";
        });

        Assert.Equal("API_BASE_URL", pedida);
        Assert.Equal("http://otro:9/api/", url);
    }

    [Fact]
    public void UnaVariableEnBlancoSeIgnora()
    {
        Assert.Equal(PorDefecto, ConfiguracionApi.UrlBase(PorDefecto, _ => "   "));
    }

    [Fact]
    public void ElValorDelArchivoSeUsaCuandoNoHayVariable()
    {
        Assert.Equal("http://servidor:8080/api/", ConfiguracionApi.UrlBase(PorDefecto, _ => null, () => "http://servidor:8080/api"));
    }

    [Fact]
    public void LaVariableTienePrioridadSobreElArchivo()
    {
        string url = ConfiguracionApi.UrlBase(
            PorDefecto,
            nombre => nombre == "API_BASE_URL" ? "http://variable:1/api" : null,
            () => "http://archivo:2/api");

        Assert.Equal("http://variable:1/api/", url);
    }

    [Theory]
    [InlineData(null)]
    [InlineData("")]
    [InlineData("   ")]
    public void UnArchivoSinValorOEnBlancoConservaLaUrlPorDefecto(string? valor)
    {
        Assert.Equal(PorDefecto, ConfiguracionApi.UrlBase(PorDefecto, _ => null, () => valor));
        string android = ConfiguracionApi.UrlPorDefecto(true, true);
        Assert.Equal("http://10.0.2.2:5267/api/", ConfiguracionApi.UrlBase(android, _ => null, () => valor));
    }

    [Fact]
    public void ExtraerUrlLeeServidorUrlDelJson()
    {
        Assert.Equal("http://h:9/api/", ConfiguracionApi.ExtraerUrl("{ \"Servidor\": { \"Url\": \"http://h:9/api/\" } }"));
    }

    [Theory]
    [InlineData(null)]
    [InlineData("")]
    [InlineData("no es json")]
    [InlineData("{}")]
    [InlineData("{ \"Servidor\": { } }")]
    [InlineData("{ \"Servidor\": { \"Url\": 5 } }")]
    public void ExtraerUrlDevuelveNuloSiElJsonNoTraeValor(string? json)
    {
        Assert.Null(ConfiguracionApi.ExtraerUrl(json));
    }

    [Fact]
    public void ElAppsettingsEmpaquetadoExisteYNoFuerzaUnaUrl()
    {
        using Stream? flujo = typeof(ConfiguracionApi).Assembly.GetManifestResourceStream(ConfiguracionApi.ArchivoConfiguracion);

        Assert.NotNull(flujo);
        Assert.True(string.IsNullOrWhiteSpace(ConfiguracionApi.UrlDelArchivo()));
    }

    [Fact]
    public void ElTiempoLimiteEsDeDiezSegundos()
    {
        Assert.Equal(TimeSpan.FromSeconds(10), ConfiguracionApi.TiempoLimite);
    }
}
