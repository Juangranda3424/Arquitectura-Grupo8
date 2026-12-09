namespace ec.edu.monster.api;

public static class ConfiguracionApi
{
    public const int Puerto = 5267;

    public const string IpPc = "127.0.0.1";

    public const string Ruta = "api";

    public const string VariableUrlBase = "API_BASE_URL";

    public static readonly TimeSpan TiempoLimite = TimeSpan.FromSeconds(10);

    public static string UrlBasePorDefecto =>
        UrlPorDefecto(DeviceInfo.Platform == DevicePlatform.Android, DeviceInfo.DeviceType == DeviceType.Virtual);

    public static string UrlBase() => UrlBase(UrlBasePorDefecto, Environment.GetEnvironmentVariable);

    internal static string UrlBase(string urlPorDefecto, Func<string, string?> variable)
    {
        string? url = variable(VariableUrlBase);
        if (string.IsNullOrWhiteSpace(url))
        {
            url = urlPorDefecto;
        }
        return NormalizarUrl(url);
    }

    internal static string UrlPorDefecto(bool esAndroid, bool esVirtual)
    {
        string host = esAndroid ? (esVirtual ? "10.0.2.2" : IpPc) : "localhost";
        return $"http://{host}:{Puerto}/{Ruta}/";
    }

    internal static string NormalizarUrl(string url) => url.Trim().TrimEnd('/') + "/";
}
