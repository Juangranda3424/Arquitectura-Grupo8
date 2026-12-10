using System.ServiceModel;

namespace ec.edu.monster.ws;

/// <summary>
/// Configuración del transporte de los proxies generados: URL completa de cada servicio, binding y tiempos límite.
/// No usa la URL que trae cada <c>Reference.cs</c> (convención CONVENCION_SOAP.md):
/// <list type="bullet">
/// <item>R9: cada servicio recibe su URL COMPLETA por configuración y no se asume su forma ni que cuelguen de una misma base.</item>
/// <item>R10: el cliente no depende del nombre del puerto ni del binding del WSDL (CoreWCF los nombra distinto que Metro).</item>
/// </list>
/// </summary>
public static class ConfiguracionServicio
{
    /// <summary>
    /// URLs completas por defecto de los servicios: el servidor .NET local (perfil http).
    /// Se pueden cambiar sin recompilar: editando <c>Servidor:Url</c> en <c>appsettings.json</c> (todos los servicios) o,
    /// con prioridad, con la variable de entorno <c>WS_URL_&lt;SERVICIO&gt;</c>
    /// (<c>AUTENTICACION</c>, <c>TRANSACCION</c>, <c>REPORTE</c> o <c>MASHUP</c>).
    /// </summary>
    public const string UrlAutenticacionPorDefecto = "http://localhost:5267/ServicioAutenticacion";
    public const string UrlTransaccionPorDefecto = "http://localhost:5267/ServicioTransaccion";
    public const string UrlReportePorDefecto = "http://localhost:5267/ServicioReporte";
    public const string UrlMashupPorDefecto = "http://localhost:5267/ServicioMashup";

    /// <summary>Tiempo límite de apertura, envío, recepción y cierre.</summary>
    public static readonly TimeSpan TiempoLimite = TimeSpan.FromSeconds(10);

    public static string UrlAutenticacion() => UrlConfigurada("autenticacion", UrlAutenticacionPorDefecto);

    public static string UrlTransaccion() => UrlConfigurada("transaccion", UrlTransaccionPorDefecto);

    public static string UrlReporte() => UrlConfigurada("reporte", UrlReportePorDefecto);

    public static string UrlMashup() => UrlConfigurada("mashup", UrlMashupPorDefecto);

    /// <summary>Nombre del archivo de configuración editable, junto al ejecutable (versionado en el repositorio).</summary>
    public const string ArchivoConfiguracion = "appsettings.json";

    /// <summary>
    /// Orden de búsqueda: variable de entorno <c>WS_URL_&lt;SERVICIO&gt;</c> &gt; clave <c>Servidor:Url</c> de
    /// <c>appsettings.json</c> (URL base; a ella se añade la ruta de cada servicio) &gt; URL por defecto del código.
    /// Para apuntar a otro servidor basta con editar <c>Servidor:Url</c> (sin recompilar).
    /// </summary>
    public static string UrlConfigurada(string servicio, string urlPorDefecto) =>
        UrlConfigurada(servicio, urlPorDefecto, Environment.GetEnvironmentVariable, LeerArchivo());

    /// <summary>Igual, con el origen de las variables y el texto del archivo inyectados (las pruebas no tocan el entorno ni el disco reales).</summary>
    internal static string UrlConfigurada(string servicio, string urlPorDefecto, Func<string, string?> variable, string? textoArchivo)
    {
        string? url = variable("WS_URL_" + servicio.ToUpperInvariant());
        if (string.IsNullOrWhiteSpace(url))
        {
            string? urlBase = UrlBaseDelArchivo(textoArchivo);
            url = urlBase is null ? urlPorDefecto : UnirRuta(urlBase, urlPorDefecto);
        }
        return NormalizarUrl(url);
    }

    /// <summary>Valor <c>Servidor:Url</c> del JSON indicado, o <c>null</c> si falta, está en blanco o el JSON no es válido.</summary>
    internal static string? UrlBaseDelArchivo(string? textoJson)
    {
        if (string.IsNullOrWhiteSpace(textoJson))
        {
            return null;
        }
        try
        {
            var opciones = new System.Text.Json.JsonDocumentOptions
            {
                CommentHandling = System.Text.Json.JsonCommentHandling.Skip,
                AllowTrailingCommas = true
            };
            using var documento = System.Text.Json.JsonDocument.Parse(textoJson, opciones);
            if (documento.RootElement.ValueKind == System.Text.Json.JsonValueKind.Object
                && documento.RootElement.TryGetProperty("Servidor", out var servidor)
                && servidor.ValueKind == System.Text.Json.JsonValueKind.Object
                && servidor.TryGetProperty("Url", out var url)
                && url.ValueKind == System.Text.Json.JsonValueKind.String)
            {
                string valor = url.GetString()!.Trim().TrimEnd('/');
                return valor.Length == 0 ? null : valor;
            }
        }
        catch (System.Text.Json.JsonException)
        {
        }
        return null;
    }

    /// <summary>URL base + último segmento (la ruta del servicio) de la URL por defecto.</summary>
    internal static string UnirRuta(string urlBase, string urlPorDefecto)
    {
        string recortada = urlPorDefecto.Trim().TrimEnd('/');
        return urlBase.TrimEnd('/') + recortada[recortada.LastIndexOf('/')..];
    }

    private static string? LeerArchivo()
    {
        try
        {
            string ruta = Path.Combine(AppContext.BaseDirectory, ArchivoConfiguracion);
            return File.Exists(ruta) ? File.ReadAllText(ruta) : null;
        }
        catch (IOException)
        {
            return null;
        }
        catch (UnauthorizedAccessException)
        {
            return null;
        }
    }

    /// <summary>Igual que la anterior, con el origen de las variables inyectado (las pruebas no tocan el entorno real).</summary>
    internal static string UrlConfigurada(string servicio, string urlPorDefecto, Func<string, string?> variable)
    {
        string? url = variable("WS_URL_" + servicio.ToUpperInvariant());
        if (string.IsNullOrWhiteSpace(url))
        {
            url = urlPorDefecto;
        }
        return NormalizarUrl(url);
    }

    internal static string NormalizarUrl(string url) => url.Trim().TrimEnd('/');

    /// <summary>
    /// El esquema de la URL decide el modo: <c>https</c> usa seguridad de transporte; <c>http</c>, ninguna.
    /// El servidor local solo publica HTTP.
    /// </summary>
    public static BasicHttpBinding CrearBinding(string url)
    {
        bool https = url.StartsWith("https://", StringComparison.OrdinalIgnoreCase);
        return new BasicHttpBinding(https ? BasicHttpSecurityMode.Transport : BasicHttpSecurityMode.None)
        {
            OpenTimeout = TiempoLimite,
            SendTimeout = TiempoLimite,
            ReceiveTimeout = TiempoLimite,
            CloseTimeout = TiempoLimite
        };
    }
}
