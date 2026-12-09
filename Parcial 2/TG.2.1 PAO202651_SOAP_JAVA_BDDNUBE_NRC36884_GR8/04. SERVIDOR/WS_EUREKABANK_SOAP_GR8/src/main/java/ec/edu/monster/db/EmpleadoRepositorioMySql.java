package ec.edu.monster.db;

import ec.edu.monster.modelo.Empleado;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@ApplicationScoped
public class EmpleadoRepositorioMySql implements EmpleadoRepositorio {

    private static final String SQL_POR_USUARIO =
            "SELECT e.chr_emplcodigo, e.vch_emplpaterno, e.vch_emplmaterno, e.vch_emplnombre, "
            + "e.vch_emplciudad, e.vch_empldireccion, u.vch_emplusuario, u.vch_emplclave "
            + "FROM usuario u "
            + "INNER JOIN empleado e ON e.chr_emplcodigo = u.chr_emplcodigo "
            + "WHERE u.vch_emplusuario = ?";

    @Override
    public Optional<Empleado> buscarPorCredenciales(Connection conexion, String usuario, String clave)
            throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement(SQL_POR_USUARIO)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                // La base compara el usuario sin distinguir mayúsculas; la clave se guarda con su
                // hash y se compara aquí, así que sí distingue mayúsculas.
                if (!rs.getString("vch_emplclave").equalsIgnoreCase(HashClave.calcular(clave))) {
                    return Optional.empty();
                }
                return Optional.of(mapear(rs));
            }
        }
    }

    private Empleado mapear(ResultSet rs) throws SQLException {
        return new Empleado(
                rs.getString("chr_emplcodigo"),
                rs.getString("vch_emplpaterno"),
                rs.getString("vch_emplmaterno"),
                rs.getString("vch_emplnombre"),
                rs.getString("vch_emplciudad"),
                rs.getString("vch_empldireccion"),
                rs.getString("vch_emplusuario"));
    }
}
