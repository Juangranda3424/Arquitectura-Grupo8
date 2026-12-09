using System.Collections.Concurrent;
using System.Security.Cryptography;
using ec.edu.monster.mashup.modelo;
using Microsoft.Extensions.Caching.Memory;

namespace ec.edu.monster.mashup.controlador;

/// <summary>Un usuario del Mashup conectado.</summary>
public sealed class ContextoMashup(SesionDto usuario, AccesoMashup acceso)
{
    private const int MaximoSolicitudes = 20;
    private readonly ConcurrentDictionary<Type, object> _avisos = new();
    private readonly List<(string Clave, string Token)> _solicitudes = [];

    public SesionDto Usuario { get; } = usuario;
    public AccesoMashup Acceso { get; } = acceso;

    /// <summary>Lo que la siguiente pantalla mostrará una sola vez (Post/Redirect/Get).</summary>
    public void GuardarAviso<T>(T aviso) where T : class => _avisos[typeof(T)] = aviso;

    public T? TomarAviso<T>() where T : class => _avisos.TryRemove(typeof(T), out object? aviso) ? (T)aviso : null;

    /// <summary>Clave de idempotencia de una pantalla de confirmación: reenviarla no cobra dos veces.</summary>
    public string EmitirSolicitud(string token)
    {
        lock (_solicitudes)
        {
            if (_solicitudes.Count >= MaximoSolicitudes)
            {
                _solicitudes.RemoveAt(0);
            }
            string clave = Guid.NewGuid().ToString();
            _solicitudes.Add((clave, token));
            return clave;
        }
    }

    public bool SolicitudValida(string? clave, string? token)
    {
        lock (_solicitudes)
        {
            return _solicitudes.Any(s => s.Clave == clave && s.Token == token);
        }
    }
}

/// <summary>
/// Sesiones del Mashup, con cookie propia e independiente de la sesión de la ventanilla: entrar o salir de una no
/// afecta a la otra. La cookie solo lleva un identificador al azar.
/// </summary>
public sealed class SesionesMashup(IMemoryCache cache)
{
    public const string Cookie = ".CliWeb.Mashup";
    public static readonly TimeSpan Inactividad = TimeSpan.FromMinutes(30);

    public ContextoMashup? Actual(HttpContext http) =>
        http.Request.Cookies[Cookie] is string id && cache.TryGetValue(Clave(id), out ContextoMashup? contexto)
            ? contexto
            : null;

    /// <summary>Abre la sesión con un identificador nuevo, lo que evita la fijación de sesión.</summary>
    public void Iniciar(HttpContext http, SesionDto usuario, AccesoMashup acceso)
    {
        Descartar(http);
        string id = Convert.ToHexString(RandomNumberGenerator.GetBytes(32));
        cache.Set(Clave(id), new ContextoMashup(usuario, acceso),
            new MemoryCacheEntryOptions { SlidingExpiration = Inactividad });
        http.Response.Cookies.Append(Cookie, id, new CookieOptions
        {
            HttpOnly = true,
            IsEssential = true,
            SameSite = SameSiteMode.Lax,
            Secure = http.Request.IsHttps
        });
    }

    public void Cerrar(HttpContext http)
    {
        Descartar(http);
        http.Response.Cookies.Delete(Cookie);
    }

    private void Descartar(HttpContext http)
    {
        if (http.Request.Cookies[Cookie] is string id)
        {
            cache.Remove(Clave(id));
        }
    }

    private static string Clave(string id) => "mashup:" + id;
}
