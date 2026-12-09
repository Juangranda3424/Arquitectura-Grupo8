using System.Globalization;
using ec.edu.monster.vista;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>
/// Tema claro/oscuro de la consola (identidad compartida S8): nombres, alternancia, paleta y recuerdo entre
/// ejecuciones. El archivo real del perfil no se toca: las pruebas usan una carpeta temporal.
/// </summary>
public class TemaPruebas
{
    [Theory]
    [InlineData("claro")]
    [InlineData("CLARO")]
    [InlineData(" Light ")]
    [InlineData("dia")]
    public void ElTemaClaroSeReconoceEnEspanolYEnIngles(string valor)
    {
        Assert.Equal(Tema.Claro, Tema.PorNombre(valor));
    }

    [Theory]
    [InlineData("oscuro")]
    [InlineData("Oscuro")]
    [InlineData("dark")]
    [InlineData("noche")]
    public void ElTemaOscuroSeReconoceEnEspanolYEnIngles(string valor)
    {
        Assert.Equal(Tema.Oscuro, Tema.PorNombre(valor));
    }

    [Fact]
    public void UnNombreQueNoEsDeTemaNoSeReconoce()
    {
        Assert.Null(Tema.PorNombre("otro"));
        Assert.Null(Tema.PorNombre(""));
        Assert.Null(Tema.PorNombre(null));
    }

    [Fact]
    public void ElTemaOpuestoAlternaEntreClaroYOscuroYSeNombraComoLoVeElUsuario()
    {
        Assert.Equal(Tema.Oscuro, Tema.Claro.Opuesto);
        Assert.Equal(Tema.Claro, Tema.Oscuro.Opuesto);
        Assert.Equal("claro", Tema.Claro.Nombre);
        Assert.Equal("oscuro", Tema.Oscuro.Nombre);
    }

    [Fact]
    public void CadaTemaDefineLosOchoColoresDeLaInterfazEnTruecolor()
    {
        foreach (Tema tema in new[] { Tema.Claro, Tema.Oscuro })
        {
            foreach (Tema.Rol rol in Enum.GetValues<Tema.Rol>())
            {
                (int r, int g, int b) = tema.Rgb(rol);
                Assert.InRange(r, 0, 255);
                Assert.InRange(g, 0, 255);
                Assert.InRange(b, 0, 255);
                Assert.Equal("38;2;" + r.ToString(CultureInfo.InvariantCulture) + ";"
                    + g.ToString(CultureInfo.InvariantCulture) + ";"
                    + b.ToString(CultureInfo.InvariantCulture), tema.Codigo(rol));
            }
        }
    }

    [Fact]
    public void ElTemaOscuroUsaLosColoresOscurosDeLaPortadaCompartida()
    {
        Assert.Equal((129, 140, 248), Tema.Oscuro.Rgb(Tema.Rol.Primario));
        Assert.Equal((167, 139, 250), Tema.Oscuro.Rgb(Tema.Rol.Acento));
        Assert.Equal((16, 185, 129), Tema.Oscuro.Rgb(Tema.Rol.Exito));
        Assert.Equal((239, 68, 68), Tema.Oscuro.Rgb(Tema.Rol.Error));
    }

    [Fact]
    public void ElTemaClaroUsaElIndigoYElVioletaDeLaPortadaCompartida()
    {
        Assert.Equal((79, 70, 229), Tema.Claro.Rgb(Tema.Rol.Primario));
        Assert.Equal((124, 58, 237), Tema.Claro.Rgb(Tema.Rol.Acento));
    }

    [Theory]
    [InlineData("15;0", "oscuro")]     // COLORFGBG = primer plano;fondo: fondo 0 es oscuro
    [InlineData("15;15", "claro")]
    [InlineData("0;15", "claro")]
    [InlineData("0;7", "claro")]
    [InlineData("0;6", "oscuro")]
    [InlineData(null, "oscuro")]
    [InlineData("sin-formato", "oscuro")]
    public void SinTemaGuardadoSeUsaElFondoQueAnunciaLaTerminal(string? colorFgbg, string esperado)
    {
        // Tema.Claro/Tema.Oscuro son instancias (no constantes), por eso el dato va como texto.
        Tema temaEsperado = esperado == "claro" ? Tema.Claro : Tema.Oscuro;
        Assert.Equal(temaEsperado, Tema.PorFondo(colorFgbg));
    }

    [Fact]
    public void ElTemaSeGuardaYSeVuelveALeerEnElArchivoDelCliente()
    {
        string carpeta = Path.Combine(Path.GetTempPath(), "eureka-tema-" + Guid.NewGuid().ToString("N"));
        string archivo = Path.Combine(carpeta, "tema-clicon-rest-dotnet.txt");
        try
        {
            Tema.Claro.GuardarArchivo(archivo);

            Assert.Equal(Tema.Claro, Tema.LeerArchivo(archivo));
            Assert.Equal("claro", File.ReadAllText(archivo).Trim());
        }
        finally
        {
            if (Directory.Exists(carpeta))
            {
                Directory.Delete(carpeta, true);
            }
        }
    }

    [Fact]
    public void UnArchivoIlegibleSeTrataComoSiNoHubieraTemaGuardado()
    {
        string carpeta = Path.Combine(Path.GetTempPath(), "eureka-tema-" + Guid.NewGuid().ToString("N"));
        string archivo = Path.Combine(carpeta, "tema-clicon-rest-dotnet.txt");
        try
        {
            Directory.CreateDirectory(carpeta);
            File.WriteAllText(archivo, "turquesa");

            Assert.Null(Tema.LeerArchivo(archivo));
            Assert.Null(Tema.LeerArchivo(Path.Combine(carpeta, "no-existe.txt")));
        }
        finally
        {
            if (Directory.Exists(carpeta))
            {
                Directory.Delete(carpeta, true);
            }
        }
    }

    [Fact]
    public void ElTemaSeGuardaEnLaCarpetaDelClienteDentroDelPerfilDelUsuario()
    {
        string ruta = Tema.RutaPredefinida();

        Assert.EndsWith(Path.Combine(".eurekabank", "tema-clicon-rest-dotnet.txt"), ruta);
        Assert.StartsWith(Environment.GetFolderPath(Environment.SpecialFolder.UserProfile), ruta);
    }
}
