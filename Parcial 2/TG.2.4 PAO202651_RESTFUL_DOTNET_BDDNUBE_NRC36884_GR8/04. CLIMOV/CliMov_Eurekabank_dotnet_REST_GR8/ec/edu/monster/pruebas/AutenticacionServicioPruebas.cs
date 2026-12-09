using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.modelo;
using ec.edu.monster.servicios;
using ec.edu.monster.api;
using Moq;
using Xunit;
using static ec.edu.monster.pruebas.RespuestasFalsas;

namespace ec.edu.monster.pruebas;

public class AutenticacionServicioPruebas
{
    private readonly Mock<IAutenticacionCliente> _cliente = new();
    private readonly Sesion _sesion = new();
    private readonly AutenticacionServicio _servicio;
    private readonly RespuestaLoginDto _loginOk = LoginOk();

    public AutenticacionServicioPruebas()
    {
        _servicio = new AutenticacionServicio(_cliente.Object, _sesion);
        _cliente.Setup(c => c.LoginAsync(It.IsAny<string>(), It.IsAny<string>())).ReturnsAsync(_loginOk);
    }

    [Fact]
    public async Task UnLoginCorrectoIniciaLaSesionConUsuarioClaveYDatosDelEmpleado()
    {
        RespuestaLoginDto respuesta = await _servicio.IniciarSesionAsync("cromero", "chicho");

        Assert.Same(_loginOk, respuesta);
        Assert.True(_sesion.EstaActiva);
        Assert.Equal("cromero", _sesion.Usuario);
        Assert.Equal("chicho", _sesion.Clave);
        Assert.Equal("0001", _sesion.CodigoEmpleado);
        Assert.Equal("Carlos Alberto", _sesion.Nombre);
        Assert.Equal("Romero", _sesion.Paterno);
        Assert.Equal("Castillo", _sesion.Materno);
    }

    [Fact]
    public async Task ElLoginRecortaElUsuarioYLaClaveAntesDeEnviarlos()
    {
        await _servicio.IniciarSesionAsync("  cromero ", " chicho  ");

        _cliente.Verify(c => c.LoginAsync("cromero", "chicho"), Times.Once);
        _cliente.VerifyNoOtherCalls();
        Assert.Equal("cromero", _sesion.Usuario);
        Assert.Equal("chicho", _sesion.Clave);
    }

    [Fact]
    public async Task UnValorNuloSeEnviaComoVacioSinFallar()
    {
        _cliente.Setup(c => c.LoginAsync("", "")).ReturnsAsync(
            Error(new RespuestaLoginDto(), "DATA-001", "El campo usuario es obligatorio"));

        await Assert.ThrowsAsync<ExcepcionServicio>(() => _servicio.IniciarSesionAsync(null, null));

        _cliente.Verify(c => c.LoginAsync("", ""), Times.Once);
    }

    [Fact]
    public async Task CredencialesInvalidasLanzanElCodigoYElMensajeDelServidorYNoIniciaSesion()
    {
        _cliente.Setup(c => c.LoginAsync("cromero", "mal")).ReturnsAsync(
            Error(new RespuestaLoginDto(), "AUTH-001", "Usuario o clave incorrectos"));

        ExcepcionServicio e = await Assert.ThrowsAsync<ExcepcionServicio>(
            () => _servicio.IniciarSesionAsync("cromero", "mal"));

        Assert.Equal("AUTH-001", e.Codigo);
        Assert.Equal("Usuario o clave incorrectos", e.Message);
        Assert.False(_sesion.EstaActiva);
        Assert.Null(_sesion.Clave);
    }

    [Fact]
    public async Task UnaRespuestaNulaEsIlegibleYNoIniciaSesion()
    {
        _cliente.Setup(c => c.LoginAsync(It.IsAny<string>(), It.IsAny<string>())).ReturnsAsync((RespuestaLoginDto?)null);

        ExcepcionServicio e = await Assert.ThrowsAsync<ExcepcionServicio>(
            () => _servicio.IniciarSesionAsync("cromero", "chicho"));

        Assert.Equal(ExcepcionServicio.Srv000, e.Codigo);
        Assert.True(e.RespuestaIlegible);
        Assert.False(_sesion.EstaActiva);
    }

    [Fact]
    public async Task UnFalloDeRedSePropagaTalCualYNoIniciaSesion()
    {
        _cliente.Setup(c => c.LoginAsync(It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new ExcepcionServicio(ExcepcionServicio.Red, ExcepcionServicio.MensajeRed));

        ExcepcionServicio e = await Assert.ThrowsAsync<ExcepcionServicio>(
            () => _servicio.IniciarSesionAsync("cromero", "chicho"));

        Assert.True(e.ServidorNoDisponible);
        Assert.Equal(ExcepcionServicio.MensajeRed, e.Message);
        Assert.False(_sesion.EstaActiva);
    }

    [Fact]
    public async Task CerrarSesionBorraTodosLosDatos()
    {
        await _servicio.IniciarSesionAsync("cromero", "chicho");

        _servicio.CerrarSesion();

        Assert.False(_sesion.EstaActiva);
        Assert.Null(_sesion.Usuario);
        Assert.Null(_sesion.Clave);
        Assert.Null(_sesion.CodigoEmpleado);
        Assert.Null(_sesion.Nombre);
    }

    [Fact]
    public async Task UnLoginFallidoNoBorraLaSesionYaIniciada()
    {
        await _servicio.IniciarSesionAsync("cromero", "chicho");
        _cliente.Setup(c => c.LoginAsync("otro", "mal")).ReturnsAsync(
            Error(new RespuestaLoginDto(), "AUTH-001", "Usuario o clave incorrectos"));

        await Assert.ThrowsAsync<ExcepcionServicio>(() => _servicio.IniciarSesionAsync("otro", "mal"));

        Assert.Equal("cromero", _sesion.Usuario);
    }
}
