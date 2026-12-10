// WPF quita System.IO de los using implícitos (choca con System.Windows.Shapes.Path).
using System.IO;
namespace ec.edu.monster.api;

/// <summary>
/// URL base completa de la API REST: host, puerto y prefijo <c>api</c>, con «/» final.
/// Las rutas de las operaciones se le añaden relativas y sin barra inicial. Es el único lugar donde vive.
/// </summary>
public static class ConfiguracionApi
{
    /// <summary>
    /// URL por defecto: el servidor .NET REST local ejecutado con IIS Express. Para apuntar a otro servidor sin recompilar,
    /// editar <c>Servidor:Url</c> en <c>appsettings.json</c> (junto al ejecutable) o definir la variable de entorno
    /// <c>API_BASE_URL</c>, que tiene prioridad sobre el archivo.
    /// </summary>
    public const string UrlBasePorDefecto = "http://localhost:5267/api/";

    public const string VariableUrlBase = "API_BASE_URL";

    /// <summary>Tiempo límite de cada petición.</summary>
    public static readonly TimeSpan TiempoLimite = TimeSpan.FromSeconds(10);

    /// <summary>Nombre del archivo editable con la URL del servidor (<c>Servidor:Url</c>), junto al ejecutable.</summary>
    public const string ArchivoConfiguracion = "appsettings.json";

    /// <summary>
    /// <c>Servidor:Url</c> de <c>appsettings.json</c> (copiado junto al ejecutable). Es <c>null</c> si el archivo no existe,
    /// es inválido o no trae valor.
    /// </summary>
    internal static string? UrlDelArchivo()
    {
        try
        {
            string ruta = Path.Combine(AppContext.BaseDirectory, ArchivoConfiguracion);
            return File.Exists(ruta) ? ExtraerUrl(File.ReadAllText(ruta)) : null;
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

    /// <summary>
    /// Variable <c>API_BASE_URL</c> si existe; si no, <c>Servidor:Url</c> de <c>appsettings.json</c>; si no,
    /// <see cref="UrlBasePorDefecto"/>. Siempre normalizada.
    /// </summary>
    public static string UrlBase() => UrlBase(Environment.GetEnvironmentVariable, UrlDelArchivo);

    /// <summary>Solo variable o valor por defecto, con el origen de las variables inyectado (sin leer el archivo).</summary>
    internal static string UrlBase(Func<string, string?> variable) => UrlBase(variable, () => null);

    /// <summary>Igual, con los orígenes de la variable y del archivo inyectados (las pruebas no tocan el entorno real).</summary>
    internal static string UrlBase(Func<string, string?> variable, Func<string?> archivo)
    {
        string? url = variable(VariableUrlBase);
        if (string.IsNullOrWhiteSpace(url))
        {
            url = archivo();
        }
        if (string.IsNullOrWhiteSpace(url))
        {
            url = UrlBasePorDefecto;
        }
        return NormalizarUrl(url);
    }

    internal static string NormalizarUrl(string url) => url.Trim().TrimEnd('/') + "/";
}
