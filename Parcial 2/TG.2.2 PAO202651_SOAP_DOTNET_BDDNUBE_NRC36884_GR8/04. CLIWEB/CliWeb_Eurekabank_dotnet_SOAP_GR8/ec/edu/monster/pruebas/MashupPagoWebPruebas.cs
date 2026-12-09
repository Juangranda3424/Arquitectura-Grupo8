using System.Net;
using System.Text.RegularExpressions;
using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.modelo;
using Moq;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Pago QR, comercios y agencias del Mashup web, con el servidor SOAP simulado.</summary>
public class MashupPagoWebPruebas : IAsyncLifetime
{
    private const string Token = "a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0";
    private ServidorWeb _servidor = null!;
    private Navegador _navegador = null!;

    public async Task InitializeAsync()
    {
        _servidor = await ServidorWeb.IniciarAsync();
        _navegador = _servidor.NuevoNavegador();
        var mashup = _servidor.Clientes.Mashup;
        mashup.Setup(c => c.LoginAsync("monster", "monster9")).ReturnsAsync(new SesionDto("4", "Mike", "CLIENTE"));
        mashup.Setup(c => c.LoginAsync("admin", "Admin123*")).ReturnsAsync(new SesionDto("3", "Admin", "ADMIN"));
        mashup.Setup(c => c.IdentificarComercioAsync(It.IsAny<AccesoMashup>(), Token))
            .ReturnsAsync(new DatosComercioDto("Supermercado", "1799999999001", "Centro"));
        mashup.Setup(c => c.CuentasAsync(It.IsAny<AccesoMashup>()))
            .ReturnsAsync([new CuentaDto("7", "22000011111", "AHORROS", "1000.00", "USD", "ACTIVA")]);
        mashup.Setup(c => c.PagarAsync(It.IsAny<AccesoMashup>(), "7", Token, "5", It.IsAny<string>()))
            .ReturnsAsync(new ReferenciaDto("EB-123"));
        mashup.Setup(c => c.ComerciosAsync(It.IsAny<AccesoMashup>()))
            .ReturnsAsync([new ComercioDto("1", "Supermercado", "1799999999001", "99000000001", "ACTIVO", "1", Token)]);
        mashup.Setup(c => c.QrAsync(It.IsAny<AccesoMashup>(), "1"))
            .ReturnsAsync(new QrDto("1", "x", Convert.ToBase64String([1, 2, 3])));
        mashup.Setup(c => c.AgenciasAsync(It.IsAny<AccesoMashup>())).ReturnsAsync(
            [new AgenciaDto("1", "A1", "Centro", "Calle", "Quito", "Pichincha", null, null, null, "-0.1", "-78.4")]);
    }

    public async Task DisposeAsync() => await _servidor.DisposeAsync();

    private Task<HttpResponseMessage> Entrar(string usuario, string clave) =>
        _navegador.Enviar("/mashup/login", "/mashup/login", ("username", usuario), ("password", clave));

    private async Task<string> Pagina(string ruta) => await Navegador.Cuerpo(await _navegador.Get(ruta));

    [Fact]
    public async Task Confirmar_un_pago_usa_la_clave_emitida_y_lleva_al_comprobante()
    {
        await Entrar("monster", "monster9");
        string pantalla = "/mashup/pago/qr?token=" + Token;
        string clave = Regex.Match(await Pagina(pantalla), "name=\"clave\" value=\"([^\"]+)\"").Groups[1].Value;

        HttpResponseMessage r = await _navegador.Enviar(pantalla, "/mashup/pago/confirmar",
            ("idCuenta", "7"), ("token", Token), ("importe", "5"), ("clave", clave));

        Assert.Equal("/mashup/pago/comprobante?referencia=EB-123", Navegador.Destino(r));
        _servidor.Clientes.Mashup.Verify(c => c.PagarAsync(It.IsAny<AccesoMashup>(), "7", Token, "5", clave));
    }

    [Fact]
    public async Task Una_clave_que_no_se_emitio_no_paga()
    {
        await Entrar("monster", "monster9");

        await _navegador.Enviar("/mashup/pago/qr?token=" + Token, "/mashup/pago/confirmar",
            ("idCuenta", "7"), ("token", Token), ("importe", "5"), ("clave", "inventada"));

        Assert.Contains("La solicitud de pago", await Pagina("/mashup/pago/qr?token=" + Token));
        _servidor.Clientes.Mashup.Verify(c => c.PagarAsync(It.IsAny<AccesoMashup>(), It.IsAny<string>(),
            It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()), Times.Never);
    }

    [Fact]
    public async Task Un_codigo_ajeno_no_se_consulta()
    {
        await Entrar("monster", "monster9");

        Assert.Contains("no v", await Pagina("/mashup/pago/qr?token=hola"));
        _servidor.Clientes.Mashup.Verify(
            c => c.IdentificarComercioAsync(It.IsAny<AccesoMashup>(), It.IsAny<string>()), Times.Never);
    }

    [Fact]
    public async Task Un_comprobante_ajeno_responde_sin_permiso()
    {
        await Entrar("monster", "monster9");
        _servidor.Clientes.Mashup.Setup(c => c.ComprobanteAsync(It.IsAny<AccesoMashup>(), "EB-9"))
            .ThrowsAsync(new ExcepcionServicio("MSH-001", "x"));

        Assert.Equal(HttpStatusCode.Forbidden,
            (await _navegador.Get("/mashup/pago/comprobante?referencia=EB-9")).StatusCode);
    }

    [Fact]
    public async Task El_administrador_ve_los_comercios_y_la_imagen_del_qr()
    {
        await Entrar("admin", "Admin123*");

        Assert.Contains("Descargar imagen", await Pagina("/mashup/admin/comercios?qr=1"));
        HttpResponseMessage imagen = await _navegador.Get("/mashup/admin/qr/imagen?id=1");
        Assert.Equal("image/png", imagen.Content.Headers.ContentType?.MediaType);
        Assert.Equal(HttpStatusCode.Forbidden, (await _navegador.Get("/mashup/pago-qr")).StatusCode);
    }

    [Fact]
    public async Task Un_cliente_no_entra_a_los_comercios()
    {
        await Entrar("monster", "monster9");

        Assert.Equal(HttpStatusCode.Forbidden, (await _navegador.Get("/mashup/admin/comercios")).StatusCode);
    }

    [Fact]
    public async Task El_mapa_carga_sus_recursos_y_recibe_las_agencias_en_json()
    {
        await Entrar("monster", "monster9");

        string html = await Pagina("/mashup/agencias");
        Assert.Contains("leaflet@1.9.4", html);
        Assert.Contains("\"latitud\":\"-0.1\"", await Pagina("/mashup/api/agencias"));
        foreach (string recurso in new[] { "/mashup/js/mapa.js", "/mashup/js/pago-qr.js", "/mashup/css/mapa.css" })
        {
            Assert.Equal(HttpStatusCode.OK, (await _navegador.Get(recurso)).StatusCode);
        }
    }
}
