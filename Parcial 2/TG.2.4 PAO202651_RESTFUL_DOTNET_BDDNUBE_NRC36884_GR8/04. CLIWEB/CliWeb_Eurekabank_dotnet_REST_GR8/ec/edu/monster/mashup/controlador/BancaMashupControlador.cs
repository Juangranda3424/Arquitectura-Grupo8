using System.Globalization;
using ec.edu.monster.controlador;
using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.api;
using ec.edu.monster.mashup.modelo;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.mashup.controlador;

/// <summary>Cuentas, movimientos y conversión: solo para clientes.</summary>
[FiltroMashup(SoloCliente = true)]
public class BancaMashupControlador(IMashupCliente cliente) : ControladorBase
{
    public static readonly IReadOnlyList<string> Monedas =
        ["USD", "EUR", "GBP", "JPY", "CHF", "CAD", "MXN", "COP", "PEN", "BRL", "CNY"];

    [HttpGet("mashup/cuentas")]
    public async Task<IActionResult> Cuentas() => View("mashup/Cuentas", await cliente.CuentasAsync(Sesion.Acceso));

    [HttpGet("mashup/movimientos")]
    public async Task<IActionResult> Movimientos(string? cuenta)
    {
        AvisoOperacion? aviso = Sesion.TomarAviso<AvisoOperacion>();
        List<CuentaDto> cuentas = await cliente.CuentasAsync(Sesion.Acceso);
        // Sin parámetro se muestra la primera cuenta del cliente.
        CuentaDto? seleccionada = cuentas.FirstOrDefault(c => cuenta is null || c.Id == cuenta);
        List<MovimientoDto> movimientos = seleccionada is null
            ? []
            : await cliente.MovimientosAsync(Sesion.Acceso, seleccionada.Id);
        string? error = aviso?.Error ?? (seleccionada is null && cuenta is not null ? "La cuenta no existe" : null);
        return View("mashup/Movimientos",
            new HistorialMashupModelo(cuentas, seleccionada, movimientos, aviso?.Resultado, error, aviso?.Valor));
    }

    [HttpPost("mashup/movimientos")]
    public async Task<IActionResult> Operar([FromForm] string? idCuenta, [FromForm] string? tipo,
        [FromForm] string? valor)
    {
        bool numerica = long.TryParse(idCuenta, NumberStyles.None, CultureInfo.InvariantCulture, out long id);
        string importe = Texto(valor);
        try
        {
            if (!numerica)
            {
                throw new ExcepcionServicio("MSH-001", "La cuenta no existe");
            }
            OperacionDto resultado = tipo switch
            {
                "DEPOSITO" => await cliente.DepositarAsync(Sesion.Acceso, idCuenta!, importe),
                "RETIRO" => await cliente.RetirarAsync(Sesion.Acceso, idCuenta!, importe),
                _ => throw new ExcepcionServicio("DATA-001", "Seleccione el tipo de operación")
            };
            Sesion.GuardarAviso(new AvisoOperacion(resultado, null, null));
        }
        catch (ExcepcionServicio e) when (e.Codigo is not ("AUTH-001" or "PERM-001"))
        {
            Sesion.GuardarAviso(new AvisoOperacion(null, e.Message, valor));
        }
        // Redirigir evita repetir la operación al recargar la página.
        return Redirect("~/mashup/movimientos" + (numerica ? "?cuenta=" + id : ""));
    }

    [HttpGet("mashup/conversion")]
    public async Task<IActionResult> Conversion(string? cuenta, string? importe, string? origen, string? destino)
    {
        List<CuentaDto> cuentas = await cliente.CuentasAsync(Sesion.Acceso);
        string desde = Codigo(origen, "USD");
        string hacia = Codigo(destino, "EUR");
        CuentaDto? seleccionada = null;
        ConversionDto? conversion = null;
        string? error = null;
        try
        {
            if (cuenta is not null)
            {
                // El saldo se muestra aunque falle la consulta de la tasa.
                seleccionada = cuentas.FirstOrDefault(c => c.Id == cuenta)
                    ?? throw new ExcepcionServicio("MSH-001", "La cuenta no existe");
                conversion = await cliente.ConvertirCuentaAsync(Sesion.Acceso, cuenta, hacia);
            }
            else if (importe is not null)
            {
                conversion = await cliente.ConvertirImporteAsync(Sesion.Acceso, Texto(importe), desde, hacia);
            }
        }
        catch (ExcepcionServicio e) when (e.Codigo is not ("AUTH-001" or "PERM-001"))
        {
            error = e.Message;
        }
        return View("mashup/Conversion",
            new ConversionModelo(cuentas, seleccionada, conversion, error, importe, desde, hacia));
    }

    private static string Codigo(string? texto, string porDefecto) =>
        string.IsNullOrWhiteSpace(texto) ? porDefecto : texto.Trim().ToUpperInvariant();

    private ContextoMashup Sesion => (ContextoMashup)HttpContext.Items[FiltroMashupAttribute.Contexto]!;
}
