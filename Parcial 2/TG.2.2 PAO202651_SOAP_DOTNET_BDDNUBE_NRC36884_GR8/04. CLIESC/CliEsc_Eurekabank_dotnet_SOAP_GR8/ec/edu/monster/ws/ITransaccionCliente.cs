using ec.edu.monster.dto;

namespace ec.edu.monster.ws;

/// <summary>
/// Operaciones de <c>ServicioTransaccion</c> que usa el cliente. Los nombres y el orden de los parámetros son los del
/// contrato del servidor. Todos los valores son texto; ninguna operación pide la clave de la cuenta.
/// </summary>
public interface ITransaccionCliente
{
    Task<RespuestaDepositoDto?> RealizarDepositoAsync(string codigoCuenta, string importe, string usuarioEmpleado,
        string claveEmpleado);

    Task<RespuestaRetiroDto?> RealizarRetiroAsync(string codigoCuenta, string importe, string usuarioEmpleado,
        string claveEmpleado);

    Task<RespuestaTransferenciaDto?> RealizarTransferenciaAsync(string cuentaOrigen, string cuentaDestino,
        string importe, string usuarioEmpleado, string claveEmpleado);
}
