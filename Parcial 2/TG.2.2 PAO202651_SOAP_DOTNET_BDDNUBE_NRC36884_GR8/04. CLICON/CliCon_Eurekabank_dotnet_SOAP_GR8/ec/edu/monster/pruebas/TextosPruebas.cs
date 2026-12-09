using System.Globalization;
using ec.edu.monster.vista;
using Xunit;

namespace ec.edu.monster.pruebas;

public class TextosPruebas
{
    [Theory]
    [InlineData("7000.00", "$7,000.00")]
    [InlineData("50.5", "$50.50")]
    [InlineData("1234567.89", "$1,234,567.89")]
    [InlineData("0.99", "$0.99")]
    [InlineData(" 100 ", "$100.00")]
    public void MonedaAgregaElSimboloElSeparadorDeMilesYDosDecimales(string valor, string esperado)
    {
        Assert.Equal(esperado, Textos.Moneda(valor));
    }

    [Fact]
    public void UnTextoQueNoEsUnDecimalSeMuestraTalCual()
    {
        Assert.Equal("abc", Textos.Moneda("abc"));
        Assert.Equal("", Textos.Moneda(""));
        Assert.Null(Textos.Moneda(null));
    }

    [Fact]
    public void MonedaNoDependeDeLaConfiguracionRegionalDelEquipo()
    {
        CultureInfo original = CultureInfo.CurrentCulture;
        try
        {
            CultureInfo.CurrentCulture = new CultureInfo("es-EC"); // coma decimal
            Assert.Equal("$7,000.00", Textos.Moneda("7000.00"));
        }
        finally
        {
            CultureInfo.CurrentCulture = original;
        }
    }

    [Fact]
    public void ElSaludoLlevaElNombreYElPaternoEntreSignosDeExclamacion()
    {
        Assert.Equal("¡Hola de nuevo Carlos Alberto Romero!", Textos.Saludo("Carlos Alberto", "Romero"));
    }

    [Theory]
    [InlineData("Usuario", "El campo usuario es obligatorio")]
    [InlineData("Clave", "El campo clave es obligatorio")]
    [InlineData("Código de cuenta", "El campo código de cuenta es obligatorio")]
    [InlineData("Cuenta de origen", "El campo cuenta de origen es obligatorio")]
    [InlineData("Cuenta de destino", "El campo cuenta de destino es obligatorio")]
    [InlineData("Importe", "El campo importe es obligatorio")]
    public void ElCampoObligatorioLlevaLaEtiquetaEnMinuscula(string etiqueta, string esperado)
    {
        Assert.Equal(esperado, Textos.CampoObligatorio(etiqueta));
    }

    [Fact]
    public void LosTextosDeMovimientosSonLosDeLaEspecificacion()
    {
        Assert.Equal("Movimientos de la cuenta 00200001", Textos.MovimientosDe("00200001"));
        Assert.Equal("2 movimiento(s)", Textos.CantidadMovimientos(2));
    }

    [Fact]
    public void LaPortadaNoTieneRetornosDeCarroNiEspaciosFinalesYTieneContenido()
    {
        Assert.False(string.IsNullOrWhiteSpace(Textos.Portada));
        Assert.DoesNotContain('\r', Textos.Portada);
        foreach (string linea in Textos.Portada.Split('\n'))
        {
            Assert.Equal(linea.TrimEnd(), linea);
        }
        Assert.StartsWith(" _____", Textos.Portada);
    }

    [Fact]
    public void LaMarcaEsLaIdentidadCompartidaDelGrupoOcho()
    {
        Assert.Equal("EUREKABANK · GRUPO 8", Textos.MarcaCabecera);
        Assert.Equal("Grupo 8 · Arquitectura de Software", Textos.Subtitulo);
        Assert.Equal("Kevin Asmal · Josué Guallichico · Juan Granda", Textos.Integrantes);
    }

    [Fact]
    public void LaPortadaEnTextoPlanoLlevaLaIdentidadDelGrupoYSusIntegrantes()
    {
        Assert.EndsWith("  " + Textos.Integrantes + "\n  " + Textos.Cliente, Textos.PortadaConIdentidad);
        Assert.Contains("\n  " + Textos.MarcaCabecera + "\n  " + Textos.Subtitulo, Textos.PortadaConIdentidad);
        foreach (string linea in Textos.PortadaConIdentidad.Split('\n'))
        {
            Assert.Equal(linea.TrimEnd(), linea);
        }
    }
}
