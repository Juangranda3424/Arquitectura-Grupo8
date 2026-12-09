using System.Data.Common;
using ec.edu.monster.db;
using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.modelo;
using ec.edu.monster.servicios;
using Moq;
using Xunit;

namespace ec.edu.monster.pruebas;

public class MovimientoServicioPruebas
{
    private static readonly Cuenta Cuenta = new("00100001", "01", 6900.00m, "ACTIVO", 7);

    private readonly Mock<AccesoDB> _accesoDB = new();
    private readonly Mock<AutenticacionServicio> _autenticacionServicio = new(null!, null!);
    private readonly Mock<ICuentaRepositorio> _cuentaRepositorio = new();
    private readonly Mock<IMovimientoRepositorio> _movimientoRepositorio = new();
    private readonly ConexionFalsa _conexion = new();
    private readonly MovimientoServicio _servicio;

    private DbTransaction Tx => _conexion.Transaccion;

    public MovimientoServicioPruebas()
    {
        _servicio = new MovimientoServicio(_accesoDB.Object, _autenticacionServicio.Object,
            _cuentaRepositorio.Object, _movimientoRepositorio.Object);
        _accesoDB.Setup(a => a.ObtenerConexion()).Returns(_conexion);
    }

    [Fact]
    public void AutenticaVerificaLaCuentaYDevuelveLosMovimientos()
    {
        var lista = new List<MovimientoDetalleRespuesta>();
        _cuentaRepositorio.Setup(c => c.BuscarPorCodigo(Tx, "00100001")).Returns(Cuenta);
        _movimientoRepositorio.Setup(m => m.ListarDetallePorCuenta(Tx, "00100001")).Returns(lista);

        List<MovimientoDetalleRespuesta> resultado = _servicio.ObtenerMovimientos("00100001", "cromero", "chicho");

        Assert.Same(lista, resultado);
        _autenticacionServicio.Verify(a => a.Autenticar(Tx, "cromero", "chicho"), Times.Once);
        Assert.Equal(1, _conexion.Transaccion.Confirmaciones);
        Assert.True(_conexion.Cerrada);
    }

    [Fact]
    public void UnaCuentaInexistenteLanzaCta001YNoConsultaMovimientos()
    {
        ExcepcionMonster e = Assert.Throws<ExcepcionMonster>(
            () => _servicio.ObtenerMovimientos("99999999", "cromero", "chicho"));

        Assert.Equal(CodigoError.CTA_001, e.Error);
        _movimientoRepositorio.Verify(m => m.ListarDetallePorCuenta(It.IsAny<DbTransaction>(), It.IsAny<string>()), Times.Never);
        Assert.Equal(1, _conexion.Transaccion.Reversiones);
        Assert.True(_conexion.Cerrada);
    }

    [Fact]
    public void ConCredencialesInvalidasNoSeConsultaNada()
    {
        _autenticacionServicio.Setup(a => a.Autenticar(Tx, "cromero", "mal"))
            .Throws(new ExcepcionMonster(CodigoError.AUTH_001));

        ExcepcionMonster e = Assert.Throws<ExcepcionMonster>(
            () => _servicio.ObtenerMovimientos("00100001", "cromero", "mal"));

        Assert.Equal(CodigoError.AUTH_001, e.Error);
        _cuentaRepositorio.Verify(c => c.BuscarPorCodigo(It.IsAny<DbTransaction>(), It.IsAny<string>()), Times.Never);
        Assert.True(_conexion.Cerrada);
    }
}
