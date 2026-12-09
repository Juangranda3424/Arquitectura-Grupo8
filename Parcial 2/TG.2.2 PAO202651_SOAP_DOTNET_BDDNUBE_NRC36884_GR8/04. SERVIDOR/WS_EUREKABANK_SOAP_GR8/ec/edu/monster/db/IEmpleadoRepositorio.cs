using System.Data.Common;
using ec.edu.monster.modelo;

namespace ec.edu.monster.db;

/// <summary>
/// Persistencia de empleados.
/// </summary>
public interface IEmpleadoRepositorio
{
    /// <summary>
    /// Busca al empleado cuyo usuario y clave coinciden exactamente (la clave distingue mayúsculas).
    /// </summary>
    Empleado? BuscarPorCredenciales(DbTransaction transaccion, string usuario, string clave);
}
