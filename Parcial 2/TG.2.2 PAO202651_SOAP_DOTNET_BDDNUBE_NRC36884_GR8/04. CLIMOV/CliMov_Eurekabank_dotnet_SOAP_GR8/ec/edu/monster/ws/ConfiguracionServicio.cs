using System.ServiceModel;

namespace ec.edu.monster.ws;

/// <summary>
/// Configuración del transporte de los proxies generados, <b>propia del móvil</b>: URL completa de cada servicio,
/// binding y tiempos límite.
/// Host por defecto: <c>localhost</c>. En Android (emulador o teléfono por USB) requiere <c>adb reverse tcp:5267 tcp:5267</c>.
/// La URL base se edita en <c>appsettings.json</c> (<c>Servidor:Url</c>, se incrusta al compilar); la variable de entorno
/// <c>WS_URL_&lt;SERVICIO&gt;</c> tiene prioridad. Sin valor en el archivo, rige el host por defecto de la plataforma.
/// </summary>
public static class ConfiguracionServicio
{
    public const int Puerto = 5267;
    public const string IpPc = "127.0.0.1";
    public const string RutaAutenticacion = "ServicioAutenticacion";
    public const string RutaTransaccion = "ServicioTransaccion";
    public const string RutaReporte = "ServicioReporte";
    public const string RutaMashup = "ServicioMashup";
    public static readonly TimeSpan TiempoLimite = TimeSpan.FromSeconds(10);

    /// <summary>
    /// URLs completas por defecto de los servicios según la plataforma en ejecución.
    /// </summary>
    public static string UrlAutenticacionPorDefecto => UrlPorDefecto(RutaAutenticacion);

    public static string UrlTransaccionPorDefecto => UrlPorDefecto(RutaTransaccion);

    public static string UrlReportePorDefecto => UrlPorDefecto(RutaReporte);

    public static string UrlMashupPorDefecto => UrlPorDefecto(RutaMashup);

    public static string UrlAutenticacion() => UrlConfigurada("autenticacion", UrlAutenticacionPorDefecto);

    public static string UrlTransaccion() => UrlConfigurada("transaccion", UrlTransaccionPorDefecto);

    public static string UrlReporte() => UrlConfigurada("reporte", UrlReportePorDefecto);

    public static string UrlMashup() => UrlConfigurada("mashup", UrlMashupPorDefecto);

    /// <summary>Nombre del archivo de configuración editable, incrustado en la aplicación (versionado en el repositorio).</summary>
    public const string ArchivoConfiguracion = "appsettings.json";

    private static string UrlPorDefecto(string ruta) =>
        UrlPorDefecto(ruta, DeviceInfo.Platform == DevicePlatform.Android, DeviceInfo.DeviceType == DeviceType.Virtual,
            LeerArchivo());

    internal static string UrlPorDefecto(string ruta, bool esAndroid, bool esVirtual) =>
        UrlPorDefecto(ruta, esAndroid, esVirtual, null);

    /// <summary>
    /// Si <c>Servidor:Url</c> del archivo trae valor, es la URL base (se le añade la ruta del servicio); si no, se usa el host
    /// según la plataforma. El texto del archivo se inyecta para que las pruebas no dependan del recurso real.
    /// </summary>
    internal static string UrlPorDefecto(string ruta, bool esAndroid, bool esVirtual, string? textoArchivo)
    {
        string? urlBase = UrlBaseDelArchivo(textoArchivo);
        if (urlBase is not null)
        {
            return $"{urlBase}/{ruta}";
        }
        string host = esAndroid ? (esVirtual ? "localhost" : IpPc) : "localhost";
        return $"http://{host}:{Puerto}/{ruta}";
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

    /// <summary>Texto del <c>appsettings.json</c> incrustado como recurso (lectura síncrona, válida en Android y Windows).</summary>
    internal static string? LeerArchivo()
    {
        using Stream? flujo = typeof(ConfiguracionServicio).Assembly.GetManifestResourceStream(ArchivoConfiguracion);
        if (flujo is null)
        {
            return null;
        }
        using var lector = new StreamReader(flujo);
        return lector.ReadToEnd();
    }

    /// <summary>
    /// Variable de entorno <c>WS_URL_&lt;SERVICIO&gt;</c> (en mayúsculas) si existe; si no, la URL por defecto indicada.
    /// </summary>
    public static string UrlConfigurada(string servicio, string urlPorDefecto) =>
        UrlConfigurada(servicio, urlPorDefecto, Environment.GetEnvironmentVariable);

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
