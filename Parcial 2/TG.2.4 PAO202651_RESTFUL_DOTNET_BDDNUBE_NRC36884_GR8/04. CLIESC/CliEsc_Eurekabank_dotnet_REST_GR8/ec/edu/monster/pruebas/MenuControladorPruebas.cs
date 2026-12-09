using ec.edu.monster.controlador;
using ec.edu.monster.modelo;
using ec.edu.monster.servicios;
using Moq;
using Xunit;

namespace ec.edu.monster.pruebas;

public class MenuControladorPruebas
{
    private readonly Sesion _sesion = new();
    private readonly Mock<AutenticacionServicio> _autenticacion = new(null!, null!);
    private readonly List<Operacion> _elegidas = [];
    private int _cierres;
    private readonly MenuControlador _controlador;

    public MenuControladorPruebas()
    {
        _controlador = new MenuControlador(_sesion, _autenticacion.Object, _elegidas.Add, () => _cierres++);
    }

    [Fact]
    public void AlMostrarSaludaAlEmpleadoDeLaSesion()
    {
        _sesion.Iniciar("cromero", "chicho", "0001", "Carlos Alberto", "Romero", "Castillo");

        _controlador.AlMostrar();

        Assert.Equal("¡Hola de nuevo Carlos Alberto Romero!", _controlador.Saludo);
    }

    [Theory]
    [InlineData(Operacion.Deposito)]
    [InlineData(Operacion.Retiro)]
    [InlineData(Operacion.Transferencia)]
    [InlineData(Operacion.Movimientos)]
    public void ElegirUnaOperacionAvisaCualFue(Operacion operacion)
    {
        _controlador.ElegirCommand.Execute(operacion);

        Assert.Equal([operacion], _elegidas);
    }

    [Fact]
    public void CerrarSesionLimpiaLaSesionYAvisa()
    {
        _controlador.CerrarSesionCommand.Execute(null);

        _autenticacion.Verify(a => a.CerrarSesion(), Times.Once);
        Assert.Equal(1, _cierres);
    }
}
