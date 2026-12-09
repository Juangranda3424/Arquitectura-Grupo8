using ec.edu.monster.dto;

namespace ec.edu.monster.api;

/// <summary>
/// Operaciones de reporte que usa el cliente (<c>GET cuentas/{codigo}/movimientos</c>).
/// </summary>
public interface IReporteCliente
{
    Task<RespuestaMovimientosDto?> ObtenerMovimientosAsync(string codigoCuenta, string usuarioEmpleado,
        string claveEmpleado);
}
