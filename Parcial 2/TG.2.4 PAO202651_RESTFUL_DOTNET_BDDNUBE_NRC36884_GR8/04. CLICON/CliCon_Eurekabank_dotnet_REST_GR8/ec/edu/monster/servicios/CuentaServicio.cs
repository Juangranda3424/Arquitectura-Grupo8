using ec.edu.monster.dto;
using ec.edu.monster.modelo;
using ec.edu.monster.api;

namespace ec.edu.monster.servicios;

/// <summary>
/// Depósito, retiro y transferencia. Cada operación recibe solo la(s) cuenta(s) y el importe tal como los escribió el
/// usuario: aquí se preparan (recorte y punto decimal), se agregan las credenciales del empleado de la sesión y se
/// verifica la envoltura. Los formatos y las reglas de negocio las valida el servidor y se muestra su mensaje.
/// <para>
/// Cada método lanza <see cref="excepciones.ExcepcionServicio"/> con el código y el mensaje del servidor si la
/// operación no se realizó, <c>RED</c> si no hay respuesta o <c>SRV-000</c> si es ilegible.
/// </para>
/// </summary>
public class CuentaServicio : ServicioConSesion
{
    private readonly ITransaccionCliente _cliente;

    public CuentaServicio(ITransaccionCliente cliente, Sesion sesion) : base(sesion)
    {
        _cliente = cliente;
    }

    public virtual async Task<RespuestaDepositoDto> DepositarAsync(string? codigoCuenta, string? importe)
    {
        ExigirSesion();
        return Verificar(await _cliente.RealizarDepositoAsync(Texto(codigoCuenta), Importe(importe),
            Sesion.Usuario!, Sesion.Clave!));
    }

    public virtual async Task<RespuestaRetiroDto> RetirarAsync(string? codigoCuenta, string? importe)
    {
        ExigirSesion();
        return Verificar(await _cliente.RealizarRetiroAsync(Texto(codigoCuenta), Importe(importe),
            Sesion.Usuario!, Sesion.Clave!));
    }

    public virtual async Task<RespuestaTransferenciaDto> TransferirAsync(string? cuentaOrigen, string? cuentaDestino,
        string? importe)
    {
        ExigirSesion();
        return Verificar(await _cliente.RealizarTransferenciaAsync(Texto(cuentaOrigen), Texto(cuentaDestino),
            Importe(importe), Sesion.Usuario!, Sesion.Clave!));
    }
}
