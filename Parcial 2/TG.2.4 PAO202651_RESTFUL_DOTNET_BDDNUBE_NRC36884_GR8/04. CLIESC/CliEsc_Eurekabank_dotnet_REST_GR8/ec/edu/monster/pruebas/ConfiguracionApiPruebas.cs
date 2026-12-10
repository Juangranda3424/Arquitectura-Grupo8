// WPF quita System.IO de los using implícitos (choca con System.Windows.Shapes.Path).
using System.IO;
using ec.edu.monster.api;
using Xunit;

namespace ec.edu.monster.pruebas;

public class ConfiguracionApiPruebas
{
    [Fact]
    public void SinVariableSeUsaLaUrlPorDefectoConBarraFinal()
    {
        Assert.Equal("http://localhost:5267/api/", ConfiguracionApi.UrlBase(_ => null));
    }

    [Fact]
    public void LaVariableApiBaseUrlSobrescribeLaUrlSinRecompilar()
    {
        string url = ConfiguracionApi.UrlBase(nombre => nombre == "API_BASE_URL" ? "http://10.0.2.2:5267/api" : null);

        Assert.Equal("http://10.0.2.2:5267/api/", url);
    }

    [Fact]
    public void UnaVariableEnBlancoSeIgnora()
    {
        Assert.Equal("http://localhost:5267/api/", ConfiguracionApi.UrlBase(_ => "   "));
    }

    [Fact]
    public void ElValorDelArchivoSeUsaCuandoNoHayVariable()
    {
        Assert.Equal("http://servidor:8080/api/", ConfiguracionApi.UrlBase(_ => null, () => "http://servidor:8080/api"));
    }

    [Fact]
    public void LaVariableTienePrioridadSobreElArchivo()
    {
        string url = ConfiguracionApi.UrlBase(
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
        Assert.Equal("http://localhost:5267/api/", ConfiguracionApi.UrlBase(_ => null, () => valor));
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
    public void ElAppsettingsVersionadoTraeLaUrlPorDefecto()
    {
        string ruta = Path.Combine(AppContext.BaseDirectory, ConfiguracionApi.ArchivoConfiguracion);

        Assert.True(File.Exists(ruta), "appsettings.json debe copiarse junto al ejecutable");
        Assert.Equal(ConfiguracionApi.UrlBasePorDefecto, ConfiguracionApi.NormalizarUrl(ConfiguracionApi.ExtraerUrl(File.ReadAllText(ruta))!));
    }

    [Theory]
    [InlineData("http://h:1/api", "http://h:1/api/")]
    [InlineData("http://h:1/api/", "http://h:1/api/")]
    [InlineData("  http://h:1/api///  ", "http://h:1/api/")]
    public void LaUrlSeNormalizaConUnaSolaBarraFinal(string entrada, string esperado)
    {
        Assert.Equal(esperado, ConfiguracionApi.NormalizarUrl(entrada));
    }

    [Fact]
    public void ElTiempoLimiteEsDeDiezSegundos()
    {
        Assert.Equal(TimeSpan.FromSeconds(10), ConfiguracionApi.TiempoLimite);
    }
}
