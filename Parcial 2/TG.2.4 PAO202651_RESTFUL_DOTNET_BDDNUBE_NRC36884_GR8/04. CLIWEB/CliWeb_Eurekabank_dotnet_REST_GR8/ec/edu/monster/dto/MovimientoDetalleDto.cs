namespace ec.edu.monster.dto;

/// <summary>
/// Un movimiento de la lista de <see cref="RespuestaMovimientosDto"/>. La cuenta de referencia es opcional
/// (solo existe en las transferencias): es <c>null</c> cuando no aplica.
/// </summary>
public class MovimientoDetalleDto
{
    public string? CodigoCuenta { get; set; }
    public string? NumeroMovimiento { get; set; }
    public string? Fecha { get; set; }
    public string? TipoMovimiento { get; set; }
    public string? Accion { get; set; }
    public string? Importe { get; set; }
    public string? EmpleadoNombre { get; set; }
    public string? CuentaReferencia { get; set; }
}
