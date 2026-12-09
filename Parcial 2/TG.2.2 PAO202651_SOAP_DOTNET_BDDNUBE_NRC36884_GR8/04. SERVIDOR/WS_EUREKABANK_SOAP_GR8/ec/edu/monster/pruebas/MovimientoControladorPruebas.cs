using ec.edu.monster.controlador;
using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.servicios;
using Moq;
using Xunit;

namespace ec.edu.monster.pruebas;

public class MovimientoControladorPruebas
{
    private readonly Mock<MovimientoServicio> _servicio = new(null!, null!, null!, null!);
    private readonly MovimientoControlador _controlador;

    public MovimientoControladorPruebas()
    {
        _controlador = new MovimientoControlador(_servicio.Object);
    }

    [Fact]
    public void ObtenerMovimientosDelegaConLosValoresRecortados()
    {
        var lista = new List<MovimientoDetalleRespuesta>
        {
            new("00100001", 8, new DateOnly(2026, 10, 26), "Deposito", "INGRESO", 100.00m,
                "Romero Carlos Alberto", null)
        };
        _servicio.Setup(s => s.ObtenerMovimientos("00100001", "cromero", "chicho")).Returns(lista);

        Resultado<List<MovimientoDetalleRespuesta>> resultado =
            _controlador.ObtenerMovimientos(" 00100001 ", " cromero ", " chicho ");

        Assert.Equal(EstadoResultado.OK, resultado.Estado);
        Assert.Same(lista, resultado.Datos);
    }

    [Fact]
    public void ObtenerMovimientosRechazaUnCodigoDeCuentaInvalidoSinLlamarAlServicio()
    {
        Resultado<List<MovimientoDetalleRespuesta>> resultado =
            _controlador.ObtenerMovimientos("123", "cromero", "chicho");

        Assert.Equal("DATA-001", resultado.Codigo);
        _servicio.VerifyNoOtherCalls();
    }

    [Fact]
    public void ObtenerMovimientosRechazaLasCredencialesVaciasSinLlamarAlServicio()
    {
        Assert.Equal("DATA-001", _controlador.ObtenerMovimientos("00100001", "", "chicho").Codigo);
        Assert.Equal("DATA-001", _controlador.ObtenerMovimientos("00100001", "cromero", "  ").Codigo);
        _servicio.VerifyNoOtherCalls();
    }

    [Fact]
    public void UnaCuentaInexistenteSeConvierteEnResultadoDeErrorSinDatos()
    {
        _servicio.Setup(s => s.ObtenerMovimientos("99999999", "cromero", "chicho"))
            .Throws(new ExcepcionMonster(CodigoError.CTA_001));

        Resultado<List<MovimientoDetalleRespuesta>> resultado =
            _controlador.ObtenerMovimientos("99999999", "cromero", "chicho");

        Assert.Equal("CTA-001", resultado.Codigo);
        Assert.Null(resultado.Datos);
    }
}
