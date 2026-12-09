using ec.edu.monster.controlador;
using ec.edu.monster.excepciones;
using ec.edu.monster.servicios;
using Moq;
using Xunit;
using static ec.edu.monster.pruebas.RespuestasFalsas;

namespace ec.edu.monster.pruebas;

public class AutenticacionControladorPruebas
{
    private readonly Mock<AutenticacionServicio> _servicio = new(null!, null!);
    private readonly AutenticacionControlador _controlador;
    private int _autenticados;
    private readonly List<string> _focos = [];

    public AutenticacionControladorPruebas()
    {
        _controlador = new AutenticacionControlador(_servicio.Object, () => _autenticados++);
        _controlador.FocoSolicitado += _focos.Add;
        _servicio.Setup(s => s.IniciarSesionAsync(It.IsAny<string>(), It.IsAny<string>())).ReturnsAsync(LoginOk());
    }

    [Fact]
    public async Task ConUsuarioVacioNoLlamaAlServidorMarcaElCampoYPideElFoco()
    {
        _controlador.Clave = "chicho";

        await _controlador.IniciarSesionAsync();

        Assert.Equal("El campo usuario es obligatorio", _controlador.Mensaje);
        Assert.Equal(EstadoZona.Error, _controlador.Estado);
        Assert.True(_controlador.UsuarioInvalido);
        Assert.False(_controlador.ClaveInvalida);
        Assert.Equal([AutenticacionControlador.CampoUsuario], _focos);
        _servicio.Verify(s => s.IniciarSesionAsync(It.IsAny<string>(), It.IsAny<string>()), Times.Never);
    }

    [Fact]
    public async Task ConAmbosVaciosSoloInformaElPrimeroEnElOrdenDeLaPantalla()
    {
        await _controlador.IniciarSesionAsync();

        Assert.Equal("El campo usuario es obligatorio", _controlador.Mensaje);
        Assert.False(_controlador.ClaveInvalida);
    }

    [Fact]
    public async Task ConClaveVaciaInformaLaClave()
    {
        _controlador.Usuario = "cromero";

        await _controlador.IniciarSesionAsync();

        Assert.Equal("El campo clave es obligatorio", _controlador.Mensaje);
        Assert.True(_controlador.ClaveInvalida);
        Assert.Equal([AutenticacionControlador.CampoClave], _focos);
    }

    [Fact]
    public async Task ElLoginCorrectoAvisaLimpiaLaClaveYDejaLaPantallaLibre()
    {
        _controlador.Usuario = "  cromero ";
        _controlador.Clave = "chicho";

        await _controlador.IniciarSesionAsync();

        Assert.Equal(1, _autenticados);
        Assert.Equal("", _controlador.Clave);
        Assert.Equal(EstadoZona.Ninguno, _controlador.Estado);
        Assert.False(_controlador.Ocupado);
        _servicio.Verify(s => s.IniciarSesionAsync("cromero", "chicho"), Times.Once);
    }

    [Fact]
    public async Task UnaCredencialInvalidaMuestraSuMensajeLimpiaLaClaveYConservaElUsuario()
    {
        _servicio.Setup(s => s.IniciarSesionAsync(It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new ExcepcionServicio("AUTH-001", "Credenciales inválidas"));
        _controlador.Usuario = "cromero";
        _controlador.Clave = "mala";

        await _controlador.IniciarSesionAsync();

        Assert.Equal("Credenciales inválidas", _controlador.Mensaje);
        Assert.Equal(EstadoZona.Error, _controlador.Estado);
        Assert.Equal("", _controlador.Clave);
        Assert.Equal("cromero", _controlador.Usuario);
        Assert.Equal(0, _autenticados);
        Assert.Equal([AutenticacionControlador.CampoUsuario], _focos);
    }

    [Fact]
    public async Task UnFalloDeRedMuestraElMensajeNuncaElCodigo()
    {
        _servicio.Setup(s => s.IniciarSesionAsync(It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new ExcepcionServicio(ExcepcionServicio.Red, ExcepcionServicio.MensajeRed));
        _controlador.Usuario = "cromero";
        _controlador.Clave = "chicho";

        await _controlador.IniciarSesionAsync();

        Assert.Equal(ExcepcionServicio.MensajeRed, _controlador.Mensaje);
    }

    [Fact]
    public async Task UnaExcepcionInesperadaMuestraElMensajeGenerico()
    {
        _servicio.Setup(s => s.IniciarSesionAsync(It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new InvalidOperationException("detalle interno"));
        _controlador.Usuario = "cromero";
        _controlador.Clave = "chicho";

        await _controlador.IniciarSesionAsync();

        Assert.Equal("Ocurrió un error inesperado, intente nuevamente", _controlador.Mensaje);
    }

    [Fact]
    public async Task MientrasEstaOcupadoUnaSegundaAccionSeIgnoraYSeMuestraElIndicador()
    {
        var pendiente = new TaskCompletionSource<dto.RespuestaLoginDto>();
        _servicio.Setup(s => s.IniciarSesionAsync(It.IsAny<string>(), It.IsAny<string>())).Returns(pendiente.Task);
        _controlador.Usuario = "cromero";
        _controlador.Clave = "chicho";

        Task primera = _controlador.IniciarSesionAsync();
        Assert.True(_controlador.Ocupado);
        Assert.Equal("Iniciando sesión…", _controlador.TextoOcupado);
        await _controlador.IniciarSesionAsync();

        pendiente.SetResult(LoginOk());
        await primera;

        _servicio.Verify(s => s.IniciarSesionAsync(It.IsAny<string>(), It.IsAny<string>()), Times.Once);
        Assert.Equal(1, _autenticados);
    }

    [Fact]
    public void AlMostrarLaPantallaQuedaLimpiaPeroConservaElUsuario()
    {
        _controlador.Usuario = "cromero";
        _controlador.Clave = "chicho";
        _controlador.MostrarError("antes");

        _controlador.AlMostrar();

        Assert.Equal("", _controlador.Clave);
        Assert.Equal("cromero", _controlador.Usuario);
        Assert.Equal(EstadoZona.Ninguno, _controlador.Estado);
        Assert.Null(_controlador.Mensaje);
    }
}
