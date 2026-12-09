package ec.edu.monster.db;

import ec.edu.monster.modelo.Cuenta;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Persistencia de cuentas.
 */
public interface CuentaRepositorio {

    Optional<Cuenta> buscarPorCodigo(Connection conexion, String codigo) throws SQLException;

    /**
     * Igual que {@link #buscarPorCodigo}, pero bloquea la fila hasta que termine la transacción.
     */
    Optional<Cuenta> buscarPorCodigoParaActualizar(Connection conexion, String codigo)
            throws SQLException;

    void actualizarSaldo(Connection conexion, String codigo, BigDecimal saldo,
            int contadorMovimientos) throws SQLException;
}
