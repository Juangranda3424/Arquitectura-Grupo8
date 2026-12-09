using ec.edu.monster.dto;

namespace ec.edu.monster.api;

/// <summary>
/// Operaciones de autenticación que usa el cliente (<c>POST auth/login</c>). Es lo único que ven los servicios: no
/// conocen HTTP ni JSON. Los fallos de red llegan como <c>ExcepcionServicio</c> con código <c>RED</c>.
/// </summary>
public interface IAutenticacionCliente
{
    Task<RespuestaLoginDto?> LoginAsync(string usuario, string clave);
}
