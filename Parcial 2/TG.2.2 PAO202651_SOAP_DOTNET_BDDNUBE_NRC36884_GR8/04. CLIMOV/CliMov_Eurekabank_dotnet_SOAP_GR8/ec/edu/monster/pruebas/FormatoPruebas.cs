using ec.edu.monster.vista;
using Xunit;

namespace ec.edu.monster.pruebas;

public class FormatoPruebas
{
    [Theory]
    [InlineData("1250.5", "$1,250.50")]
    [InlineData("7000.00", "$7,000.00")]
    [InlineData("-5", "-$5.00")]
    [InlineData("", "")]
    [InlineData(null, "")]
    [InlineData("abc", "abc")]
    public void MonedaAgregaSimboloMilesYDosDecimales(string? entrada, string esperado) =>
        Assert.Equal(esperado, Formato.Moneda(entrada));

    [Theory]
    [InlineData("250", true, "+$250.00")]
    [InlineData("250", false, "-$250.00")]
    [InlineData("", true, "")]
    public void MonedaConSignoMarcaSumaOResta(string entrada, bool suma, string esperado) =>
        Assert.Equal(esperado, Formato.MonedaConSigno(entrada, suma));

    [Theory]
    [InlineData("2026-10-26", "26/10/2026")]
    [InlineData("26/10/2026", "26/10/2026")]
    [InlineData(null, "")]
    public void FechaPasaDeIsoADiaMesAnio(string? entrada, string esperado) =>
        Assert.Equal(esperado, Formato.Fecha(entrada));

    [Theory]
    [InlineData("INGRESO", "Ingreso")]
    [InlineData("salida", "Salida")]
    [InlineData("OTRA", "OTRA")]
    [InlineData(null, "")]
    public void AccionSeMuestraEnTexto(string? entrada, string esperado) =>
        Assert.Equal(esperado, Formato.Accion(entrada));
}
