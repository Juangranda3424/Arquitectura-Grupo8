using ec.edu.monster.dto;

namespace ec.edu.monster.api;

/// <summary>
/// Implementación REST de <see cref="IReporteCliente"/>: <c>GET cuentas/{codigo}/movimientos</c>, sin cuerpo y con las
/// credenciales del empleado en <c>Authorization: Basic</c>.
/// </summary>
public sealed class ReporteClienteApi : IReporteCliente
{
    private readonly ITransporte _transporte;

    public ReporteClienteApi(ITransporte transporte)
    {
        _transporte = transporte;
    }

    /// <summary>Cliente listo para usar, hacia la URL de <see cref="ConfiguracionApi.UrlBase()"/>.</summary>
    public static IReporteCliente Crear() => new ReporteClienteApi(TransporteHttp.Crear());

    public async Task<RespuestaMovimientosDto?> ObtenerMovimientosAsync(string codigoCuenta, string usuarioEmpleado,
        string claveEmpleado) =>
        await TraductorApi.LlamarAsync<RespuestaMovimientosDto>(_transporte, "GET",
            "cuentas/" + TraductorApi.Codificar(codigoCuenta) + "/movimientos", null,
            TraductorApi.AutorizacionBasic(usuarioEmpleado, claveEmpleado));
}
