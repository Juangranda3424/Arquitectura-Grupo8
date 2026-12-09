using ec.edu.monster.api;
using ec.edu.monster.excepciones;
using Xunit;

namespace ec.edu.monster.pruebas;

public class CodigoHttpPruebas
{
    [Theory]
    [InlineData("DATA-001", 400)]
    [InlineData("AUTH-001", 401)]
    [InlineData("CTA-001", 404)]
    [InlineData("CTA-002", 422)]
    [InlineData("CTA-004", 422)]
    [InlineData("CTA-005", 422)]
    [InlineData("CTA-006", 422)]
    [InlineData("CTA-007", 404)]
    [InlineData("ERR-404", 404)]
    [InlineData("ERR-405", 405)]
    [InlineData("ERR-415", 415)]
    [InlineData("ERR-500", 500)]
    public void CadaCodigoDelCatalogoSaleConElHttpDeSuCategoria(string codigo, int esperado)
    {
        Assert.Equal(esperado, CodigoHttp.DeRespuesta("ERROR", codigo));
    }

    [Fact]
    public void ElCatalogoCompletoTieneUnHttpDefinido()
    {
        foreach (CodigoError error in CodigoError.Todos)
        {
            Assert.Equal(CodigoHttp.DeCategoria(error.Categoria), CodigoHttp.DeRespuesta("ERROR", error.Codigo));
        }
    }

    [Fact]
    public void TodoExitoEs200()
    {
        Assert.Equal(200, CodigoHttp.DeRespuesta("OK", "200"));
    }

    [Fact]
    public void UnCodigoDesconocidoSaleComoErrorTecnico()
    {
        Assert.Equal(500, CodigoHttp.DeRespuesta("ERROR", "XXX-999"));
    }
}
