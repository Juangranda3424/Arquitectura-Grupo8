using ec.edu.monster.dto;
using ec.edu.monster.modelo;
using ec.edu.monster.api;

namespace ec.edu.monster.servicios;

/// <summary>
/// Consulta de movimientos de una cuenta. Los entrega en el orden del servidor (del más reciente al más antiguo).
/// </summary>
public class MovimientoServicio : ServicioConSesion
{
    private readonly IReporteCliente _cliente;

    public MovimientoServicio(IReporteCliente cliente, Sesion sesion) : base(sesion)
    {
        _cliente = cliente;
    }

    /// <exception cref="excepciones.ExcepcionServicio">
    /// Con el código y el mensaje del servidor si la consulta no se realizó (p. ej. cuenta inexistente),
    /// <c>RED</c> si no hay respuesta o <c>SRV-000</c> si es ilegible.
    /// </exception>
    public virtual async Task<RespuestaMovimientosDto> ConsultarAsync(string? codigoCuenta)
    {
        ExigirSesion();
        return Verificar(await _cliente.ObtenerMovimientosAsync(Texto(codigoCuenta), Sesion.Usuario!, Sesion.Clave!));
    }
}
