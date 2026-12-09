package ec.edu.monster.db;

import ec.edu.monster.modelo.Empleado;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Persistencia de empleados.
 */
public interface EmpleadoRepositorio {

    /**
     * Busca al empleado cuyo usuario y clave coinciden exactamente (la clave distingue mayúsculas).
     */
    Optional<Empleado> buscarPorCredenciales(Connection conexion, String usuario, String clave)
            throws SQLException;
}
