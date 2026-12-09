using ec.edu.monster.controlador;
using ec.edu.monster.modelo;
using ec.edu.monster.vista;
using Moq;
using Xunit;

namespace ec.edu.monster.pruebas;

public class MenuControladorPruebas
{
    private readonly Mock<MenuVista> _vista = new();
    private readonly MenuControlador _controlador;

    public MenuControladorPruebas()
    {
        var sesion = new Sesion();
        sesion.Iniciar("cromero", "chicho", "0001", "Carlos Alberto", "Romero", "Castillo");
        _controlador = new MenuControlador(_vista.Object, sesion);
    }

    [Theory]
    [InlineData(0, OpcionMenu.Deposito)]
    [InlineData(1, OpcionMenu.Retiro)]
    [InlineData(2, OpcionMenu.Transferencia)]
    [InlineData(3, OpcionMenu.Movimientos)]
    [InlineData(-1, OpcionMenu.CerrarSesion)]
    public void CadaIndiceDeLaVistaSeTraduceASuOperacion(int indice, OpcionMenu esperada)
    {
        _vista.Setup(v => v.ElegirOperacion(It.IsAny<string>())).Returns(indice);

        Assert.Equal(esperada, _controlador.Elegir());
    }

    [Fact]
    public void LaVistaRecibeElSaludoConElNombreDeLaSesion()
    {
        _vista.Setup(v => v.ElegirOperacion(It.IsAny<string>())).Returns(-1);

        _controlador.Elegir();

        _vista.Verify(v => v.ElegirOperacion("¡Hola de nuevo Carlos Alberto Romero!"), Times.Once);
    }
}
