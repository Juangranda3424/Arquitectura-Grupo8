using ec.edu.monster.controlador;
using ec.edu.monster.mashup.api;
using ec.edu.monster.mashup.modelo;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.mashup.controlador;

/// <summary>Panel y perfil: disponibles para cualquier rol.</summary>
[FiltroMashup]
public class PanelMashupControlador(IMashupCliente cliente) : ControladorBase
{
    [HttpGet("mashup")]
    public IActionResult Inicio() => Redirect("~/mashup/dashboard");

    [HttpGet("mashup/dashboard")]
    public IActionResult Dashboard()
    {
        var usuario = Sesion.Usuario;
        return View("mashup/Dashboard", new DashboardModelo(usuario, OpcionesDe(usuario)));
    }

    /// <summary>
    /// Opciones del panel para el rol del usuario. Las comparten el panel (tarjetas) y la barra lateral del layout: un solo
    /// lugar decide qué pantallas ve cada rol.
    /// </summary>
    public static List<OpcionMenu> OpcionesDe(SesionDto usuario)
    {
        var opciones = new List<OpcionMenu>();
        if (!usuario.EsAdmin)
        {
            opciones.Add(new("Mis cuentas", "Consultar cuentas y saldos", "/mashup/cuentas", "wallet"));
            opciones.Add(new("Movimientos", "Historial, depósitos y retiros", "/mashup/movimientos",
                "arrow-left-right"));
            opciones.Add(new("Conversión monetaria", "Consultar tasas externas", "/mashup/conversion", "coins"));
            opciones.Add(new("Pagar con QR", "Pagar a establecimientos", "/mashup/pago-qr", "qr-code"));
            opciones.Add(new("Historial de pagos", "Consultar comprobantes", "/mashup/pagos/historial", "history"));
        }
        else
        {
            opciones.Add(new("Comercios", "Registrar comercios y generar QR", "/mashup/admin/comercios", "store"));
        }
        opciones.Add(new("Agencias y rutas", "Ubicar agencias en el mapa", "/mashup/agencias", "map-pin"));
        opciones.Add(new("Mi perfil", "Consultar información personal", "/mashup/perfil", "user"));
        return opciones;
    }

    [HttpGet("mashup/perfil")]
    public async Task<IActionResult> Perfil() => View("mashup/Perfil", await cliente.PerfilAsync(Sesion.Acceso));

    private ContextoMashup Sesion => (ContextoMashup)HttpContext.Items[FiltroMashupAttribute.Contexto]!;
}
