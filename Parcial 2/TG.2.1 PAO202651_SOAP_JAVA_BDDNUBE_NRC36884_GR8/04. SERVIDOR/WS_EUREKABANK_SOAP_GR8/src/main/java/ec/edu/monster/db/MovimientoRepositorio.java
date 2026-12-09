package ec.edu.monster.db;

import ec.edu.monster.dto.MovimientoDetalleRespuesta;
import ec.edu.monster.modelo.Movimiento;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Persistencia de movimientos.
 */
public interface MovimientoRepositorio {

    /**
     * Mayor número de movimiento de la cuenta, o 0 si todavía no tiene ninguno.
     */
    int obtenerUltimoNumero(Connection conexion, String codigoCuenta) throws SQLException;

    void insertar(Connection conexion, Movimiento movimiento) throws SQLException;

    /**
     * Movimientos de la cuenta, del más reciente al más antiguo: por fecha descendente y,
     * dentro de una misma fecha, por número de movimiento descendente.
     */
    List<MovimientoDetalleRespuesta> listarDetallePorCuenta(Connection conexion, String codigoCuenta)
            throws SQLException;
}
