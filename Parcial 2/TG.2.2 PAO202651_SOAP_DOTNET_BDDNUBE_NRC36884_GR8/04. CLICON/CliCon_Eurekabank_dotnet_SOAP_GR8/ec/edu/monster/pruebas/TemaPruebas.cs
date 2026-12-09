using ec.edu.monster.vista;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>
/// Tema claro/oscuro de la consola (identidad compartida S8): nombres, alternancia, paleta y preferencia guardada.
/// </summary>
[Collection(ColeccionConsola.Nombre)]
public class TemaPruebas
{
    [Fact]
    public void ElNombreDelTemaSeReconoceEnEspanolYEnIngles()
    {
        Assert.Equal<Tema?>(Tema.Claro, Temas.PorNombre("claro"));
        Assert.Equal<Tema?>(Tema.Claro, Temas.PorNombre(" Light "));
        Assert.Equal<Tema?>(Tema.Oscuro, Temas.PorNombre("OSCURO"));
        Assert.Equal<Tema?>(Tema.Oscuro, Temas.PorNombre("dark"));
        Assert.Null(Temas.PorNombre("otro"));
        Assert.Null(Temas.PorNombre(null));
    }

    [Fact]
    public void ElTemaOpuestoAlternaEntreClaroYOscuro()
    {
        Assert.Equal(Tema.Oscuro, Temas.Opuesto(Tema.Claro));
        Assert.Equal(Tema.Claro, Temas.Opuesto(Tema.Oscuro));
        Assert.Equal("claro", Temas.Nombre(Tema.Claro));
        Assert.Equal("oscuro", Temas.Nombre(Tema.Oscuro));
    }

    [Fact]
    public void CadaTemaDefineLosOchoColoresDeLaInterfaz()
    {
        foreach (Tema tema in Enum.GetValues<Tema>())
        {
            foreach (RolColor rol in Enum.GetValues<RolColor>())
            {
                Assert.StartsWith("38;2;", Temas.Codigo(tema, rol));
            }
        }
    }

    [Fact]
    public void LaVariableDeEntornoFijaElTemaInicial()
    {
        string? original = Environment.GetEnvironmentVariable(Temas.Variable);
        try
        {
            Temas.ArchivoForzado = Path.Combine(Path.GetTempPath(), "eurekabank-sin-preferencia-" + Guid.NewGuid().ToString("N"));
            Environment.SetEnvironmentVariable(Temas.Variable, "claro");
            Assert.Equal(Tema.Claro, Temas.Inicial());
            Environment.SetEnvironmentVariable(Temas.Variable, "Oscuro");
            Assert.Equal(Tema.Oscuro, Temas.Inicial());
        }
        finally
        {
            Environment.SetEnvironmentVariable(Temas.Variable, original);
            Temas.ArchivoForzado = null;
        }
    }

    [Fact]
    public void LaPreferenciaGuardadaSeLeeEnLaSiguienteEjecucion()
    {
        string carpeta = Path.Combine(Path.GetTempPath(), "eurekabank-tema-" + Guid.NewGuid().ToString("N"));
        try
        {
            Temas.ArchivoForzado = Path.Combine(carpeta, "tema-clicon.txt");
            Assert.Null(Temas.LeerPreferencia());

            Temas.Guardar(Tema.Claro);
            Assert.Equal<Tema?>(Tema.Claro, Temas.LeerPreferencia());

            Temas.Guardar(Tema.Oscuro);
            Assert.Equal<Tema?>(Tema.Oscuro, Temas.LeerPreferencia());
        }
        finally
        {
            Temas.ArchivoForzado = null;
            if (Directory.Exists(carpeta))
            {
                Directory.Delete(carpeta, recursive: true);
            }
        }
    }
}
