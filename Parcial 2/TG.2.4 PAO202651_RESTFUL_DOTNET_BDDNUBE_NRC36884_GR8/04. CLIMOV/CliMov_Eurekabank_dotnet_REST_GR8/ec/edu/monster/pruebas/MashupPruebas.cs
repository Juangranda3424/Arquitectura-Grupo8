using ec.edu.monster.controlador;
using ec.edu.monster.mashup.api;
using ec.edu.monster.mashup.controlador;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Acceso y perfil del Mashup móvil, con el transporte simulado.</summary>
public class MashupPruebas
{
    private const string Acceso =
        "{\"estado\":\"OK\",\"datos\":{\"clienteId\":\"4\",\"nombre\":\"Mike\",\"rol\":\"CLIENTE\"}}";

    private static MashupServicio Servicio(TransporteFalso transporte, SesionMashup sesion) =>
        new(new MashupClienteApi(transporte), sesion);

    [Fact]
    public async Task El_acceso_llama_a_la_capa_mashup_y_abre_su_sesion()
    {
        var transporte = new TransporteFalso(200, Acceso);
        var sesion = new SesionMashup();
        bool entro = false;
        var controlador = new LoginMashupControlador(Servicio(transporte, sesion), () => entro = true, () => { })
        {
            Usuario = "monster",
            Clave = "monster9"
        };

        await controlador.IniciarSesionAsync();

        Assert.Equal("mashup/auth/login", transporte.Ruta);
        Assert.True(entro);
        Assert.True(sesion.EstaActiva);
        Assert.False(sesion.EsAdmin);
    }

    [Fact]
    public async Task Una_credencial_invalida_muestra_el_mensaje_del_servidor()
    {
        var transporte = new TransporteFalso(401,
            "{\"estado\":\"ERROR\",\"codigo\":\"AUTH-001\",\"mensaje\":\"Credenciales incorrectas\"}");
        var sesion = new SesionMashup();
        var controlador = new LoginMashupControlador(Servicio(transporte, sesion), () => { }, () => { })
        {
            Usuario = "monster",
            Clave = "x"
        };

        await controlador.IniciarSesionAsync();

        Assert.Equal("Credenciales incorrectas", controlador.Mensaje);
        Assert.False(sesion.EstaActiva);
    }

    [Fact]
    public async Task Sin_usuario_no_se_llama_al_servidor()
    {
        var transporte = new TransporteFalso(200, Acceso);
        var controlador = new LoginMashupControlador(Servicio(transporte, new SesionMashup()), () => { }, () => { });

        await controlador.IniciarSesionAsync();

        Assert.Equal(0, transporte.Llamadas);
        Assert.Equal(EstadoZona.Error, controlador.Estado);
    }

    [Fact]
    public async Task El_perfil_sin_sesion_valida_avisa_para_volver_al_acceso()
    {
        bool caducada = false;
        var controlador = new PerfilMashupControlador(
            Servicio(new TransporteFalso(200, Acceso), new SesionMashup()), () => caducada = true);

        await controlador.CargarAsync();

        Assert.True(caducada);
    }
}
