using System.Data.Common;
using ec.edu.monster.db;
using ec.edu.monster.excepciones;
using ec.edu.monster.modelo;
using ec.edu.monster.servicios;
using Moq;
using Xunit;

namespace ec.edu.monster.pruebas;

public class AutenticacionServicioPruebas
{
    private static readonly Empleado Empleado = new("0001", "Romero", "Castillo",
        "Carlos Alberto", "Trujillo", "Calle 1", "cromero");

    private readonly Mock<AccesoDB> _accesoDB = new();
    private readonly Mock<IEmpleadoRepositorio> _empleadoRepositorio = new();
    private readonly ConexionFalsa _conexion = new();
    private readonly AutenticacionServicio _servicio;

    public AutenticacionServicioPruebas()
    {
        _servicio = new AutenticacionServicio(_accesoDB.Object, _empleadoRepositorio.Object);
        _accesoDB.Setup(a => a.ObtenerConexion()).Returns(_conexion);
    }

    [Fact]
    public void LoginConCredencialesValidasDevuelveElEmpleadoConfirmaYCierraLaConexion()
    {
        _empleadoRepositorio.Setup(r => r.BuscarPorCredenciales(_conexion.Transaccion, "cromero", "chicho"))
            .Returns(Empleado);

        Empleado empleado = _servicio.Login("cromero", "chicho");

        Assert.Equal(Empleado, empleado);
        Assert.Equal(1, _conexion.Transaccion.Confirmaciones);
        Assert.True(_conexion.Cerrada);
    }

    [Fact]
    public void LoginConCredencialesInvalidasLanzaAuth001RevierteYCierraLaConexion()
    {
        _empleadoRepositorio.Setup(r => r.BuscarPorCredenciales(_conexion.Transaccion, "cromero", "mal"))
            .Returns((Empleado?)null);

        ExcepcionMonster e = Assert.Throws<ExcepcionMonster>(() => _servicio.Login("cromero", "mal"));

        Assert.Equal(CodigoError.AUTH_001, e.Error);
        Assert.Equal(1, _conexion.Transaccion.Reversiones);
        Assert.Equal(0, _conexion.Transaccion.Confirmaciones);
        Assert.True(_conexion.Cerrada);
    }

    [Fact]
    public void AutenticarUsaLaTransaccionRecibidaSinAbrirOtraConexion()
    {
        DbTransaction transaccion = _conexion.Transaccion;
        _empleadoRepositorio.Setup(r => r.BuscarPorCredenciales(transaccion, "cromero", "chicho"))
            .Returns(Empleado);

        Empleado empleado = _servicio.Autenticar(transaccion, "cromero", "chicho");

        Assert.Equal(Empleado, empleado);
        _accesoDB.Verify(a => a.ObtenerConexion(), Times.Never);
    }

    [Fact]
    public void AutenticarConCredencialesInvalidasLanzaAuth001()
    {
        _empleadoRepositorio.Setup(r => r.BuscarPorCredenciales(_conexion.Transaccion, "x", "y"))
            .Returns((Empleado?)null);

        ExcepcionMonster e = Assert.Throws<ExcepcionMonster>(
            () => _servicio.Autenticar(_conexion.Transaccion, "x", "y"));

        Assert.Equal(CodigoError.AUTH_001, e.Error);
    }
}
