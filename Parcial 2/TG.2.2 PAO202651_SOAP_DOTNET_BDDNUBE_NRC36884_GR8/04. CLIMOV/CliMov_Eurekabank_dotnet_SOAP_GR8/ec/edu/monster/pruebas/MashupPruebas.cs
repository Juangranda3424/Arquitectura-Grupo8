using ec.edu.monster.controlador;
using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.controlador;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;
using ec.edu.monster.mashup.ws;
using Moq;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Acceso y perfil del Mashup móvil, con el servicio SOAP simulado.</summary>
public class MashupPruebas
{
    private readonly Mock<IMashupCliente> _cliente = new();
    private readonly SesionMashup _sesion = new();

    private MashupServicio Servicio => new(_cliente.Object, _sesion);

    [Fact]
    public async Task El_acceso_abre_la_sesion_del_mashup()
    {
        _cliente.Setup(c => c.LoginAsync("monster", "monster9")).ReturnsAsync(new UsuarioMashup("4", "Mike", "CLIENTE"));
        bool entro = false;
        var controlador = new LoginMashupControlador(Servicio, () => entro = true, () => { })
        {
            Usuario = "monster",
            Clave = "monster9"
        };

        await controlador.IniciarSesionAsync();

        Assert.True(entro);
        Assert.True(_sesion.EstaActiva);
        Assert.False(_sesion.EsAdmin);
    }

    [Fact]
    public async Task Una_credencial_invalida_muestra_el_mensaje_del_servidor()
    {
        _cliente.Setup(c => c.LoginAsync("monster", "x"))
            .ThrowsAsync(MashupSimulado.Error("AUTH-001", "Credenciales incorrectas"));
        var controlador = new LoginMashupControlador(Servicio, () => { }, () => { })
        {
            Usuario = "monster",
            Clave = "x"
        };

        await controlador.IniciarSesionAsync();

        Assert.Equal("Credenciales incorrectas", controlador.Mensaje);
        Assert.False(_sesion.EstaActiva);
    }

    [Fact]
    public async Task Sin_usuario_no_se_llama_al_servidor()
    {
        var controlador = new LoginMashupControlador(Servicio, () => { }, () => { });

        await controlador.IniciarSesionAsync();

        _cliente.VerifyNoOtherCalls();
        Assert.Equal(EstadoZona.Error, controlador.Estado);
    }

    [Fact]
    public async Task El_perfil_sin_sesion_valida_avisa_para_volver_al_acceso()
    {
        bool caducada = false;
        var controlador = new PerfilMashupControlador(Servicio, () => caducada = true);

        await controlador.CargarAsync();

        Assert.True(caducada);
    }
}
