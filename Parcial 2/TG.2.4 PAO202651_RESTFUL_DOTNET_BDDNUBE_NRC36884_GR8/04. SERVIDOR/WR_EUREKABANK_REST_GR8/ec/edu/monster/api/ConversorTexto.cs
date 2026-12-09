using System.Globalization;

namespace ec.edu.monster.api;

public static class ConversorTexto
{
    public static string? Decimal(decimal? valor) =>
        valor is null
            ? null
            : Math.Round(valor.Value, 2, MidpointRounding.AwayFromZero).ToString("F2", CultureInfo.InvariantCulture);

    public static string? Fecha(DateOnly? fecha) =>
        fecha?.ToString("yyyy-MM-dd", CultureInfo.InvariantCulture);

    public static string Entero(int valor) =>
        valor.ToString(CultureInfo.InvariantCulture);
}
