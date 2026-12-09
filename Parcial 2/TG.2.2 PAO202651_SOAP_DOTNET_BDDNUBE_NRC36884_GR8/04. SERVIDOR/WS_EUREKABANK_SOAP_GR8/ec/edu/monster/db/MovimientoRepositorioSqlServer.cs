using System.Data.Common;
using ec.edu.monster.dto;
using ec.edu.monster.modelo;
using Microsoft.Data.SqlClient;

namespace ec.edu.monster.db;

public class MovimientoRepositorioSqlServer : IMovimientoRepositorio
{
    private const string SqlUltimoNumero =
        "SELECT COALESCE(MAX(int_movinumero), 0) AS ultimo FROM movimiento WHERE chr_cuencodigo = @codigo";
    private const string SqlInsertar =
        "INSERT INTO movimiento (chr_cuencodigo, int_movinumero, dtt_movifecha, " +
        "chr_emplcodigo, chr_tipocodigo, dec_moviimporte, chr_cuenreferencia) " +
        "VALUES (@codigoCuenta, @numero, @fecha, @codigoEmpleado, @codigoTipo, @importe, @cuentaReferencia)";
    private const string SqlListarDetalle =
        "SELECT m.chr_cuencodigo, m.int_movinumero, m.dtt_movifecha, " +
        "tm.vch_tipodescripcion, tm.vch_tipoaccion, m.dec_moviimporte, " +
        "CONCAT(e.vch_emplpaterno, ' ', e.vch_emplnombre) AS empleado_nombre, " +
        "m.chr_cuenreferencia " +
        "FROM movimiento m " +
        "INNER JOIN tipomovimiento tm ON m.chr_tipocodigo = tm.chr_tipocodigo " +
        "INNER JOIN empleado e ON m.chr_emplcodigo = e.chr_emplcodigo " +
        "WHERE m.chr_cuencodigo = @codigo " +
        "ORDER BY m.dtt_movifecha DESC, m.int_movinumero DESC";

    public int ObtenerUltimoNumero(DbTransaction transaccion, string codigoCuenta)
    {
        using SqlCommand comando = ComandoSqlServer.Crear(transaccion, SqlUltimoNumero);
        comando.Parameters.Add(ComandoSqlServer.Char("@codigo", Cuenta.LongitudCodigo, codigoCuenta));
        using SqlDataReader lector = comando.ExecuteReader();
        return lector.Read() ? lector.GetInt32(lector.GetOrdinal("ultimo")) : 0;
    }

    public void Insertar(DbTransaction transaccion, Movimiento movimiento)
    {
        using SqlCommand comando = ComandoSqlServer.Crear(transaccion, SqlInsertar);
        comando.Parameters.Add(ComandoSqlServer.Char("@codigoCuenta", Cuenta.LongitudCodigo, movimiento.CodigoCuenta));
        comando.Parameters.Add(ComandoSqlServer.Entero("@numero", movimiento.Numero));
        comando.Parameters.Add(ComandoSqlServer.Fecha("@fecha", movimiento.Fecha));
        comando.Parameters.Add(ComandoSqlServer.Char("@codigoEmpleado", 4, movimiento.CodigoEmpleado));
        comando.Parameters.Add(ComandoSqlServer.Char("@codigoTipo", 3, movimiento.CodigoTipo));
        comando.Parameters.Add(ComandoSqlServer.Decimal("@importe", movimiento.Importe));
        comando.Parameters.Add(ComandoSqlServer.Char("@cuentaReferencia", Cuenta.LongitudCodigo, movimiento.CuentaReferencia));
        comando.ExecuteNonQuery();
    }

    public List<MovimientoDetalleRespuesta> ListarDetallePorCuenta(DbTransaction transaccion, string codigoCuenta)
    {
        var movimientos = new List<MovimientoDetalleRespuesta>();
        using SqlCommand comando = ComandoSqlServer.Crear(transaccion, SqlListarDetalle);
        comando.Parameters.Add(ComandoSqlServer.Char("@codigo", Cuenta.LongitudCodigo, codigoCuenta));
        using SqlDataReader lector = comando.ExecuteReader();
        while (lector.Read())
        {
            movimientos.Add(MapearDetalle(lector));
        }
        return movimientos;
    }

    private static MovimientoDetalleRespuesta MapearDetalle(SqlDataReader lector)
    {
        int ordinalReferencia = lector.GetOrdinal("chr_cuenreferencia");
        return new MovimientoDetalleRespuesta(
            lector.GetString(lector.GetOrdinal("chr_cuencodigo")),
            lector.GetInt32(lector.GetOrdinal("int_movinumero")),
            DateOnly.FromDateTime(lector.GetDateTime(lector.GetOrdinal("dtt_movifecha"))),
            lector.GetString(lector.GetOrdinal("vch_tipodescripcion")),
            lector.GetString(lector.GetOrdinal("vch_tipoaccion")),
            lector.GetDecimal(lector.GetOrdinal("dec_moviimporte")),
            lector.GetString(lector.GetOrdinal("empleado_nombre")),
            lector.IsDBNull(ordinalReferencia) ? null : lector.GetString(ordinalReferencia));
    }
}
