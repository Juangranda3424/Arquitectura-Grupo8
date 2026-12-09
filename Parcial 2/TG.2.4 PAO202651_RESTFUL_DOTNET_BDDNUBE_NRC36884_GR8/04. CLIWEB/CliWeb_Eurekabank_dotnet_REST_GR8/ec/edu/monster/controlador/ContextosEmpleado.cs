using ec.edu.monster.api;
using Microsoft.Extensions.Caching.Memory;

namespace ec.edu.monster.controlador;

/// <summary>
/// Almacén de los contextos de los empleados conectados (uno por sesión del servidor). La cookie de sesión de ASP.NET lleva
/// solo un identificador opaco; con él se busca el <see cref="ContextoEmpleado"/> en la memoria del servidor, donde expira si
/// el empleado deja de operar. Ni las credenciales ni los servicios viajan al navegador.
/// </summary>
public sealed class ContextosEmpleado(
    IMemoryCache cache, IAutenticacionCliente autenticacion, ITransaccionCliente transaccion, IReporteCliente reporte)
{
    /// <summary>Clave del identificador del contexto dentro de la sesión del servidor.</summary>
    public const string ClaveSesion = "contexto";

    /// <summary>Un empleado inactivo este tiempo pierde su contexto y debe iniciar sesión de nuevo.</summary>
    public static readonly TimeSpan TiempoInactividad = TimeSpan.FromMinutes(30);

    private readonly object _bloqueo = new();

    /// <summary>El contexto del empleado de esta sesión; se crea (sin sesión iniciada) la primera vez.</summary>
    public ContextoEmpleado Obtener(HttpContext http)
    {
        lock (_bloqueo)
        {
            string? id = http.Session.GetString(ClaveSesion);
            if (id is not null && cache.TryGetValue(Clave(id), out ContextoEmpleado? existente) && existente is not null)
            {
                return existente;
            }
            var contexto = new ContextoEmpleado(autenticacion, transaccion, reporte);
            Guardar(http, contexto);
            return contexto;
        }
    }

    /// <summary><c>true</c> si esta sesión tiene un empleado autenticado. No crea nada.</summary>
    public bool HayEmpleado(HttpContext http)
    {
        string? id = http.Session.GetString(ClaveSesion);
        return id is not null
            && cache.TryGetValue(Clave(id), out ContextoEmpleado? contexto)
            && contexto is { Sesion.EstaActiva: true };
    }

    /// <summary>
    /// Cambia el identificador del contexto tras autenticar, para que uno anterior (fijado por un tercero) no sirva: equivale
    /// a renovar el identificador de la sesión.
    /// </summary>
    public void Renovar(HttpContext http)
    {
        lock (_bloqueo)
        {
            string? id = http.Session.GetString(ClaveSesion);
            if (id is not null && cache.TryGetValue(Clave(id), out ContextoEmpleado? contexto) && contexto is not null)
            {
                cache.Remove(Clave(id));
                Guardar(http, contexto);
            }
        }
    }

    /// <summary>Descarta el contexto y los datos de la sesión del servidor (cerrar sesión, sesión no válida).</summary>
    public void Cerrar(HttpContext http)
    {
        lock (_bloqueo)
        {
            string? id = http.Session.GetString(ClaveSesion);
            if (id is not null)
            {
                cache.Remove(Clave(id));
            }
            http.Session.Clear();
        }
    }

    private void Guardar(HttpContext http, ContextoEmpleado contexto)
    {
        string id = Guid.NewGuid().ToString("N");
        cache.Set(Clave(id), contexto, new MemoryCacheEntryOptions { SlidingExpiration = TiempoInactividad });
        http.Session.SetString(ClaveSesion, id);
    }

    private static string Clave(string id) => "contexto:" + id;
}
