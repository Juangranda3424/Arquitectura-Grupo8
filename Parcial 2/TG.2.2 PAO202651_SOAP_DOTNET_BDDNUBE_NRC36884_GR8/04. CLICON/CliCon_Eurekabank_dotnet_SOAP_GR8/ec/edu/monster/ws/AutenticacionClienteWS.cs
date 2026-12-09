using System.ServiceModel;
using ec.edu.monster.dto;
using ec.edu.monster.ws.generado.autenticacion;

namespace ec.edu.monster.ws;

/// <summary>
/// Implementación SOAP de <see cref="IAutenticacionCliente"/>: envuelve el proxy que genera dotnet-svcutil, copia la
/// respuesta generada a un DTO propio y traduce los fallos de red a <c>RED</c>. Ningún tipo generado sale de aquí.
/// </summary>
public sealed class AutenticacionClienteWS : IAutenticacionCliente
{
    private readonly Func<ServicioAutenticacionClient> _crearProxy;

    public AutenticacionClienteWS(Func<ServicioAutenticacionClient> crearProxy)
    {
        _crearProxy = crearProxy;
    }

    /// <summary>Cliente listo para usar: URL completa configurada y tiempos límite.</summary>
    public static IAutenticacionCliente Crear()
    {
        string url = ConfiguracionServicio.UrlAutenticacion();
        return new AutenticacionClienteWS(() =>
            new ServicioAutenticacionClient(ConfiguracionServicio.CrearBinding(url), new EndpointAddress(url)));
    }

    public Task<RespuestaLoginDto?> LoginAsync(string usuario, string clave) =>
        TraductorRed.LlamarAsync(_crearProxy, async proxy => Convertir(await proxy.loginAsync(usuario, clave)));

    internal static RespuestaLoginDto? Convertir(RespuestaLogin? r)
    {
        if (r is null)
        {
            return null;
        }
        return new RespuestaLoginDto
        {
            Estado = r.estado,
            Codigo = r.codigo,
            Mensaje = r.mensaje,
            CodigoEmpleado = r.codigoEmpleado,
            Paterno = r.paterno,
            Materno = r.materno,
            Nombre = r.nombre,
            Ciudad = r.ciudad,
            Direccion = r.direccion,
            Usuario = r.usuario
        };
    }
}
