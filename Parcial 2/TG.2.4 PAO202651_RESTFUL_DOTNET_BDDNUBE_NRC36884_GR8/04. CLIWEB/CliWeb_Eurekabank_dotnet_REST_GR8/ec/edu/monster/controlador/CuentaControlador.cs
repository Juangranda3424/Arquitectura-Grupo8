using ec.edu.monster.excepciones;
using ec.edu.monster.vista;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.controlador;

/// <summary>Cuál de las dos operaciones sobre una cuenta atiende la pantalla.</summary>
public enum TipoCuenta
{
    Deposito,
    Retiro
}

/// <summary>
/// Depósito (<c>/deposito</c>) y retiro (<c>/retiro</c>): una sola clase; la ruta dice cuál. Cambian saldos, así que usan
/// Post/Redirect/Get con resultado de una sola lectura: el <c>POST</c> llama al servicio, guarda el resultado (o el error y lo
/// escrito) y redirige al <c>GET</c>, que lo muestra y lo borra; recargar la página no repite la operación. Un envío repetido
/// de la misma sesión mientras el anterior sigue en curso se descarta. Valida vacíos en el orden de la pantalla (código de
/// cuenta, importe); si sale bien deja la tarjeta del movimiento y los campos vacíos.
/// </summary>
[ExigirSesion]
public class CuentaControlador(ContextosEmpleado contextos, ILogger<CuentaControlador> registro) : ControladorBase
{
    public const string CampoCuenta = "cuenta";
    public const string CampoImporte = "importe";

    [HttpGet("deposito")]
    public IActionResult Deposito() => Mostrar(TipoCuenta.Deposito);

    [HttpGet("retiro")]
    public IActionResult Retiro() => Mostrar(TipoCuenta.Retiro);

    [HttpPost("deposito")]
    public Task<IActionResult> DepositoAceptar([FromForm] string? cuenta, [FromForm] string? importe) =>
        Aceptar(TipoCuenta.Deposito, cuenta, importe);

    [HttpPost("retiro")]
    public Task<IActionResult> RetiroAceptar([FromForm] string? cuenta, [FromForm] string? importe) =>
        Aceptar(TipoCuenta.Retiro, cuenta, importe);

    private IActionResult Mostrar(TipoCuenta tipo) => View("Cuenta", TomarFlash<CuentaModelo>() ?? Inicial(tipo));

    private static CuentaModelo Inicial(TipoCuenta tipo) => tipo == TipoCuenta.Deposito
        ? new CuentaModelo(Textos.TituloDeposito, Textos.Depositar, "/deposito", "", "", null, null, null)
        : new CuentaModelo(Textos.TituloRetiro, Textos.Retirar, "/retiro", "", "", null, null, null);

    private async Task<IActionResult> Aceptar(TipoCuenta tipo, string? cuenta, string? importe)
    {
        CuentaModelo inicial = Inicial(tipo);
        ContextoEmpleado contexto = contextos.Obtener(HttpContext);
        if (!contexto.IniciarOperacion())
        {
            return Redirect("~" + inicial.Accion);   // envío repetido: se descarta
        }

        CuentaModelo modelo = inicial with { Cuenta = Texto(cuenta), Importe = Texto(importe) };
        try
        {
            if (Vacio(modelo.Cuenta))
            {
                modelo = modelo with { Error = Textos.CampoObligatorio(Textos.CodigoCuenta), Invalido = CampoCuenta };
            }
            else if (Vacio(modelo.Importe))
            {
                modelo = modelo with { Error = Textos.CampoObligatorio(Textos.Importe), Invalido = CampoImporte };
            }
            else if (tipo == TipoCuenta.Deposito)
            {
                var r = await contexto.Cuentas.DepositarAsync(modelo.Cuenta, modelo.Importe);
                modelo = inicial with
                {
                    Tarjeta = new DatosMovimiento(Textos.ExitoDeposito, true, r.Importe, r.SaldoAnterior, r.SaldoNuevo,
                        r.CodigoCuenta, r.NumeroMovimiento)
                };
            }
            else
            {
                var r = await contexto.Cuentas.RetirarAsync(modelo.Cuenta, modelo.Importe);
                modelo = inicial with
                {
                    Tarjeta = new DatosMovimiento(Textos.ExitoRetiro, false, r.Importe, r.SaldoAnterior, r.SaldoNuevo,
                        r.CodigoCuenta, r.NumeroMovimiento)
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
            registro.LogError(e, "Error inesperado en {Ruta}", inicial.Accion);
            modelo = modelo with { Error = Textos.ErrorInesperado };
        }
        finally
        {
            contexto.TerminarOperacion();
        }

        GuardarFlash(modelo);
        return Redirect("~" + inicial.Accion);
    }
}
