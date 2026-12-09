using System.Data.Common;
using ec.edu.monster.modelo;
using Microsoft.Data.SqlClient;

namespace ec.edu.monster.db;

public class CuentaRepositorioSqlServer : ICuentaRepositorio
{
    private const string SqlCampos =
        "SELECT chr_cuencodigo, chr_monecodigo, dec_cuensaldo, vch_cuenestado, int_cuencontmov FROM cuenta";
    private const string SqlPorCodigo = SqlCampos + " WHERE chr_cuencodigo = @codigo";
    private const string SqlPorCodigoParaActualizar =
        SqlCampos + " WITH (UPDLOCK, ROWLOCK) WHERE chr_cuencodigo = @codigo";
    private const string SqlActualizarSaldo =
        "UPDATE cuenta SET dec_cuensaldo = @saldo, int_cuencontmov = @contador WHERE chr_cuencodigo = @codigo";

    public Cuenta? BuscarPorCodigo(DbTransaction transaccion, string codigo) =>
        Buscar(transaccion, SqlPorCodigo, codigo);

    public Cuenta? BuscarPorCodigoParaActualizar(DbTransaction transaccion, string codigo) =>
        Buscar(transaccion, SqlPorCodigoParaActualizar, codigo);

    public void ActualizarSaldo(DbTransaction transaccion, string codigo, decimal saldo, int contadorMovimientos)
    {
        using SqlCommand comando = ComandoSqlServer.Crear(transaccion, SqlActualizarSaldo);
        comando.Parameters.Add(ComandoSqlServer.Decimal("@saldo", saldo));
        comando.Parameters.Add(ComandoSqlServer.Entero("@contador", contadorMovimientos));
        comando.Parameters.Add(ComandoSqlServer.Char("@codigo", Cuenta.LongitudCodigo, codigo));
        comando.ExecuteNonQuery();
    }

    private static Cuenta? Buscar(DbTransaction transaccion, string sql, string codigo)
    {
        using SqlCommand comando = ComandoSqlServer.Crear(transaccion, sql);
        comando.Parameters.Add(ComandoSqlServer.Char("@codigo", Cuenta.LongitudCodigo, codigo));
        using SqlDataReader lector = comando.ExecuteReader();
        return lector.Read() ? Mapear(lector) : null;
    }

    private static Cuenta Mapear(SqlDataReader lector) => new(
        lector.GetString(lector.GetOrdinal("chr_cuencodigo")),
        lector.GetString(lector.GetOrdinal("chr_monecodigo")),
        lector.GetDecimal(lector.GetOrdinal("dec_cuensaldo")),
        lector.GetString(lector.GetOrdinal("vch_cuenestado")),
        lector.GetInt32(lector.GetOrdinal("int_cuencontmov")));
}
