using System.Globalization;

namespace ec.edu.monster.mashup.modelo;

public record CuentaDto(string Id, string Numero, string Tipo, string Saldo, string Moneda, string Estado)
{
    public bool Activa => Estado == "ACTIVA";
    public string SaldoTexto => Texto.Monto(Saldo);
    public string SaldoCompleto => Moneda + " " + SaldoTexto;
    public string Detalle => Tipo + " · " + Estado;
    public string Item => Numero + " - " + Tipo + " (" + Moneda + ")";
    public string ItemConSaldo => Numero + " - " + SaldoCompleto;
}

public record MovimientoDto(string Fecha, string Tipo, string Valor, string? Descripcion, string SaldoResultante)
{
    public bool Salida => Texto.EsSalida(Tipo);
    public string FechaTexto => Texto.FechaHora(Fecha);
    public string TipoTexto => Texto.Tipo(Tipo);
    public string ValorTexto => (Salida ? "-" : "+") + Texto.Monto(Valor);
    public string SaldoTexto => Texto.Monto(SaldoResultante);
}

public record OperacionDto(string Tipo, string Valor, string SaldoAnterior, string SaldoNuevo, string NumeroCuenta,
    string Moneda)
{
    public bool Salida => Texto.EsSalida(Tipo);
    public string Titulo => Texto.Tipo(Tipo) + " registrado";
    public string MontoTexto => (Salida ? "-" : "+") + Moneda + " " + Texto.Monto(Valor);
    public string VariacionTexto => Texto.Monto(SaldoAnterior) + " → " + Texto.Monto(SaldoNuevo);
}

public record ConversionDto(string Importe, string Origen, string Destino, string Tasa, string? Fecha,
    string Resultado)
{
    public string ImporteTexto => Origen + " " + Texto.Monto(Importe);
    public string ResultadoTexto => Destino + " " + Texto.Monto(Resultado);
    public string TasaTexto => "1 " + Origen + " = " + Tasa + " " + Destino;
    public string? FechaTexto => Fecha is null ? null : Texto.Fecha(Fecha);
}

/// <summary>Formato de pantalla de los importes y fechas que el servidor envía como texto.</summary>
public static class Texto
{
    private static readonly CultureInfo Invariante = CultureInfo.InvariantCulture;

    public static string Monto(string valor) =>
        decimal.TryParse(valor, NumberStyles.Number, Invariante, out decimal n) ? n.ToString("#,##0.00", Invariante) : valor;

    public static string FechaHora(string valor) => Formatear(valor, "dd/MM/yyyy HH:mm");

    public static string FechaHoraSegundos(string valor) => Formatear(valor, "dd/MM/yyyy HH:mm:ss");

    public static string Fecha(string valor) => Formatear(valor, "dd/MM/yyyy");

    public static bool EsSalida(string tipo) => tipo is "RETIRO" or "PAGO_QR_SALIDA";

    public static string Tipo(string tipo) => tipo switch
    {
        "DEPOSITO" => "Depósito",
        "RETIRO" => "Retiro",
        "PAGO_QR_SALIDA" => "Pago QR enviado",
        "PAGO_QR_ENTRADA" => "Pago QR recibido",
        _ => tipo
    };

    private static string Formatear(string valor, string formato) =>
        DateTime.TryParse(valor, Invariante, DateTimeStyles.None, out DateTime f) ? f.ToString(formato, Invariante) : valor;
}
