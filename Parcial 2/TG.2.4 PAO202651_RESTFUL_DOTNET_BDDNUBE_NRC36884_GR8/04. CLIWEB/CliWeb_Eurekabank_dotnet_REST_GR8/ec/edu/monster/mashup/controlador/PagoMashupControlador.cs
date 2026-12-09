using System.Globalization;
using System.Text.RegularExpressions;
using ec.edu.monster.controlador;
using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.api;
using ec.edu.monster.mashup.modelo;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.mashup.controlador;

/// <summary>Pago con QR, comprobantes e historial: solo para clientes. Leer un código nunca paga.</summary>
[FiltroMashup(SoloCliente = true)]
public partial class PagoMashupControlador(IMashupCliente cliente) : ControladorBase
{
    public const string SolicitudVencida = "La solicitud de pago expiró. Revise los datos y confirme otra vez";

    [GeneratedRegex(@"^[A-Za-z0-9-]{1,50}\z")]
    private static partial Regex Referencia();

    [HttpGet("mashup/pago-qr")]
    public IActionResult Escaner() => View("mashup/PagoQr", new EscanerModelo(null));

    [HttpGet("mashup/pago/qr")]
    public async Task<IActionResult> Identificar(string? token)
    {
        AvisoPago? aviso = Sesion.TomarAviso<AvisoPago>();
        try
        {
            string leido = TokenQr.Leer(token) ?? throw new ExcepcionServicio("DATA-001", TokenQr.Invalido);
            DatosComercioDto comercio = await cliente.IdentificarComercioAsync(Sesion.Acceso, leido);
            List<CuentaDto> activas = (await cliente.CuentasAsync(Sesion.Acceso)).Where(c => c.Activa).ToList();
            return View("mashup/ConfirmarPago", new ConfirmarPagoModelo(
                comercio, activas, leido, Sesion.EmitirSolicitud(leido), aviso?.Error, aviso?.Importe));
        }
        catch (ExcepcionServicio e) when (e.Codigo is not ("AUTH-001" or "PERM-001"))
        {
            return View("mashup/PagoQr", new EscanerModelo(aviso?.Error ?? e.Message));
        }
    }

    [HttpPost("mashup/pago/confirmar")]
    public async Task<IActionResult> Confirmar([FromForm] string? idCuenta, [FromForm] string? token,
        [FromForm] string? importe, [FromForm] string? clave)
    {
        try
        {
            if (!Sesion.SolicitudValida(clave, token))
            {
                throw new ExcepcionServicio("DATA-001", SolicitudVencida);
            }
            if (!long.TryParse(idCuenta, NumberStyles.None, CultureInfo.InvariantCulture, out _))
            {
                throw new ExcepcionServicio("MSH-001", "La cuenta de origen no existe");
            }
            ReferenciaDto pago = await cliente.PagarAsync(Sesion.Acceso, idCuenta!, token!, Texto(importe), clave!);
            return Redirect("~/mashup/pago/comprobante?referencia=" + Uri.EscapeDataString(pago.Referencia));
        }
        catch (ExcepcionServicio e) when (e.Codigo is not ("AUTH-001" or "PERM-001"))
        {
            Sesion.GuardarAviso(new AvisoPago(e.Message, importe));
            return Redirect("~/mashup/pago/qr?token=" + Uri.EscapeDataString(token ?? ""));
        }
    }

    [HttpGet("mashup/pago/comprobante")]
    public async Task<IActionResult> Comprobante(string? referencia)
    {
        // El comprobante ajeno y el inexistente se responden igual.
        if (referencia is null || !Referencia().IsMatch(referencia))
        {
            return NoDisponible();
        }
        try
        {
            return View("mashup/Comprobante", await cliente.ComprobanteAsync(Sesion.Acceso, referencia));
        }
        catch (ExcepcionServicio e) when (e.Codigo.StartsWith("MSH-", StringComparison.Ordinal))
        {
            return NoDisponible();
        }
    }

    [HttpGet("mashup/pagos/historial")]
    public async Task<IActionResult> Historial() =>
        View("mashup/HistorialPagos", await cliente.HistorialPagosAsync(Sesion.Acceso));

    private ViewResult NoDisponible() =>
        FiltroMashupAttribute.VistaError(HttpContext, 403, "El comprobante no está disponible");

    private ContextoMashup Sesion => (ContextoMashup)HttpContext.Items[FiltroMashupAttribute.Contexto]!;
}
