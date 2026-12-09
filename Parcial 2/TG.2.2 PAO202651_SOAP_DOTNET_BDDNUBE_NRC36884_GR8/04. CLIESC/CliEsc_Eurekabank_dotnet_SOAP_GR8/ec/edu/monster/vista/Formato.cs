using System.Globalization;

namespace ec.edu.monster.vista;

/// <summary>
/// Presentación de los datos del servidor (ESPECIFICACION_CLIENTES.md §8.4). Solo se aplica al mostrar: los servicios y
/// los DTO siguen con el texto del contrato. Un texto que no se puede interpretar se devuelve tal cual.
/// </summary>
public static class Formato
{
    /// <summary><c>1250.5</c> → <c>$1,250.50</c>; un negativo lleva el signo antes del símbolo (<c>-$5.00</c>).</summary>
    public static string Moneda(string? importe)
    {
        if (string.IsNullOrWhiteSpace(importe))
        {
            return "";
        }
        string texto = importe.Trim();
        if (texto.StartsWith('-') && decimal.TryParse(texto, NumberStyles.AllowLeadingSign | NumberStyles.AllowDecimalPoint,
                CultureInfo.InvariantCulture, out decimal valor) && valor < 0)
        {
            return "-" + Textos.Moneda(texto[1..]);
        }
        return Textos.Moneda(texto) ?? "";
    }

    /// <summary><c>250</c> → <c>+$250.00</c> (suma) o <c>-$250.00</c> (resta).</summary>
    public static string MonedaConSigno(string? importe, bool suma)
    {
        string formateado = Moneda(importe);
        if (formateado.Length == 0 || formateado.StartsWith('-'))
        {
            return formateado;
        }
        return (suma ? "+" : "-") + formateado;
    }

    /// <summary><c>2026-10-26</c> → <c>26/10/2026</c>.</summary>
    public static string Fecha(string? iso)
    {
        if (iso is { Length: 10 } && DateTime.TryParseExact(iso, "yyyy-MM-dd", CultureInfo.InvariantCulture,
                DateTimeStyles.None, out DateTime fecha))
        {
            return fecha.ToString("dd/MM/yyyy", CultureInfo.InvariantCulture);
        }
        return iso ?? "";
    }

    /// <summary><c>INGRESO</c> → <c>Ingreso</c>; <c>SALIDA</c> → <c>Salida</c>.</summary>
    public static string Accion(string? accion)
    {
        if (string.Equals(accion, "INGRESO", StringComparison.OrdinalIgnoreCase))
        {
            return Textos.AccionIngreso;
        }
        if (string.Equals(accion, "SALIDA", StringComparison.OrdinalIgnoreCase))
        {
            return Textos.AccionSalida;
        }
        return accion ?? "";
    }
}
