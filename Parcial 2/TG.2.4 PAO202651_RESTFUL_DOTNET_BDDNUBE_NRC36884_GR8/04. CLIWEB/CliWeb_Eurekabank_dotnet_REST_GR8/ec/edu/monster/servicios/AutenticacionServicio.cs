using ec.edu.monster.dto;
using ec.edu.monster.modelo;
using ec.edu.monster.api;

namespace ec.edu.monster.servicios;

/// <summary>
/// Los métodos públicos son <c>virtual</c> para poder sustituirlos con Moq en las pruebas de los controladores.
/// Inicio y cierre de sesión del empleado. El servidor no emite token: valida el usuario y la clave en cada operación,
/// por eso, si el login es correcto, la sesión conserva ambos para reenviarlos.
/// </summary>
public class AutenticacionServicio : ServicioConSesion
{
    private readonly IAutenticacionCliente _cliente;

    public AutenticacionServicio(IAutenticacionCliente cliente, Sesion sesion) : base(sesion)
    {
        _cliente = cliente;
    }

    /// <summary>
    /// Autentica al empleado. Si es correcto, inicia la sesión con sus datos y devuelve la respuesta.
    /// </summary>
    /// <exception cref="excepciones.ExcepcionServicio">
    /// Con el código y el mensaje del servidor si las credenciales no son válidas, <c>RED</c> si no hay respuesta
    /// o <c>SRV-000</c> si es ilegible.
    /// </exception>
    public virtual async Task<RespuestaLoginDto> IniciarSesionAsync(string? usuario, string? clave)
    {
        string usuarioLimpio = Texto(usuario);
        string claveLimpia = Texto(clave);
        RespuestaLoginDto respuesta = Verificar(await _cliente.LoginAsync(usuarioLimpio, claveLimpia));
        Sesion.Iniciar(usuarioLimpio, claveLimpia, respuesta.CodigoEmpleado, respuesta.Nombre,
            respuesta.Paterno, respuesta.Materno);
        return respuesta;
    }

    public virtual void CerrarSesion() => Sesion.Limpiar();
}
