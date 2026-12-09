using ec.edu.monster.db;
using Microsoft.Extensions.Configuration;
using Xunit;

namespace ec.edu.monster.pruebas;

public class AccesoDBPruebas
{
    private static IConfiguration Configuracion(string? cadena) =>
        new ConfigurationBuilder()
            .AddInMemoryCollection(new Dictionary<string, string?> { ["ConnectionStrings:Eurekabank"] = cadena })
            .Build();

    [Fact]
    public void TomaLaCadenaDeLaConfiguracion()
    {
        var acceso = new AccesoDB(Configuracion("Server=localhost,1433;Database=eurekabank"));

        Assert.Equal("Server=localhost,1433;Database=eurekabank", acceso.CadenaConexion);
    }

    [Theory]
    [InlineData(null)]
    [InlineData("   ")]
    public void SinCadenaExplicaQueFalta(string? cadena)
    {
        var error = Assert.Throws<InvalidOperationException>(() => new AccesoDB(Configuracion(cadena)));

        Assert.Contains("ConnectionStrings:Eurekabank", error.Message);
    }
}
