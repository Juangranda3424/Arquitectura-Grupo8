using ec.edu.monster.dto;
using ec.edu.monster.modelo;
using ec.edu.monster.api;
using ec.edu.monster.api.contrato;
using Xunit;

namespace ec.edu.monster.pruebas;

public class AutenticacionMapeadorPruebas
{
    [Fact]
    public void UnLoginExitosoCopiaLaEnvolturaYLosDatosDelEmpleado()
    {
        var empleado = new Empleado("0001", "Romero", "Castillo", "Carlos Alberto",
            "Trujillo", "Calle 1", "cromero");

        RespuestaLogin respuesta = AutenticacionMapeador.ARespuestaLogin(Resultado.Exito(empleado));

        Assert.Equal("OK", respuesta.Estado);
        Assert.Equal("200", respuesta.Codigo);
        Assert.Equal(Resultado.MensajeExito, respuesta.Mensaje);
        Assert.Equal("0001", respuesta.CodigoEmpleado);
        Assert.Equal("Romero", respuesta.Paterno);
        Assert.Equal("Castillo", respuesta.Materno);
        Assert.Equal("Carlos Alberto", respuesta.Nombre);
        Assert.Equal("Trujillo", respuesta.Ciudad);
        Assert.Equal("Calle 1", respuesta.Direccion);
        Assert.Equal("cromero", respuesta.Usuario);
    }

    [Fact]
    public void UnaDireccionNulaQuedaSinValor()
    {
        var empleado = new Empleado("0012", "Perez", "Diaz", "Ana", "Lima", null, "aperez");

        RespuestaLogin respuesta = AutenticacionMapeador.ARespuestaLogin(Resultado.Exito(empleado));

        Assert.Equal("OK", respuesta.Estado);
        Assert.Null(respuesta.Direccion);
    }

    [Fact]
    public void UnErrorCopiaSoloLaEnvolturaYDejaLosCamposPropiosSinValor()
    {
        RespuestaLogin respuesta = AutenticacionMapeador.ARespuestaLogin(
            Resultado.Error<Empleado>("AUTH-001", "Usuario o clave incorrectos"));

        Assert.Equal("ERROR", respuesta.Estado);
        Assert.Equal("AUTH-001", respuesta.Codigo);
        Assert.Equal("Usuario o clave incorrectos", respuesta.Mensaje);
        Assert.Null(respuesta.CodigoEmpleado);
        Assert.Null(respuesta.Usuario);
    }
}
