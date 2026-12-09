using System.Text.RegularExpressions;
using ec.edu.monster.excepciones;
using Xunit;

namespace ec.edu.monster.pruebas;

public class CodigoErrorPruebas
{
    [Fact]
    public void CadaEntradaTieneCodigoMensajeYCategoria()
    {
        foreach (CodigoError error in CodigoError.Todos)
        {
            Assert.True(Regex.IsMatch(error.Codigo, @"^[A-Z]{2,4}-\d{3}$"),
                "Código con formato inválido: " + error.Codigo);
            Assert.False(string.IsNullOrWhiteSpace(error.Mensaje), "Sin mensaje: " + error);
            Assert.True(Enum.IsDefined(error.Categoria), "Sin categoría: " + error);
        }
    }

    [Fact]
    public void LosCodigosNoSeRepiten()
    {
        var codigos = new HashSet<string>();
        foreach (CodigoError error in CodigoError.Todos)
        {
            Assert.True(codigos.Add(error.Codigo), "Código repetido: " + error.Codigo);
        }
    }

    [Fact]
    public void Err500EsTecnicoConMensajeGenerico()
    {
        Assert.Equal("ERR-500", CodigoError.ERR_500.Codigo);
        Assert.Equal("Error interno del servidor", CodigoError.ERR_500.Mensaje);
        Assert.Equal(CodigoError.CategoriaError.Tecnico, CodigoError.ERR_500.Categoria);
    }

    [Fact]
    public void Data001EsDeValidacion()
    {
        Assert.Equal("DATA-001", CodigoError.DATA_001.Codigo);
        Assert.Equal(CodigoError.CategoriaError.Validacion, CodigoError.DATA_001.Categoria);
    }

    [Theory]
    [InlineData("DATA-001", "Dato de entrada inválido", CodigoError.CategoriaError.Validacion)]
    [InlineData("AUTH-001", "Usuario o clave incorrectos", CodigoError.CategoriaError.NoAutorizado)]
    [InlineData("CTA-001", "La cuenta no existe", CodigoError.CategoriaError.NoEncontrado)]
    [InlineData("CTA-002", "La cuenta no está activa", CodigoError.CategoriaError.OperacionInvalida)]
    [InlineData("CTA-004", "Saldo insuficiente", CodigoError.CategoriaError.OperacionInvalida)]
    [InlineData("CTA-005", "No se puede transferir a la misma cuenta", CodigoError.CategoriaError.OperacionInvalida)]
    [InlineData("CTA-006", "Las cuentas deben ser de la misma moneda", CodigoError.CategoriaError.OperacionInvalida)]
    [InlineData("CTA-007", "La cuenta destino no existe", CodigoError.CategoriaError.NoEncontrado)]
    [InlineData("ERR-404", "Ruta no encontrada", CodigoError.CategoriaError.NoEncontrado)]
    [InlineData("ERR-405", "Método no permitido", CodigoError.CategoriaError.MetodoNoPermitido)]
    [InlineData("ERR-415", "Tipo de contenido no soportado", CodigoError.CategoriaError.TipoNoSoportado)]
    [InlineData("ERR-500", "Error interno del servidor", CodigoError.CategoriaError.Tecnico)]
    public void ElCatalogoCoincideConElDeLaReferencia(string codigo, string mensaje, CodigoError.CategoriaError categoria)
    {
        CodigoError error = Assert.Single(CodigoError.Todos, e => e.Codigo == codigo);

        Assert.Equal(mensaje, error.Mensaje);
        Assert.Equal(categoria, error.Categoria);
    }

    [Fact]
    public void ElCatalogoTieneDieciochoEntradas()
    {
        Assert.Equal(18, CodigoError.Todos.Count);
    }
}
