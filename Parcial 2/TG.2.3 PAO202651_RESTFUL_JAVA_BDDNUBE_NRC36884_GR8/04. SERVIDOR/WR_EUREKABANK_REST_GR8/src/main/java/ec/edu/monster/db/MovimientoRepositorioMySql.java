package ec.edu.monster.db;

import ec.edu.monster.dto.MovimientoDetalleRespuesta;
import ec.edu.monster.modelo.Movimiento;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class MovimientoRepositorioMySql implements MovimientoRepositorio {

    private static final String SQL_ULTIMO_NUMERO =
            "SELECT COALESCE(MAX(int_movinumero), 0) AS ultimo FROM movimiento "
            + "WHERE chr_cuencodigo = ?";
    private static final String SQL_INSERTAR =
            "INSERT INTO movimiento (chr_cuencodigo, int_movinumero, dtt_movifecha, "
            + "chr_emplcodigo, chr_tipocodigo, dec_moviimporte, chr_cuenreferencia) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_LISTAR_DETALLE =
            "SELECT m.chr_cuencodigo, m.int_movinumero, m.dtt_movifecha, "
            + "tm.vch_tipodescripcion, tm.vch_tipoaccion, m.dec_moviimporte, "
            + "CONCAT(e.vch_emplpaterno, ' ', e.vch_emplnombre) AS empleado_nombre, "
            + "m.chr_cuenreferencia "
            + "FROM movimiento m "
            + "INNER JOIN tipomovimiento tm ON m.chr_tipocodigo = tm.chr_tipocodigo "
            + "INNER JOIN empleado e ON m.chr_emplcodigo = e.chr_emplcodigo "
            + "WHERE m.chr_cuencodigo = ? "
            + "ORDER BY m.dtt_movifecha DESC, m.int_movinumero DESC";

    @Override
    public int obtenerUltimoNumero(Connection conexion, String codigoCuenta) throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement(SQL_ULTIMO_NUMERO)) {
            ps.setString(1, codigoCuenta);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("ultimo") : 0;
            }
        }
    }

    @Override
    public void insertar(Connection conexion, Movimiento movimiento) throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, movimiento.codigoCuenta());
            ps.setInt(2, movimiento.numero());
            ps.setDate(3, Date.valueOf(movimiento.fecha()));
            ps.setString(4, movimiento.codigoEmpleado());
            ps.setString(5, movimiento.codigoTipo());
            ps.setBigDecimal(6, movimiento.importe());
            if (movimiento.cuentaReferencia() == null) {
                ps.setNull(7, Types.CHAR);
            } else {
                ps.setString(7, movimiento.cuentaReferencia());
            }
            ps.executeUpdate();
        }
    }

    @Override
    public List<MovimientoDetalleRespuesta> listarDetallePorCuenta(Connection conexion,
            String codigoCuenta) throws SQLException {
        List<MovimientoDetalleRespuesta> movimientos = new ArrayList<>();
        try (PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR_DETALLE)) {
            ps.setString(1, codigoCuenta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    movimientos.add(mapearDetalle(rs));
                }
            }
        }
        return movimientos;
    }

    private MovimientoDetalleRespuesta mapearDetalle(ResultSet rs) throws SQLException {
        return new MovimientoDetalleRespuesta(
                rs.getString("chr_cuencodigo"),
                rs.getInt("int_movinumero"),
                rs.getDate("dtt_movifecha").toLocalDate(),
                rs.getString("vch_tipodescripcion"),
                rs.getString("vch_tipoaccion"),
                rs.getBigDecimal("dec_moviimporte"),
                rs.getString("empleado_nombre"),
                rs.getString("chr_cuenreferencia"));
    }
}
