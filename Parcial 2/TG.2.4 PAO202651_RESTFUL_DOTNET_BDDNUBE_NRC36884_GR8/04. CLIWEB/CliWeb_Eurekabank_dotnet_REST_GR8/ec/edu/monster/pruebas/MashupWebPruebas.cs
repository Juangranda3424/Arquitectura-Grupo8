using System.Net;
using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.modelo;
using Moq;
using Xunit;
using static ec.edu.monster.pruebas.ClientesSimulados;

namespace ec.edu.monster.pruebas;

/// <summary>Mashup web de punta a punta, con el servidor REST simulado.</summary>
public class MashupWebPruebas : IAsyncLifetime
{
    private ServidorWeb _servidor = null!;
    private Navegador _navegador = null!;

    public async Task InitializeAsync()
    {
        _servidor = await ServidorWeb.IniciarAsync();
        _navegador = _servidor.NuevoNavegador();
        var mashup = _servidor.Clientes.Mashup;
        mashup.Setup(c => c.LoginAsync("monster", "monster9")).ReturnsAsync(new SesionDto("4", "Mike Monster", "CLIENTE"));
        mashup.Setup(c => c.LoginAsync("admin", "Admin123*")).ReturnsAsync(new SesionDto("3", "Admin", "ADMIN"));
        mashup.Setup(c => c.LoginAsync("monster", "mala"))
            .ThrowsAsync(new ExcepcionServicio("AUTH-001", "Usuario o contraseña incorrectos"));
        mashup.Setup(c => c.CuentasAsync(It.IsAny<AccesoMashup>()))
            .ReturnsAsync([new CuentaDto("7", "22000011111", "AHORROS", "1000.00", "USD", "ACTIVA")]);
        mashup.Setup(c => c.MovimientosAsync(It.IsAny<AccesoMashup>(), "7")).ReturnsAsync([]);
        mashup.Setup(c => c.DepositarAsync(It.IsAny<AccesoMashup>(), "7", "50"))
            .ReturnsAsync(new OperacionDto("DEPOSITO", "50.00", "1000.00", "1050.00", "22000011111", "USD"));
    }

    public async Task DisposeAsync() => await _servidor.DisposeAsync();

    private Task<HttpResponseMessage> Entrar(string usuario, string clave) =>
        _navegador.Enviar("/mashup/login", "/mashup/login", ("username", usuario), ("password", clave));

    private async Task<string> Pagina(string ruta) => await Navegador.Cuerpo(await _navegador.Get(ruta));

    [Fact]
    public async Task Sin_sesion_se_vuelve_al_login_del_mashup()
    {
        HttpResponseMessage r = await _navegador.Get("/mashup/cuentas");

        Assert.Equal("/mashup/login", Navegador.Destino(r));
    }

    [Fact]
    public async Task Los_dos_accesos_se_enlazan_entre_si()
    {
        Assert.Contains("href=\"/mashup/login\"", await Pagina("/login"));
        Assert.Contains("href=\"/login\">SOA</a>", await Pagina("/mashup/login"));
    }

    [Fact]
    public async Task Una_clave_mala_muestra_el_mensaje_y_no_devuelve_la_clave()
    {
        string html = await Navegador.Cuerpo(await Entrar("monster", "mala"));

        Assert.Contains("Usuario o contraseña incorrectos", html);
        Assert.DoesNotContain("value=\"mala\"", html);
    }

    [Fact]
    public async Task Un_deposito_muestra_su_resultado_una_sola_vez()
    {
        await Entrar("monster", "monster9");

        HttpResponseMessage r = await _navegador.Enviar("/mashup/movimientos", "/mashup/movimientos",
            ("idCuenta", "7"), ("tipo", "DEPOSITO"), ("valor", "50"));

        Assert.Equal("/mashup/movimientos?cuenta=7", Navegador.Destino(r));
        Assert.Contains("1,000.00 → 1,050.00", await Pagina("/mashup/movimientos?cuenta=7"));
        Assert.DoesNotContain("1,050.00", await Pagina("/mashup/movimientos?cuenta=7"));
    }

    [Fact]
    public async Task El_administrador_no_entra_a_las_cuentas()
    {
        await Entrar("admin", "Admin123*");

        HttpResponseMessage r = await _navegador.Get("/mashup/cuentas");

        Assert.Equal(HttpStatusCode.Forbidden, r.StatusCode);
        Assert.DoesNotContain("Mis cuentas", await Pagina("/mashup/dashboard"));
    }

    [Fact]
    public async Task Una_credencial_que_deja_de_valer_cierra_la_sesion()
    {
        await Entrar("monster", "monster9");
        _servidor.Clientes.Mashup.Setup(c => c.PerfilAsync(It.IsAny<AccesoMashup>()))
            .ThrowsAsync(new ExcepcionServicio("AUTH-001", "x"));

        HttpResponseMessage r = await _navegador.Get("/mashup/perfil");

        Assert.Equal("/mashup/login?invalida=1", Navegador.Destino(r));
        Assert.Equal("/mashup/login", Navegador.Destino(await _navegador.Get("/mashup/dashboard")));
    }

    [Fact]
    public async Task Las_sesiones_de_ventanilla_y_mashup_son_independientes()
    {
        await _navegador.IniciarSesion(UsuarioUno, ClaveUno);
        await Entrar("monster", "monster9");

        await _navegador.Enviar("/menu", "/logout");

        Assert.Equal(HttpStatusCode.OK, (await _navegador.Get("/mashup/dashboard")).StatusCode);
        await _navegador.IniciarSesion(UsuarioUno, ClaveUno);
        await _navegador.Enviar("/mashup/dashboard", "/mashup/logout");
        Assert.Equal(HttpStatusCode.OK, (await _navegador.Get("/menu")).StatusCode);
    }
}
