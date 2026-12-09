using ec.edu.monster.dto;

namespace ec.edu.monster.api;

/// <summary>
/// Implementación REST de <see cref="ITransaccionCliente"/>. Las credenciales del empleado son parámetros de la interfaz
/// y aquí viajan en <c>Authorization: Basic</c>, por petición; nunca en la URL ni en el cuerpo.
/// <list type="bullet">
/// <item><c>POST cuentas/{codigo}/depositos</c> y <c>…/retiros</c>, con <c>importe</c> en el cuerpo.</item>
/// <item><c>POST cuentas/{origen}/transferencias</c>, con <c>cuentaDestino</c> e <c>importe</c> en el cuerpo.</item>
/// </list>
/// </summary>
public sealed class TransaccionClienteApi : ITransaccionCliente
{
    private readonly ITransporte _transporte;

    public TransaccionClienteApi(ITransporte transporte)
    {
        _transporte = transporte;
    }

    /// <summary>Cliente listo para usar, hacia la URL de <see cref="ConfiguracionApi.UrlBase()"/>.</summary>
    public static ITransaccionCliente Crear() => new TransaccionClienteApi(TransporteHttp.Crear());

    public async Task<RespuestaDepositoDto?> RealizarDepositoAsync(string codigoCuenta, string importe,
        string usuarioEmpleado, string claveEmpleado) =>
        await TraductorApi.LlamarAsync<RespuestaDepositoDto>(_transporte, "POST",
            "cuentas/" + TraductorApi.Codificar(codigoCuenta) + "/depositos",
            TraductorApi.Cuerpo("importe", importe),
            TraductorApi.AutorizacionBasic(usuarioEmpleado, claveEmpleado));

    public async Task<RespuestaRetiroDto?> RealizarRetiroAsync(string codigoCuenta, string importe,
        string usuarioEmpleado, string claveEmpleado) =>
        await TraductorApi.LlamarAsync<RespuestaRetiroDto>(_transporte, "POST",
            "cuentas/" + TraductorApi.Codificar(codigoCuenta) + "/retiros",
            TraductorApi.Cuerpo("importe", importe),
            TraductorApi.AutorizacionBasic(usuarioEmpleado, claveEmpleado));

    public async Task<RespuestaTransferenciaDto?> RealizarTransferenciaAsync(string cuentaOrigen, string cuentaDestino,
        string importe, string usuarioEmpleado, string claveEmpleado) =>
        await TraductorApi.LlamarAsync<RespuestaTransferenciaDto>(_transporte, "POST",
            "cuentas/" + TraductorApi.Codificar(cuentaOrigen) + "/transferencias",
            TraductorApi.Cuerpo("cuentaDestino", cuentaDestino, "importe", importe),
            TraductorApi.AutorizacionBasic(usuarioEmpleado, claveEmpleado));
}
