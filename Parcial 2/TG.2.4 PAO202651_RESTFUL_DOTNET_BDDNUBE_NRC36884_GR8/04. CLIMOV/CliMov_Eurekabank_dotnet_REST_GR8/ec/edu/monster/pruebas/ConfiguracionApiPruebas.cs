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
    public void ElTiempoLimiteEsDeDiezSegundos()
    {
        Assert.Equal(TimeSpan.FromSeconds(10), ConfiguracionApi.TiempoLimite);
    }
}
