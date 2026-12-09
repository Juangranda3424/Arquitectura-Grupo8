using ec.edu.monster.vista;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>
/// Dibujo de la consola (identidad compartida S8): detección de los colores ANSI, códigos de la paleta, degradado del
/// monograma y medidas en texto plano. Va en la colección de la consola porque cambia el tema y el color globales.
/// </summary>
[Collection(ColeccionConsola.Nombre)]
public class ConsolaPruebas
{
    private static Func<string, string?> Entorno(params (string Nombre, string Valor)[] variables) =>
        nombre => variables.Where(v => v.Nombre == nombre).Select(v => (string?)v.Valor).FirstOrDefault();

    private static readonly Func<string, string?> SinVariables = _ => null;

    [Fact]
    public void LaSalidaRedirigidaSeDibujaEnTextoPlano()
    {
        Assert.False(Consola.DebeUsarColor(salidaRedirigida: true, windows: false, SinVariables));
        Assert.True(Consola.DebeUsarColor(salidaRedirigida: false, windows: false, SinVariables));
    }

    [Fact]
    public void NoColorApagaLosColoresAunqueSeFuerce()
    {
        Assert.False(Consola.DebeUsarColor(salidaRedirigida: false, windows: false,
            Entorno(("NO_COLOR", ""), ("EUREKA_COLOR", "1"))));
    }

    [Theory]
    [InlineData("1")]
    [InlineData("si")]
    [InlineData("sí")]
    [InlineData("true")]
    [InlineData("on")]
    [InlineData(" YES ")]
    public void EurekaColorEnciendeLosColoresAunqueLaSalidaEsteRedirigida(string valor)
    {
        Assert.True(Consola.DebeUsarColor(salidaRedirigida: true, windows: true,
            Entorno(("EUREKA_COLOR", valor))));
    }

    [Fact]
    public void EurekaColorConCeroDejaLaDeteccionAutomatica()
    {
        Assert.False(Consola.DebeUsarColor(salidaRedirigida: true, windows: false, Entorno(("EUREKA_COLOR", "0"))));
    }

    [Fact]
    public void UnaTerminalDumbNoAdmiteColores()
    {
        Assert.False(Consola.DebeUsarColor(salidaRedirigida: false, windows: false, Entorno(("TERM", "dumb"))));
    }

    [Fact]
    public void EnWindowsSoloHayColoresEnLasTerminalesQueAnuncianAnsi()
    {
        Assert.False(Consola.DebeUsarColor(salidaRedirigida: false, windows: true, SinVariables));
        Assert.True(Consola.DebeUsarColor(salidaRedirigida: false, windows: true, Entorno(("WT_SESSION", "abc"))));
        Assert.True(Consola.DebeUsarColor(salidaRedirigida: false, windows: true, Entorno(("TERM", "xterm-256color"))));
    }

    [Fact]
    public void ElPintadoYLaNegritaUsanLosCodigosDelTemaActivo()
    {
        using var color = new ColorFijado(Tema.Claro);

        Assert.Equal("\u001B[38;2;79;70;229mE\u001B[0m", Consola.Pintar("E", Consola.Codigo(Tema.Rol.Primario)));
        Assert.Equal("1;38;2;124;58;237", Consola.CodigoNegrita(Tema.Rol.Acento));
        Assert.True(Consola.Unicode);
    }

    [Fact]
    public void ElDegradadoDelMonogramaVaDelIndigoAlVioletaYSaltaLosEspacios()
    {
        using var color = new ColorFijado(Tema.Claro);

        string degradado = Consola.Gradiente("█ █");

        Assert.Equal(
            Consola.Pintar("█", Consola.Codigo(Tema.Rol.Primario)) + " "
            + Consola.Pintar("█", Consola.Codigo(Tema.Rol.Acento)),
            degradado);
    }

    [Fact]
    public void SinColorElTextoSeDibujaTalCualYLasMedidasIgnoranElAnsi()
    {
        using (new ColorFijado(null))
        {
            Assert.Equal("E", Consola.Pintar("E", Consola.Codigo(Tema.Rol.Primario)));
            Assert.Equal("█ █", Consola.Gradiente("█ █"));
            Assert.Equal("", Consola.Codigo(Tema.Rol.Primario));
            Assert.False(Consola.Unicode);
        }
    }

    [Fact]
    public void LasMedidasYElRecorteTrabajanSobreElTextoVisible()
    {
        using var color = new ColorFijado(Tema.Claro);

        string pintado = Consola.Pintar("█", Consola.Codigo(Tema.Rol.Primario));

        Assert.Equal("█", Consola.Plano(pintado));
        Assert.Equal(5, Consola.Plano(Consola.Ajustar(pintado, 5)).Length);
        Assert.Equal("    █", Consola.Plano(Consola.Ajustar(pintado, 5, derecha: true)));
        Assert.Equal("ab…", Consola.Ajustar("abcdef", 3));
    }

    [Fact]
    public void ElAjusteCompletaYRecortaAlAnchoExacto()
    {
        Assert.Equal("ab   ", Consola.Ajustar("ab", 5));
        Assert.Equal("   ab", Consola.Ajustar("ab", 5, derecha: true));
        Assert.Equal("abc", Consola.Ajustar("abc", 3));
        Assert.Equal("", Consola.Ajustar("abc", 0));
    }

    [Fact]
    public void ElAnchoUtilRespetaColumnasDentroDeLimitesRazonables()
    {
        using (new ColumnasFijadas(100))
        {
            Assert.Equal(98, Consola.Limite());
        }
        using (new ColumnasFijadas(20))
        {
            Assert.Equal(40, Consola.Limite());
        }
        using (new ColumnasFijadas(400))
        {
            Assert.Equal(120, Consola.Limite());
        }
    }

    /// <summary>Fija color y tema durante la prueba y los restaura al terminar.</summary>
    private sealed class ColorFijado : IDisposable
    {
        private readonly bool _color = Consola.Color;
        private readonly Tema _tema = Consola.Activo;

        public ColorFijado(Tema? tema)
        {
            Consola.Color = tema is not null;
            Consola.Activo = tema ?? _tema;
        }

        public void Dispose()
        {
            Consola.Color = _color;
            Consola.Activo = _tema;
        }
    }

    /// <summary>Fija el ancho de la terminal durante la prueba y lo restaura al terminar.</summary>
    private sealed class ColumnasFijadas : IDisposable
    {
        private readonly int? _columnas = Consola.Columnas;

        public ColumnasFijadas(int columnas) => Consola.Columnas = columnas;

        public void Dispose() => Consola.Columnas = _columnas;
    }
}
