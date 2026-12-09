using ec.edu.monster.modelo;
using Xunit;

namespace ec.edu.monster.pruebas;

public class SesionPruebas
{
    [Fact]
    public void UnaSesionNuevaNoEstaActiva()
    {
        var sesion = new Sesion();

        Assert.False(sesion.EstaActiva);
        Assert.Null(sesion.Usuario);
    }

    [Fact]
    public void IniciarGuardaTodosLosDatosYLaActiva()
    {
        var sesion = new Sesion();

        sesion.Iniciar("cromero", "chicho", "0001", "Carlos Alberto", "Romero", "Castillo");

        Assert.True(sesion.EstaActiva);
        Assert.Equal("cromero", sesion.Usuario);
        Assert.Equal("chicho", sesion.Clave);
        Assert.Equal("0001", sesion.CodigoEmpleado);
        Assert.Equal("Carlos Alberto", sesion.Nombre);
        Assert.Equal("Romero", sesion.Paterno);
        Assert.Equal("Castillo", sesion.Materno);
    }

    [Fact]
    public void LimpiarBorraTodosLosDatos()
    {
        var sesion = new Sesion();
        sesion.Iniciar("cromero", "chicho", "0001", "Carlos Alberto", "Romero", "Castillo");

        sesion.Limpiar();

        Assert.False(sesion.EstaActiva);
        Assert.Null(sesion.Usuario);
        Assert.Null(sesion.Clave);
        Assert.Null(sesion.CodigoEmpleado);
        Assert.Null(sesion.Nombre);
        Assert.Null(sesion.Paterno);
        Assert.Null(sesion.Materno);
    }
}
