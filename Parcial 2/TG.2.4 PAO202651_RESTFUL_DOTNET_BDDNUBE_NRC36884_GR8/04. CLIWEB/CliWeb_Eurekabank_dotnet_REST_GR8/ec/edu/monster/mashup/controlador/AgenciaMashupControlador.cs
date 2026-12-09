using ec.edu.monster.controlador;
using ec.edu.monster.mashup.api;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.mashup.controlador;

/// <summary>Mapa de agencias y rutas, disponible para cualquier rol.</summary>
[FiltroMashup]
public class AgenciaMashupControlador(IMashupCliente cliente) : ControladorBase
{
    [HttpGet("mashup/agencias")]
    public IActionResult Mapa() => View("mashup/Agencias");

    /// <summary>Datos para el script del mapa: el navegador nunca llama al servidor REST ni conoce las credenciales.</summary>
    [HttpGet("mashup/api/agencias")]
    public async Task<IActionResult> Datos() =>
        Json(await cliente.AgenciasAsync(((ContextoMashup)HttpContext.Items[FiltroMashupAttribute.Contexto]!).Acceso));
}
