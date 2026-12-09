using ec.edu.monster.dto;

namespace ec.edu.monster.api;

/// <summary>
/// Operaciones de transacción que usa el cliente (depósito, retiro y transferencia). Los nombres y el orden de los
/// parámetros son los del contrato del servidor. Todos los valores son texto; las credenciales del empleado son
/// parámetros y es la implementación la que las envía en la cabecera <c>Authorization: Basic</c>.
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
