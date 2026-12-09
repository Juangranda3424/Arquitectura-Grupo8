using ec.edu.monster.dto;

namespace ec.edu.monster.api;

/// <summary>
/// Implementación REST de <see cref="IAutenticacionCliente"/>: <c>POST auth/login</c> con las credenciales en el cuerpo
/// (no emite token ni abre sesión en el servidor).
/// </summary>
public sealed class AutenticacionClienteApi : IAutenticacionCliente
{
    private readonly ITransporte _transporte;

    public AutenticacionClienteApi(ITransporte transporte)
    {
        _transporte = transporte;
    }

    /// <summary>Cliente listo para usar, hacia la URL de <see cref="ConfiguracionApi.UrlBase()"/>.</summary>
    public static IAutenticacionCliente Crear() => new AutenticacionClienteApi(TransporteHttp.Crear());

    public async Task<RespuestaLoginDto?> LoginAsync(string usuario, string clave) =>
        await TraductorApi.LlamarAsync<RespuestaLoginDto>(_transporte, "POST", "auth/login",
            TraductorApi.Cuerpo("usuario", usuario, "clave", clave), null);
}
