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
    /// Cada una se puede sobrescribir sin recompilar con la variable de entorno <c>WS_URL_&lt;SERVICIO&gt;</c>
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

    /// <summary>
    /// Variable de entorno <c>WS_URL_&lt;SERVICIO&gt;</c> (en mayúsculas) si existe; si no, la URL por defecto indicada.
    /// Se normaliza (sin espacios ni «/» final).
    /// </summary>
    public static string UrlConfigurada(string servicio, string urlPorDefecto) =>
        UrlConfigurada(servicio, urlPorDefecto, Environment.GetEnvironmentVariable);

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
