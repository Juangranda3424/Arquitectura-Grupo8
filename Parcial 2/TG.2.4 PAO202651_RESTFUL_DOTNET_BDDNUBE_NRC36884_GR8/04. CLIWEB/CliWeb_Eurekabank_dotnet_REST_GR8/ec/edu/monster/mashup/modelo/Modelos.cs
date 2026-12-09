using System.Globalization;
using System.Text.RegularExpressions;

namespace ec.edu.monster.mashup.modelo;

/// <summary>Credenciales del usuario del Mashup. Viven solo en la memoria del servidor web.</summary>
public record AccesoMashup(string Usuario, string Clave);

public record SesionDto(string ClienteId, string Nombre, string Rol)
{
    public bool EsAdmin => Rol == "ADMIN";
}

public record PerfilDto(string NombreCompleto, string Identificacion, string Correo, string? Telefono);

public record CuentaDto(string Id, string Numero, string Tipo, string Saldo, string Moneda, string Estado)
{
    public bool Activa => Estado == "ACTIVA";
    public string SaldoTexto => Texto.Monto(Saldo);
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

public record DatosComercioDto(string Nombre, string Ruc, string? Direccion);

public record ReferenciaDto(string Referencia);

public record PagoDto(string Referencia, string Cliente, string Comercio, string Importe, string Moneda,
    string CuentaOrigen, string Estado, string? Fecha)
{
    public string ImporteTexto => Moneda + " " + Texto.Monto(Importe);
    public string FechaTexto => Fecha is null ? "" : Texto.FechaHoraSegundos(Fecha);
}

public record ComercioDto(string Id, string Nombre, string Ruc, string NumeroCuenta, string Estado, string? IdQR,
    string? Token)
{
    public bool Activo => Estado == "ACTIVO";
    public string? ContenidoQr => Token is null ? null : TokenQr.Prefijo + Token;
}

public record QrDto(string IdQR, string Contenido, string ImagenBase64);

public record AgenciaDto(string Id, string Codigo, string Nombre, string Direccion, string Ciudad, string Provincia,
    string? Telefono, string? Horario, string? Servicios, string Latitud, string Longitud);

public record SolicitudComercio(string Nombre, string Ruc, string Direccion, string Telefono, string Correo)
{
    public static readonly SolicitudComercio Vacia = new("", "", "", "", "");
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

// ---- Modelos de las vistas ----

public record LoginMashupModelo(string Usuario, string? Error, string? Exito);

public record OpcionMenu(string Titulo, string Descripcion, string Ruta, string Icono);

public record DashboardModelo(SesionDto Usuario, IReadOnlyList<OpcionMenu> Opciones);

public record HistorialMashupModelo(IReadOnlyList<CuentaDto> Cuentas, CuentaDto? Seleccionada,
    IReadOnlyList<MovimientoDto> Movimientos, OperacionDto? Resultado, string? Error, string? Valor);

public record ConversionModelo(IReadOnlyList<CuentaDto> Cuentas, CuentaDto? Seleccionada, ConversionDto? Conversion,
    string? Error, string? Importe, string Origen, string Destino);

public record ErrorMashupModelo(string Detalle);

public record EscanerModelo(string? Error);

public record ConfirmarPagoModelo(DatosComercioDto Comercio, IReadOnlyList<CuentaDto> Cuentas, string Token,
    string Clave, string? Error, string? Importe);

public record ComerciosModelo(IReadOnlyList<ComercioDto> Comercios, ComercioDto? Seleccionado, string? Exito,
    string? Error, SolicitudComercio Solicitud);

// ---- Avisos de una sola lectura (Post/Redirect/Get) ----

public record AvisoOperacion(OperacionDto? Resultado, string? Error, string? Valor);

public record AvisoPago(string Error, string? Importe);

public record AvisoComercio(string? Exito, string? Error);
