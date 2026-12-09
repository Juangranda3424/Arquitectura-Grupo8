using System.Globalization;
using System.Net;
using System.Text.Json;
using QRCoder;

namespace ec.edu.monster.mashup.integracion;

public record TasaCambio(string Base, string Destino, decimal Tasa, DateOnly Fecha);

/// <summary>Fallo del servicio externo de tasas.</summary>
public class ExcepcionProveedor(string mensaje, bool monedaNoAdmitida = false, Exception? causa = null)
    : Exception(mensaje, causa)
{
    public bool MonedaNoAdmitida { get; } = monedaNoAdmitida;
}

public interface IProveedorTasas
{
    TasaCambio ObtenerTasa(string origen, string destino);
}

/// <summary>Tasas de referencia de la API pública Frankfurter.</summary>
public class FrankfurterClient(HttpClient cliente) : IProveedorTasas
{
    private const string UrlBase = "https://api.frankfurter.dev/v2/rate/";

    public static FrankfurterClient Crear() => new(new HttpClient(new SocketsHttpHandler
    {
        ConnectTimeout = TimeSpan.FromSeconds(10),
        PooledConnectionLifetime = TimeSpan.FromMinutes(5)
    }) { Timeout = TimeSpan.FromSeconds(15) });

    public TasaCambio ObtenerTasa(string origen, string destino)
    {
        try
        {
            using var peticion = new HttpRequestMessage(HttpMethod.Get, UrlBase + origen + "/" + destino);
            peticion.Headers.Accept.ParseAdd("application/json");
            using HttpResponseMessage respuesta = cliente.Send(peticion);
            if (respuesta.StatusCode is HttpStatusCode.NotFound or HttpStatusCode.UnprocessableEntity)
            {
                throw new ExcepcionProveedor($"Frankfurter {(int)respuesta.StatusCode} {origen}/{destino}", true);
            }
            if (respuesta.StatusCode != HttpStatusCode.OK)
            {
                throw new ExcepcionProveedor($"Frankfurter respondió {(int)respuesta.StatusCode}");
            }
            using var lector = new StreamReader(respuesta.Content.ReadAsStream());
            return Interpretar(lector.ReadToEnd(), origen, destino);
        }
        catch (Exception e) when (e is HttpRequestException or OperationCanceledException or IOException)
        {
            throw new ExcepcionProveedor("Sin respuesta de Frankfurter", causa: e);
        }
    }

    private static TasaCambio Interpretar(string cuerpo, string origen, string destino)
    {
        try
        {
            using JsonDocument json = JsonDocument.Parse(cuerpo);
            // La tasa se lee como decimal: nunca debe pasar por double.
            decimal tasa = json.RootElement.GetProperty("rate").GetDecimal();
            DateOnly fecha = DateOnly.ParseExact(json.RootElement.GetProperty("date").GetString() ?? "",
                "yyyy-MM-dd", CultureInfo.InvariantCulture);
            return tasa > 0
                ? new TasaCambio(origen, destino, tasa, fecha)
                : throw new ExcepcionProveedor("Respuesta sin tasa válida");
        }
        catch (Exception e) when (e is JsonException or KeyNotFoundException or InvalidOperationException
            or FormatException)
        {
            throw new ExcepcionProveedor("Respuesta ilegible de Frankfurter", causa: e);
        }
    }
}

/// <summary>Imagen PNG de un código QR.</summary>
public class GeneradorQR
{
    private const int PixelesPorModulo = 8;

    public byte[] GenerarPng(string contenido)
    {
        using var generador = new QRCodeGenerator();
        using QRCodeData datos = generador.CreateQrCode(contenido, QRCodeGenerator.ECCLevel.M);
        using var png = new PngByteQRCode(datos);
        return png.GetGraphic(PixelesPorModulo);
    }
}
