using ec.edu.monster.excepciones;
using Xunit;

namespace ec.edu.monster.pruebas;

public class ExcepcionMonsterPruebas
{
    [Fact]
    public void UsaElMensajePorDefectoDelCatalogo()
    {
        var e = new ExcepcionMonster(CodigoError.CTA_001);

        Assert.Equal(CodigoError.CTA_001.Mensaje, e.Message);
    }

    [Fact]
    public void ElMensajeEspecificoReemplazaAlPorDefecto()
    {
        var e = new ExcepcionMonster(CodigoError.DATA_001, "El campo importe es obligatorio");

        Assert.Equal("El campo importe es obligatorio", e.Message);
        Assert.Equal(CodigoError.DATA_001, e.Error);
    }

    [Fact]
    public void ExponeCodigoYCategoriaDelCatalogo()
    {
        var e = new ExcepcionMonster(CodigoError.CTA_004);

        Assert.Equal("CTA-004", e.Codigo);
        Assert.Equal(CodigoError.CategoriaError.OperacionInvalida, e.Categoria);
    }
}
