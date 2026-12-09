using ec.edu.monster.excepciones;
using ec.edu.monster.vista;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.controlador;

/// <summary>
/// Transferencia (<c>/transferencia</c>). Cambia saldos: Post/Redirect/Get con resultado de una sola lectura y descarte del
/// envío repetido, como <see cref="CuentaControlador"/>. Valida vacíos en el orden de la pantalla (origen, destino, importe)
/// y, si sale bien, deja el mensaje de éxito y las dos tarjetas: el origen como salida y el destino como ingreso.
/// </summary>
[ExigirSesion]
public class TransferenciaControlador(ContextosEmpleado contextos, ILogger<TransferenciaControlador> registro) : ControladorBase
{
    public const string CampoOrigen = "origen";
    public const string CampoDestino = "destino";
    public const string CampoImporte = "importe";

    private const string Ruta = "/transferencia";
    private static readonly TransferenciaModelo Inicial = new("", "", "", null, null, null, null, null);

    [HttpGet("transferencia")]
    public IActionResult Transferencia() => View("Transferencia", TomarFlash<TransferenciaModelo>() ?? Inicial);

    [HttpPost("transferencia")]
    public async Task<IActionResult> Transferir([FromForm] string? origen, [FromForm] string? destino, [FromForm] string? importe)
    {
        ContextoEmpleado contexto = contextos.Obtener(HttpContext);
        if (!contexto.IniciarOperacion())
        {
            return Redirect("~" + Ruta);   // envío repetido: se descarta
        }

        TransferenciaModelo modelo = Inicial with { Origen = Texto(origen), Destino = Texto(destino), Importe = Texto(importe) };
        try
        {
            if (Vacio(modelo.Origen))
            {
                modelo = Falta(modelo, Textos.CuentaOrigen, CampoOrigen);
            }
            else if (Vacio(modelo.Destino))
            {
                modelo = Falta(modelo, Textos.CuentaDestino, CampoDestino);
            }
            else if (Vacio(modelo.Importe))
            {
                modelo = Falta(modelo, Textos.Importe, CampoImporte);
            }
            else
            {
                var r = await contexto.Cuentas.TransferirAsync(modelo.Origen, modelo.Destino, modelo.Importe);
                modelo = Inicial with
                {
                    Exito = Textos.ExitoTransferencia,
                    TarjetaOrigen = new DatosMovimiento(Textos.CuentaOrigen, false, r.Importe, r.SaldoAnteriorOrigen,
                        r.SaldoNuevoOrigen, r.CuentaOrigen, r.NumeroMovimientoOrigen),
                    TarjetaDestino = new DatosMovimiento(Textos.CuentaDestino, true, r.Importe, r.SaldoAnteriorDestino,
                        r.SaldoNuevoDestino, r.CuentaDestino, r.NumeroMovimientoDestino)
                };
            }
        }
        catch (ExcepcionServicio e) when (e.Codigo == Auth001)
        {
            return SesionNoValida(contextos);
        }
        catch (ExcepcionServicio e)
        {
            modelo = modelo with { Error = e.Message };   // el mensaje, nunca el código; lo escrito se conserva
        }
        catch (Exception e)
        {
            registro.LogError(e, "Error inesperado en {Ruta}", Ruta);
            modelo = modelo with { Error = Textos.ErrorInesperado };
        }
        finally
        {
            contexto.TerminarOperacion();
        }

        GuardarFlash(modelo);
        return Redirect("~" + Ruta);
    }

    private static TransferenciaModelo Falta(TransferenciaModelo modelo, string etiqueta, string campo) =>
        modelo with { Error = Textos.CampoObligatorio(etiqueta), Invalido = campo };
}
