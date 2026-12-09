using System.Net;
using System.Text.RegularExpressions;
using ec.edu.monster.dto;
using ec.edu.monster.api;
using ec.edu.monster.mashup.api;
using Microsoft.AspNetCore.Hosting.Server;
using Microsoft.AspNetCore.Hosting.Server.Features;
using Microsoft.Extensions.DependencyInjection.Extensions;
using Moq;
using Xunit;
using static ec.edu.monster.pruebas.RespuestasFalsas;

namespace ec.edu.monster.pruebas;

/// <summary>
/// La aplicación completa (rutas, filtros, sesión, vistas Razor y tag helpers) arrancada dentro de la prueba, en un puerto
/// libre de la máquina, con los clientes REST sustituidos por simulados: no hay servidor REST ni red externa. Cada
/// <see cref="NuevoNavegador"/> es un navegador distinto, con sus propias cookies (para probar a dos empleados a la vez).
/// </summary>
internal sealed class ServidorWeb : IAsyncDisposable
{
    private readonly WebApplication _aplicacion;

    private ServidorWeb(WebApplication aplicacion, Uri direccion, ClientesSimulados clientes)
    {
        _aplicacion = aplicacion;
        Direccion = direccion;
        Clientes = clientes;
    }

    public Uri Direccion { get; }

    public ClientesSimulados Clientes { get; }

    public static async Task<ServidorWeb> IniciarAsync()
    {
        var clientes = new ClientesSimulados();
        WebApplication aplicacion = Aplicacion.Construir(["--urls", "http://127.0.0.1:0", "--environment", "Development"], servicios =>
        {
            servicios.RemoveAll<IAutenticacionCliente>();
            servicios.RemoveAll<ITransaccionCliente>();
            servicios.RemoveAll<IReporteCliente>();
            servicios.AddSingleton(clientes.Autenticacion.Object);
            servicios.AddSingleton(clientes.Transaccion.Object);
            servicios.AddSingleton(clientes.Reporte.Object);
            servicios.RemoveAll<IMashupCliente>();
            servicios.AddSingleton(clientes.Mashup.Object);
        });
        await aplicacion.StartAsync();
        string direccion = aplicacion.Services.GetRequiredService<IServer>().Features.Get<IServerAddressesFeature>()!.Addresses.First();
        return new ServidorWeb(aplicacion, new Uri(direccion), clientes);
    }

    public Navegador NuevoNavegador() => new(Direccion);

    public async ValueTask DisposeAsync()
    {
        await _aplicacion.StopAsync();
        await _aplicacion.DisposeAsync();
    }
}

/// <summary>Los tres clientes REST simulados. El login acepta a dos empleados y rechaza cualquier otra credencial.</summary>
internal sealed class ClientesSimulados
{
    public const string UsuarioUno = "cromero";
    public const string ClaveUno = "chicho";
    public const string UsuarioDos = "jperez";
    public const string ClaveDos = "secreto2";

    public Mock<IAutenticacionCliente> Autenticacion { get; } = new();
    public Mock<ITransaccionCliente> Transaccion { get; } = new();
    public Mock<IReporteCliente> Reporte { get; } = new();
    public Mock<IMashupCliente> Mashup { get; } = new();

    public ClientesSimulados()
    {
        Autenticacion.Setup(c => c.LoginAsync(It.IsAny<string>(), It.IsAny<string>())).ReturnsAsync((string usuario, string clave) =>
            (usuario, clave) switch
            {
                (UsuarioUno, ClaveUno) => Empleado("0001", "Carlos Alberto", "Romero", "Castillo", usuario),
                (UsuarioDos, ClaveDos) => Empleado("0002", "Juan", "Pérez", "Soto", usuario),
                _ => Error(new RespuestaLoginDto(), "AUTH-001", "Credenciales inválidas")
            });
    }

    private static RespuestaLoginDto Empleado(string codigo, string nombre, string paterno, string materno, string usuario) =>
        Ok(new RespuestaLoginDto { CodigoEmpleado = codigo, Nombre = nombre, Paterno = paterno, Materno = materno, Usuario = usuario });
}

/// <summary>Un navegador: un cliente HTTP con sus cookies, que no sigue redirecciones (se comprueban una por una).</summary>
internal sealed class Navegador
{
    private static readonly Regex Token = new("<input[^>]*name=\"__RequestVerificationToken\"[^>]*value=\"([^\"]+)\"", RegexOptions.Compiled);

    private readonly HttpClient _http;

    public Navegador(Uri direccion)
    {
        Cookies = new CookieContainer();
        _http = new HttpClient(new HttpClientHandler { AllowAutoRedirect = false, UseCookies = true, CookieContainer = Cookies })
        {
            BaseAddress = direccion
        };
    }

    public CookieContainer Cookies { get; }

    public Uri Direccion => _http.BaseAddress!;

    public Task<HttpResponseMessage> Get(string ruta) => _http.GetAsync(ruta);

    /// <summary>POST de un formulario con el token anti-falsificación que entregó la página <paramref name="paginaDelToken"/>.</summary>
    public async Task<HttpResponseMessage> Enviar(string paginaDelToken, string ruta, params (string Nombre, string Valor)[] campos)
    {
        string html = await (await Get(paginaDelToken)).Content.ReadAsStringAsync();
        System.Text.RegularExpressions.Match token = Token.Match(html);
        Assert.True(token.Success, $"La página {paginaDelToken} no trae el token anti-falsificación");
        return await PostConToken(ruta, token.Groups[1].Value, campos);
    }

    public Task<HttpResponseMessage> PostSinToken(string ruta, params (string Nombre, string Valor)[] campos) =>
        _http.PostAsync(ruta, new FormUrlEncodedContent(campos.Select(c => KeyValuePair.Create(c.Nombre, c.Valor))));

    private Task<HttpResponseMessage> PostConToken(string ruta, string token, (string Nombre, string Valor)[] campos) =>
        _http.PostAsync(ruta, new FormUrlEncodedContent(
            campos.Select(c => KeyValuePair.Create(c.Nombre, c.Valor)).Append(KeyValuePair.Create("__RequestVerificationToken", token))));

    /// <summary>Inicia sesión como lo haría el empleado desde el formulario.</summary>
    public async Task<HttpResponseMessage> IniciarSesion(string usuario, string clave) =>
        await Enviar("/login", "/login", ("usuario", usuario), ("clave", clave));

    public static async Task<string> Cuerpo(HttpResponseMessage respuesta) => await respuesta.Content.ReadAsStringAsync();

    public static string? Destino(HttpResponseMessage respuesta) => respuesta.Headers.Location?.ToString();
}
