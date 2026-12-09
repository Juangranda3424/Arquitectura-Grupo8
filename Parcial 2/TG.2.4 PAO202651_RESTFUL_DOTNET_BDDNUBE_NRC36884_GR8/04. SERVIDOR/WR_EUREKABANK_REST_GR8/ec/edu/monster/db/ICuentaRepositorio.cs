using System.Data.Common;
using ec.edu.monster.modelo;

namespace ec.edu.monster.db;

/// <summary>
/// Persistencia de cuentas.
/// </summary>
public interface ICuentaRepositorio
{
    Cuenta? BuscarPorCodigo(DbTransaction transaccion, string codigo);

    /// <summary>
    /// Igual que <see cref="BuscarPorCodigo"/>, pero bloquea la fila hasta que termine la transacción.
    /// </summary>
    Cuenta? BuscarPorCodigoParaActualizar(DbTransaction transaccion, string codigo);

    void ActualizarSaldo(DbTransaction transaccion, string codigo, decimal saldo, int contadorMovimientos);
}
