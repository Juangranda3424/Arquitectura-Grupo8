namespace ec.edu.monster.api;

/// <summary>
/// URL base de la API REST. Orden de búsqueda: variable de entorno <c>API_BASE_URL</c>, luego <c>Servidor:Url</c> de
/// <c>appsettings.json</c> (empaquetado en la aplicación) y, si el archivo no trae valor, la URL por defecto según la
/// plataforma (10.0.2.2 en el emulador de Android). Para fijar otro servidor, escribir su URL en <c>appsettings.json</c>
/// y recompilar el paquete.
/// </summary>
public static class ConfiguracionApi
{
    public const int Puerto = 5267;

    public const string IpPc = "127.0.0.1";

    public const string Ruta = "api";

    public const string VariableUrlBase = "API_BASE_URL";

    public static readonly TimeSpan TiempoLimite = TimeSpan.FromSeconds(10);

    public static string UrlBasePorDefecto =>
        UrlPorDefecto(DeviceInfo.Platform == DevicePlatform.Android, DeviceInfo.DeviceType == DeviceType.Virtual);

    /// <summary>Nombre del recurso empaquetado (<c>appsettings.json</c>, EmbeddedResource) con <c>Servidor:Url</c>.</summary>
    public const string ArchivoConfiguracion = "appsettings.json";

    public static string UrlBase() => UrlBase(UrlBasePorDefecto, Environment.GetEnvironmentVariable, UrlDelArchivo);

    /// <summary>Solo variable o valor por defecto (sin leer el archivo); las pruebas inyectan los orígenes.</summary>
    internal static string UrlBase(string urlPorDefecto, Func<string, string?> variable) =>
        UrlBase(urlPorDefecto, variable, () => null);

    internal static string UrlBase(string urlPorDefecto, Func<string, string?> variable, Func<string?> archivo)
    {
        string? url = variable(VariableUrlBase);
        if (string.IsNullOrWhiteSpace(url))
        {
            url = archivo();
        }
        if (string.IsNullOrWhiteSpace(url))
        {
            url = urlPorDefecto;
        }
        return NormalizarUrl(url);
    }

    /// <summary><c>Servidor:Url</c> del recurso empaquetado; <c>null</c> si falta, es inválido o está en blanco.</summary>
    internal static string? UrlDelArchivo()
    {
        try
        {
            using Stream? flujo = typeof(ConfiguracionApi).Assembly.GetManifestResourceStream(ArchivoConfiguracion);
            if (flujo is null)
            {
                return null;
            }
            using var lector = new StreamReader(flujo);
            return ExtraerUrl(lector.ReadToEnd());
        }
        catch (Exception)
        {
            return null;
        }
    }

    /// <summary>Lee <c>{ "Servidor": { "Url": "..." } }</c>; <c>null</c> si el JSON no trae un texto en esa ruta.</summary>
    internal static string? ExtraerUrl(string? json)
    {
        if (string.IsNullOrWhiteSpace(json))
        {
            return null;
        }
        try
        {
            using var documento = System.Text.Json.JsonDocument.Parse(json, new System.Text.Json.JsonDocumentOptions
            {
                CommentHandling = System.Text.Json.JsonCommentHandling.Skip,
                AllowTrailingCommas = true,
            });
            if (documento.RootElement.ValueKind == System.Text.Json.JsonValueKind.Object
                && documento.RootElement.TryGetProperty("Servidor", out var servidor)
                && servidor.ValueKind == System.Text.Json.JsonValueKind.Object
                && servidor.TryGetProperty("Url", out var url)
                && url.ValueKind == System.Text.Json.JsonValueKind.String)
            {
                return url.GetString();
            }
        }
        catch (System.Text.Json.JsonException)
        {
        }
        return null;
    }

    internal static string UrlPorDefecto(bool esAndroid, bool esVirtual)
    {
        string host = esAndroid ? (esVirtual ? "10.0.2.2" : IpPc) : "localhost";
        return $"http://{host}:{Puerto}/{Ruta}/";
    }

    internal static string NormalizarUrl(string url) => url.Trim().TrimEnd('/') + "/";
}
