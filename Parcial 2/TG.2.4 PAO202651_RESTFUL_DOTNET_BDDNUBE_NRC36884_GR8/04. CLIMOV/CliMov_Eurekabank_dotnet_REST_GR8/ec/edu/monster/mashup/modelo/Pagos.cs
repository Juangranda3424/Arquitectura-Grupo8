using System.Text.RegularExpressions;

namespace ec.edu.monster.mashup.modelo;

public record DatosComercioDto(string Nombre, string Ruc, string? Direccion);

public record ReferenciaDto(string Referencia);

public record PagoDto(string Referencia, string Cliente, string Comercio, string Importe, string Moneda,
    string CuentaOrigen, string Estado, string? Fecha)
{
    public string ImporteTexto => Moneda + " " + Texto.Monto(Importe);
    public string FechaTexto => Fecha is null ? "" : Texto.FechaHoraSegundos(Fecha);
}

/// <summary>Lectura del texto de un código QR de pago.</summary>
public static partial class TokenQr
{
    public const string Prefijo = "EUREKABANK|PAY|";
    public const string Invalido = "Código QR no válido";

    [GeneratedRegex(@"^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\z")]
    private static partial Regex Uuid();

    /// <summary>El token del contenido completo o suelto; null si no es válido.</summary>
    public static string? Leer(string? texto)
    {
        string token = texto?.Trim() ?? "";
        if (token.StartsWith(Prefijo, StringComparison.Ordinal))
        {
            token = token[Prefijo.Length..];
        }
        token = token.ToLowerInvariant();
        return Uuid().IsMatch(token) ? token : null;
    }
}
