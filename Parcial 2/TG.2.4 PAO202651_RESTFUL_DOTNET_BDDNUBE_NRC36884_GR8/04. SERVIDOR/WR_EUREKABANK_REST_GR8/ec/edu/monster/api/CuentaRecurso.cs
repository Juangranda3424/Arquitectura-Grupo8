using ec.edu.monster.controlador;
using static ec.edu.monster.api.CredencialesBasic;

namespace ec.edu.monster.api;

public class CuentaRecurso
{
    private readonly CuentaControlador _cuentaControlador;
    private readonly MovimientoControlador _movimientoControlador;

    public CuentaRecurso(CuentaControlador cuentaControlador, MovimientoControlador movimientoControlador)
    {
        _cuentaControlador = cuentaControlador;
        _movimientoControlador = movimientoControlador;
    }

    public async Task<IResult> RealizarDeposito(string codigoCuenta, HttpRequest peticion)
    {
        var json = CuerpoJson.Leer(await CuerpoPeticion.LeerTexto(peticion));
        return RespuestasHttp.De(CuentaMapeador.ARespuestaDeposito(ConCredenciales(Autorizacion(peticion),
            c => _cuentaControlador.Depositar(codigoCuenta, json.Texto("importe"), c.Usuario, c.Clave))));
    }

    public async Task<IResult> RealizarRetiro(string codigoCuenta, HttpRequest peticion)
    {
        var json = CuerpoJson.Leer(await CuerpoPeticion.LeerTexto(peticion));
        return RespuestasHttp.De(CuentaMapeador.ARespuestaRetiro(ConCredenciales(Autorizacion(peticion),
            c => _cuentaControlador.Retirar(codigoCuenta, json.Texto("importe"), c.Usuario, c.Clave))));
    }

    /// <summary><c>cuentaOrigen</c> es la cuenta de origen (ruta); el destino viaja en el cuerpo.</summary>
    public async Task<IResult> RealizarTransferencia(string cuentaOrigen, HttpRequest peticion)
    {
        var json = CuerpoJson.Leer(await CuerpoPeticion.LeerTexto(peticion));
        return RespuestasHttp.De(CuentaMapeador.ARespuestaTransferencia(ConCredenciales(Autorizacion(peticion),
            c => _cuentaControlador.Transferir(cuentaOrigen, json.Texto("cuentaDestino"),
                json.Texto("importe"), c.Usuario, c.Clave))));
    }

    public IResult ObtenerMovimientos(string codigoCuenta, HttpRequest peticion) =>
        RespuestasHttp.De(MovimientoMapeador.ARespuestaMovimientos(ConCredenciales(Autorizacion(peticion),
            c => _movimientoControlador.ObtenerMovimientos(codigoCuenta, c.Usuario, c.Clave))));

    private static string? Autorizacion(HttpRequest peticion) =>
        peticion.Headers.Authorization.Count == 0 ? null : peticion.Headers.Authorization[0];
}
