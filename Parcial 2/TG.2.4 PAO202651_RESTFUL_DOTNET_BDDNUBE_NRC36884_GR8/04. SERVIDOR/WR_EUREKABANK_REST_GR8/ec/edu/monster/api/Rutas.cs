using ec.edu.monster.api.contrato;

namespace ec.edu.monster.api;

public static class Rutas
{
    public static void Mapear(IEndpointRouteBuilder rutas)
    {
        RouteGroupBuilder api = rutas.MapGroup(ConvencionRest.Prefijo);

        api.MapPost("auth/login",
            (AutenticacionRecurso r, HttpRequest p) => r.Login(p));
        api.MapPost("cuentas/{codigoCuenta}/depositos",
            (CuentaRecurso r, string codigoCuenta, HttpRequest p) => r.RealizarDeposito(codigoCuenta, p));
        api.MapPost("cuentas/{codigoCuenta}/retiros",
            (CuentaRecurso r, string codigoCuenta, HttpRequest p) => r.RealizarRetiro(codigoCuenta, p));
        api.MapPost("cuentas/{cuentaOrigen}/transferencias",
            (CuentaRecurso r, string cuentaOrigen, HttpRequest p) => r.RealizarTransferencia(cuentaOrigen, p));
        api.MapGet("cuentas/{codigoCuenta}/movimientos",
            (CuentaRecurso r, string codigoCuenta, HttpRequest p) => r.ObtenerMovimientos(codigoCuenta, p));
    }
}
