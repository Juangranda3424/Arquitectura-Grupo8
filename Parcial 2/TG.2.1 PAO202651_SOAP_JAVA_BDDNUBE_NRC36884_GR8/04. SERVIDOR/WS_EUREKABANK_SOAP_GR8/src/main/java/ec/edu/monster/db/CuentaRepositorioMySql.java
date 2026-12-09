package ec.edu.monster.db;

import ec.edu.monster.modelo.Cuenta;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@ApplicationScoped
public class CuentaRepositorioMySql implements CuentaRepositorio {

    private static final String SQL_POR_CODIGO =
            "SELECT chr_cuencodigo, chr_monecodigo, dec_cuensaldo, vch_cuenestado, "
            + "int_cuencontmov FROM cuenta WHERE chr_cuencodigo = ?";
    private static final String SQL_POR_CODIGO_PARA_ACTUALIZAR = SQL_POR_CODIGO + " FOR UPDATE";
    private static final String SQL_ACTUALIZAR_SALDO =
            "UPDATE cuenta SET dec_cuensaldo = ?, int_cuencontmov = ? WHERE chr_cuencodigo = ?";

    @Override
    public Optional<Cuenta> buscarPorCodigo(Connection conexion, String codigo) throws SQLException {
        return buscar(conexion, SQL_POR_CODIGO, codigo);
    }

    @Override
    public Optional<Cuenta> buscarPorCodigoParaActualizar(Connection conexion, String codigo)
            throws SQLException {
        return buscar(conexion, SQL_POR_CODIGO_PARA_ACTUALIZAR, codigo);
    }

    @Override
    public void actualizarSaldo(Connection conexion, String codigo, BigDecimal saldo,
            int contadorMovimientos) throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_SALDO)) {
            ps.setBigDecimal(1, saldo);
            ps.setInt(2, contadorMovimientos);
            ps.setString(3, codigo);
            ps.executeUpdate();
        }
    }

    private Optional<Cuenta> buscar(Connection conexion, String sql, String codigo)
            throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    private Cuenta mapear(ResultSet rs) throws SQLException {
        return new Cuenta(
                rs.getString("chr_cuencodigo"),
                rs.getString("chr_monecodigo"),
                rs.getBigDecimal("dec_cuensaldo"),
                rs.getString("vch_cuenestado"),
                rs.getInt("int_cuencontmov"));
    }
}
