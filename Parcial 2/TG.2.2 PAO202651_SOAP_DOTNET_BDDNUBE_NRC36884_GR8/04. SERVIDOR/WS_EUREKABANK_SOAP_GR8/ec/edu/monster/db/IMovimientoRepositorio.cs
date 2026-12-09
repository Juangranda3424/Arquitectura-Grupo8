using System.Data.Common;
using ec.edu.monster.dto;
using ec.edu.monster.modelo;

namespace ec.edu.monster.db;

/// <summary>
/// Persistencia de movimientos.
/// </summary>
public interface IMovimientoRepositorio
{
    /// <summary>
    /// Mayor número de movimiento de la cuenta, o 0 si todavía no tiene ninguno.
    /// </summary>
    int ObtenerUltimoNumero(DbTransaction transaccion, string codigoCuenta);

    void Insertar(DbTransaction transaccion, Movimiento movimiento);

    /// <summary>
    /// Movimientos de la cuenta, del más reciente al más antiguo: por fecha descendente y,
    /// dentro de una misma fecha, por número de movimiento descendente.
    /// </summary>
    List<MovimientoDetalleRespuesta> ListarDetallePorCuenta(DbTransaction transaccion, string codigoCuenta);
}
