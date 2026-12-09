using ec.edu.monster.api;
using ec.edu.monster.api.contrato;
using ec.edu.monster.dto;
using ec.edu.monster.mashup.api.contrato;
using ec.edu.monster.mashup.controlador;
using ec.edu.monster.mashup.modelo;

namespace ec.edu.monster.mashup.api;

/// <summary>Apoyo común de los recursos del Mashup: credenciales Basic y envoltura de la respuesta.</summary>
public static class RespuestasMashup
{
    /// <summary>Ejecuta con las credenciales de la cabecera, o responde AUTH-001 si no las hay.</summary>
    public static RespuestasHttp ConAcceso<T>(HttpRequest peticion, Func<Acceso, Resultado<T>> operacion) =>
        De(CredencialesBasic.ConCredenciales(peticion.Headers.Authorization.FirstOrDefault(),
            c => operacion(new Acceso(c.Usuario, c.Clave, Origen(peticion)))));

    public static RespuestasHttp De<T>(Resultado<T> resultado)
    {
        var respuesta = new RespuestaMashup { Datos = resultado.Datos };
        respuesta.AplicarEnvoltura(resultado.Estado.ToString(), resultado.Codigo, resultado.Mensaje);
        return RespuestasHttp.De(respuesta);
    }

    /// <summary>Dirección de la conexión, que el cliente no puede alterar; se usa en el control de intentos.</summary>
    public static string Origen(HttpRequest peticion) =>
        peticion.HttpContext.Connection.RemoteIpAddress?.ToString() ?? "desconocido";
}

public class AutenticacionMashupRecurso(MashupControlador controlador)
{
    public async Task<IResult> Login(HttpRequest peticion)
    {
        var json = CuerpoJson.Leer(await CuerpoPeticion.LeerTexto(peticion));
        return RespuestasMashup.De(controlador.Login(
            json.Texto("usuario"), json.Texto("clave"), RespuestasMashup.Origen(peticion)));
    }

    public IResult Perfil(HttpRequest peticion) => RespuestasMashup.ConAcceso(peticion, controlador.Perfil);
}

public class CuentaMashupRecurso(MashupControlador controlador)
{
    public IResult Cuentas(HttpRequest peticion) => RespuestasMashup.ConAcceso(peticion, controlador.Cuentas);

    public IResult Movimientos(string idCuenta, HttpRequest peticion) =>
        RespuestasMashup.ConAcceso(peticion, a => controlador.Movimientos(a, idCuenta));

    public async Task<IResult> Depositar(string idCuenta, HttpRequest peticion)
    {
        var json = CuerpoJson.Leer(await CuerpoPeticion.LeerTexto(peticion));
        return RespuestasMashup.ConAcceso(peticion, a => controlador.Depositar(a, idCuenta, json.Texto("valor")));
    }

    public async Task<IResult> Retirar(string idCuenta, HttpRequest peticion)
    {
        var json = CuerpoJson.Leer(await CuerpoPeticion.LeerTexto(peticion));
        return RespuestasMashup.ConAcceso(peticion, a => controlador.Retirar(a, idCuenta, json.Texto("valor")));
    }
}

public static class RutasMashup
{
    public static void Mapear(IEndpointRouteBuilder rutas)
    {
        RouteGroupBuilder api = rutas.MapGroup(ConvencionRest.Prefijo + "/mashup");

        api.MapPost("auth/login", (AutenticacionMashupRecurso r, HttpRequest p) => r.Login(p));
        api.MapGet("auth/perfil", (AutenticacionMashupRecurso r, HttpRequest p) => r.Perfil(p));
        api.MapGet("cuentas", (CuentaMashupRecurso r, HttpRequest p) => r.Cuentas(p));
        api.MapGet("cuentas/{idCuenta}/movimientos",
            (CuentaMashupRecurso r, string idCuenta, HttpRequest p) => r.Movimientos(idCuenta, p));
        api.MapPost("cuentas/{idCuenta}/depositos",
            (CuentaMashupRecurso r, string idCuenta, HttpRequest p) => r.Depositar(idCuenta, p));
        api.MapPost("cuentas/{idCuenta}/retiros",
            (CuentaMashupRecurso r, string idCuenta, HttpRequest p) => r.Retirar(idCuenta, p));

        api.MapGet("consultas/conversion", (ConsultaMashupRecurso r, HttpRequest p) => r.Conversion(p));
        api.MapGet("consultas/agencias", (ConsultaMashupRecurso r, HttpRequest p) => r.Agencias(p));

        api.MapGet("comercios", (ComercioMashupRecurso r, HttpRequest p) => r.Comercios(p));
        api.MapPost("comercios", (ComercioMashupRecurso r, HttpRequest p) => r.Registrar(p));
        api.MapPost("comercios/{idComercio}/qr",
            (ComercioMashupRecurso r, string idComercio, HttpRequest p) => r.GenerarQR(idComercio, p));
        api.MapGet("comercios/qr/{idQr}",
            (ComercioMashupRecurso r, string idQr, HttpRequest p) => r.ObtenerQR(idQr, p));

        api.MapGet("pagos/comercio", (PagoMashupRecurso r, HttpRequest p) => r.Comercio(p));
        api.MapPost("pagos", (PagoMashupRecurso r, HttpRequest p) => r.Pagar(p));
        api.MapGet("pagos/historial", (PagoMashupRecurso r, HttpRequest p) => r.Historial(p));
        api.MapGet("pagos/{referencia}",
            (PagoMashupRecurso r, string referencia, HttpRequest p) => r.Comprobante(referencia, p));
    }
}
