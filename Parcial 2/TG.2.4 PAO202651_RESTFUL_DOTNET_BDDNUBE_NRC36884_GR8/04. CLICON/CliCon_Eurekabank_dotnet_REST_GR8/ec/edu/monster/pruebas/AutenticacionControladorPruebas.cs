using ec.edu.monster.controlador;
using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.modelo;
using ec.edu.monster.servicios;
using ec.edu.monster.vista;
using Moq;
using Xunit;
using static ec.edu.monster.pruebas.RespuestasFalsas;

namespace ec.edu.monster.pruebas;

public class AutenticacionControladorPruebas
{
    private readonly Mock<AutenticacionVista> _vista = new();
    private readonly Mock<AutenticacionServicio> _servicio = new(null!, null!);
    private readonly AutenticacionControlador _controlador;

    public AutenticacionControladorPruebas()
    {
        _controlador = new AutenticacionControlador(_vista.Object, _servicio.Object);
        _vista.Setup(v => v.ElegirInicio()).Returns(0);
        _vista.Setup(v => v.PedirUsuario()).Returns("cromero");
        _vista.Setup(v => v.PedirClave()).Returns("chicho");
        _servicio.Setup(s => s.IniciarSesionAsync(It.IsAny<string>(), It.IsAny<string>())).ReturnsAsync(LoginOk());
    }

    [Fact]
    public async Task ConCredencialesCompletasIniciaSesion()
    {
        Resultado resultado = await _controlador.IniciarAsync();

        Assert.Equal(Resultado.SesionIniciada, resultado);
        _servicio.Verify(s => s.IniciarSesionAsync("cromero", "chicho"), Times.Once);
        _vista.Verify(v => v.Mostrar(Textos.IniciandoSesion), Times.Once);
    }

    [Fact]
    public async Task ElegirSalirTerminaSinPedirDatos()
    {
        _vista.Setup(v => v.ElegirInicio()).Returns(-1);

        Resultado resultado = await _controlador.IniciarAsync();

        Assert.Equal(Resultado.Salir, resultado);
        _vista.Verify(v => v.PedirUsuario(), Times.Never);
        _servicio.VerifyNoOtherCalls();
    }

    [Fact]
    public async Task SinUsuarioMuestraCampoObligatorioSinPausaYNoLlamaAlServicio()
    {
        _vista.Setup(v => v.PedirUsuario()).Returns("");

        Resultado resultado = await _controlador.IniciarAsync();

        Assert.Equal(Resultado.SesionNoIniciada, resultado);
        _vista.Verify(v => v.MostrarError("El campo usuario es obligatorio"), Times.Once);
        _vista.Verify(v => v.PedirClave(), Times.Never);
        _vista.Verify(v => v.Pausar(), Times.Never);
        _servicio.VerifyNoOtherCalls();
    }

    [Fact]
    public async Task SinClaveMuestraCampoObligatorioSinPausaYNoLlamaAlServicio()
    {
        _vista.Setup(v => v.PedirClave()).Returns("   ");

        Resultado resultado = await _controlador.IniciarAsync();

        Assert.Equal(Resultado.SesionNoIniciada, resultado);
        _vista.Verify(v => v.MostrarError("El campo clave es obligatorio"), Times.Once);
        _vista.Verify(v => v.Pausar(), Times.Never);
        _servicio.VerifyNoOtherCalls();
    }

    [Fact]
    public async Task UnErrorDelServidorSeMuestraTalCualSinPausaYVuelveAlInicio()
    {
        _servicio.Setup(s => s.IniciarSesionAsync("cromero", "chicho"))
            .ThrowsAsync(new ExcepcionServicio("AUTH-001", "Usuario o clave incorrectos"));

        Resultado resultado = await _controlador.IniciarAsync();

        Assert.Equal(Resultado.SesionNoIniciada, resultado);
        _vista.Verify(v => v.MostrarError("Usuario o clave incorrectos"), Times.Once);
        _vista.Verify(v => v.Pausar(), Times.Never);
    }

    [Fact]
    public async Task UnServidorNoDisponibleSeMuestraConSuMensajeGenerico()
    {
        _servicio.Setup(s => s.IniciarSesionAsync("cromero", "chicho"))
            .ThrowsAsync(new ExcepcionServicio(ExcepcionServicio.Red, ExcepcionServicio.MensajeRed));

        Resultado resultado = await _controlador.IniciarAsync();

        Assert.Equal(Resultado.SesionNoIniciada, resultado);
        _vista.Verify(v => v.MostrarError("Servidor no disponible, intente más tarde"), Times.Once);
    }

    [Fact]
    public async Task UnErrorInesperadoSeInformaConElMensajeGenerico()
    {
        _servicio.Setup(s => s.IniciarSesionAsync("cromero", "chicho")).ThrowsAsync(new InvalidOperationException("detalle interno"));

        Resultado resultado = await _controlador.IniciarAsync();

        Assert.Equal(Resultado.SesionNoIniciada, resultado);
        _vista.Verify(v => v.MostrarError(Textos.ErrorInesperado), Times.Once);
    }

    [Fact]
    public async Task ElCierreDeLaEntradaNoSeTrataComoErrorInesperado()
    {
        _vista.Setup(v => v.PedirUsuario()).Throws(new EndOfStreamException());

        await Assert.ThrowsAsync<EndOfStreamException>(() => _controlador.IniciarAsync());

        _vista.Verify(v => v.MostrarError(It.IsAny<string>()), Times.Never);
    }

    [Fact]
    public void CerrarSesionLimpiaLaSesionYMuestraSesionCerrada()
    {
        Resultado resultado = _controlador.CerrarSesion();

        Assert.Equal(Resultado.SesionCerrada, resultado);
        _servicio.Verify(s => s.CerrarSesion(), Times.Once);
        _vista.Verify(v => v.Mostrar("Sesión cerrada"), Times.Once);
    }

    [Fact]
    public void UnaSesionNoValidaLimpiaLaSesionYAvisaSinPausa()
    {
        Resultado resultado = _controlador.SesionNoValida();

        Assert.Equal(Resultado.SesionCerrada, resultado);
        _servicio.Verify(s => s.CerrarSesion(), Times.Once);
        _vista.Verify(v => v.MostrarError("Su sesión ya no es válida, inicie sesión nuevamente"), Times.Once);
        _vista.Verify(v => v.Pausar(), Times.Never);
    }

    [Fact]
    public void LaPortadaSeDelegaEnLaVista()
    {
        _controlador.MostrarPortada();

        _vista.Verify(v => v.MostrarPortada(), Times.Once);
    }
}
