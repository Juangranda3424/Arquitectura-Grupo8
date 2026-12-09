using System.ServiceModel;

namespace ec.edu.monster.ws;

/// <summary>
/// Configuración del transporte de los proxies generados, <b>propia del móvil</b>: URL completa de cada servicio,
/// binding y tiempos límite.
/// Host por defecto: <c>localhost</c>. En Android (emulador o teléfono por USB) requiere <c>adb reverse tcp:5267 tcp:5267</c>.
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

    private static string UrlPorDefecto(string ruta) =>
        UrlPorDefecto(ruta, DeviceInfo.Platform == DevicePlatform.Android, DeviceInfo.DeviceType == DeviceType.Virtual);

    internal static string UrlPorDefecto(string ruta, bool esAndroid, bool esVirtual)
    {
        string host = esAndroid ? (esVirtual ? "localhost" : IpPc) : "localhost";
        return $"http://{host}:{Puerto}/{ruta}";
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
