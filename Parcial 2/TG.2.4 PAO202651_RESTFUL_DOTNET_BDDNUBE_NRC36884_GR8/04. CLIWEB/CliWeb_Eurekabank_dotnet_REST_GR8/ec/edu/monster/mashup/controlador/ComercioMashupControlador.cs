using System.Globalization;
using ec.edu.monster.controlador;
using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.api;
using ec.edu.monster.mashup.modelo;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.mashup.controlador;

/// <summary>Registro de comercios y sus códigos QR: solo para el administrador.</summary>
[FiltroMashup(SoloAdmin = true)]
public class ComercioMashupControlador(IMashupCliente cliente) : ControladorBase
{
    private const string Ruta = "~/mashup/admin/comercios";

    [HttpGet("mashup/admin/comercios")]
    public async Task<IActionResult> Comercios(string? qr)
    {
        AvisoComercio? aviso = Sesion.TomarAviso<AvisoComercio>();
        List<ComercioDto> comercios = await cliente.ComerciosAsync(Sesion.Acceso);
        return Vista(comercios, qr, aviso?.Exito, aviso?.Error, SolicitudComercio.Vacia);
    }

    [HttpPost("mashup/admin/comercios")]
    public async Task<IActionResult> Registrar([FromForm] string? nombre, [FromForm] string? ruc,
        [FromForm] string? direccion, [FromForm] string? telefono, [FromForm] string? correo)
    {
        var solicitud = new SolicitudComercio(nombre ?? "", ruc ?? "", direccion ?? "", telefono ?? "", correo ?? "");
        try
        {
            await cliente.RegistrarComercioAsync(Sesion.Acceso, solicitud);
        }
        catch (ExcepcionServicio e) when (e.Codigo is not ("AUTH-001" or "PERM-001"))
        {
            // Se vuelve a mostrar el formulario conservando lo escrito.
            return Vista(await cliente.ComerciosAsync(Sesion.Acceso), null, null, e.Message, solicitud);
        }
        Sesion.GuardarAviso(new AvisoComercio("Comercio registrado correctamente", null));
        return Redirect(Ruta);
    }

    [HttpPost("mashup/admin/qr/generar")]
    public async Task<IActionResult> Generar([FromForm] string? idComercio)
    {
        try
        {
            if (!Numerico(idComercio))
            {
                throw new ExcepcionServicio("MSH-001", "El comercio no está disponible");
            }
            QrDto qr = await cliente.GenerarQrAsync(Sesion.Acceso, idComercio!);
            return Redirect(Ruta + "?qr=" + Uri.EscapeDataString(qr.IdQR));
        }
        catch (ExcepcionServicio e) when (e.Codigo is not ("AUTH-001" or "PERM-001"))
        {
            Sesion.GuardarAviso(new AvisoComercio(null, e.Message));
            return Redirect(Ruta);
        }
    }

    [HttpGet("mashup/admin/qr/imagen")]
    public async Task<IActionResult> Imagen(string? id)
    {
        if (!Numerico(id))
        {
            return NotFound();
        }
        try
        {
            QrDto qr = await cliente.QrAsync(Sesion.Acceso, id!);
            return File(Convert.FromBase64String(qr.ImagenBase64), "image/png");
        }
        catch (ExcepcionServicio e) when (e.Codigo.StartsWith("MSH-", StringComparison.Ordinal))
        {
            return NotFound();
        }
    }

    private ViewResult Vista(List<ComercioDto> comercios, string? qr, string? exito, string? error,
        SolicitudComercio solicitud) =>
        View("mashup/Comercios", new ComerciosModelo(
            comercios, comercios.FirstOrDefault(c => c.IdQR is not null && c.IdQR == qr), exito, error, solicitud));

    private static bool Numerico(string? id) =>
        long.TryParse(id, NumberStyles.None, CultureInfo.InvariantCulture, out _);

    private ContextoMashup Sesion => (ContextoMashup)HttpContext.Items[FiltroMashupAttribute.Contexto]!;
}
