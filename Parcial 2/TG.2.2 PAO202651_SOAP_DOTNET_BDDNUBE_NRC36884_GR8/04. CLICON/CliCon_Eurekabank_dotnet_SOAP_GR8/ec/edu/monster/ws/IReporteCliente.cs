using ec.edu.monster.dto;

namespace ec.edu.monster.ws;

/// <summary>
/// Operaciones de <c>ServicioReporte</c> que usa el cliente.
/// </summary>
public interface IReporteCliente
{
    Task<RespuestaMovimientosDto?> ObtenerMovimientosAsync(string codigoCuenta, string usuarioEmpleado,
        string claveEmpleado);
}
