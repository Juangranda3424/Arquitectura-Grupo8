using ec.edu.monster.dto;

namespace ec.edu.monster.ws;

/// <summary>
/// Operaciones de <c>ServicioAutenticacion</c> que usa el cliente. Es lo único que ven los servicios: no conocen
/// los tipos generados ni el protocolo. Los fallos de red llegan como <c>ExcepcionServicio</c> con código <c>RED</c>.
/// </summary>
public interface IAutenticacionCliente
{
    Task<RespuestaLoginDto?> LoginAsync(string usuario, string clave);
}
