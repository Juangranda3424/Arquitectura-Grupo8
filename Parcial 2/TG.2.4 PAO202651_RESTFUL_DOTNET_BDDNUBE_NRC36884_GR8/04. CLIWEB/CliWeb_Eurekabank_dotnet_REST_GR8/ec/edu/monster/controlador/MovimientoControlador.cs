using ec.edu.monster.excepciones;
using ec.edu.monster.vista;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.controlador;

/// <summary>
/// Consultar movimientos (<c>/movimientos</c>). No cambia saldos, así que el <c>POST</c> devuelve la página directamente (no usa
/// Post/Redirect/Get). Una cuenta sin movimientos no es un error: se informa sin tabla. Las filas conservan el orden del
/// servidor.
/// </summary>
[ExigirSesion]
public class MovimientoControlador(ContextosEmpleado contextos, ILogger<MovimientoControlador> registro) : ControladorBase
{
    public const string CampoCuenta = "cuenta";

    private static readonly MovimientosModelo Inicial = new("", null, null, null, null, null);

    [HttpGet("movimientos")]
    public IActionResult Movimientos() => View("Movimientos", Inicial);

    [HttpPost("movimientos")]
    public async Task<IActionResult> Consultar([FromForm] string? cuenta)
    {
        MovimientosModelo modelo = Inicial with { Cuenta = Texto(cuenta) };
        if (Vacio(modelo.Cuenta))
        {
            return View("Movimientos",
                modelo with { Error = Textos.CampoObligatorio(Textos.CodigoCuenta), Invalido = CampoCuenta });
        }

        try
        {
            var respuesta = await contextos.Obtener(HttpContext).Movimientos.ConsultarAsync(modelo.Cuenta);
            List<FilaMovimiento> filas = respuesta.Movimientos
                .Select(m => new FilaMovimiento(m.NumeroMovimiento, m.Fecha, m.TipoMovimiento, m.Accion, m.Importe,
                    m.EmpleadoNombre, m.CuentaReferencia))
                .ToList();
            modelo = filas.Count == 0
                ? modelo with { SinMovimientos = Textos.SinMovimientos }
                : modelo with { CuentaConsultada = modelo.Cuenta, Tabla = TablaMovimientos.De(filas) };
        }
        catch (ExcepcionServicio e) when (e.Codigo == Auth001)
        {
            return SesionNoValida(contextos);
        }
        catch (ExcepcionServicio e)
        {
            modelo = modelo with { Error = e.Message };
        }
        catch (Exception e)
        {
            registro.LogError(e, "Error inesperado en /movimientos");
            modelo = modelo with { Error = Textos.ErrorInesperado };
        }
        return View("Movimientos", modelo);
    }
}
