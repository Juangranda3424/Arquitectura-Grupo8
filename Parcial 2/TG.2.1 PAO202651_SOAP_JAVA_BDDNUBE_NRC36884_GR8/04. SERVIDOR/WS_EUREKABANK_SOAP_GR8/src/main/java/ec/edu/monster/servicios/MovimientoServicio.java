package ec.edu.monster.servicios;

import ec.edu.monster.db.AccesoDB;
import ec.edu.monster.db.CuentaRepositorio;
import ec.edu.monster.db.MovimientoRepositorio;
import ec.edu.monster.dto.MovimientoDetalleRespuesta;
import ec.edu.monster.excepciones.CodigoError;
import ec.edu.monster.excepciones.ExcepcionMonster;
import jakarta.inject.Inject;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Consulta de movimientos de una cuenta.
 */
public class MovimientoServicio {

    private final AccesoDB accesoDB;
    private final AutenticacionServicio autenticacionServicio;
    private final CuentaRepositorio cuentaRepositorio;
    private final MovimientoRepositorio movimientoRepositorio;

    @Inject
    public MovimientoServicio(AccesoDB accesoDB, AutenticacionServicio autenticacionServicio,
            CuentaRepositorio cuentaRepositorio, MovimientoRepositorio movimientoRepositorio) {
        this.accesoDB = accesoDB;
        this.autenticacionServicio = autenticacionServicio;
        this.cuentaRepositorio = cuentaRepositorio;
        this.movimientoRepositorio = movimientoRepositorio;
    }

    /**
     * Movimientos de la cuenta, del más reciente al más antiguo.
     *
     * @throws ExcepcionMonster AUTH-001 si las credenciales no son válidas; CTA-001 si la cuenta no existe
     */
    public List<MovimientoDetalleRespuesta> obtenerMovimientos(String codigoCuenta,
            String usuarioEmpleado, String claveEmpleado) throws SQLException {
        try (Connection conexion = accesoDB.obtenerConexion()) {
            autenticacionServicio.autenticar(conexion, usuarioEmpleado, claveEmpleado);
            cuentaRepositorio.buscarPorCodigo(conexion, codigoCuenta)
                    .orElseThrow(() -> new ExcepcionMonster(CodigoError.CTA_001));
            return movimientoRepositorio.listarDetallePorCuenta(conexion, codigoCuenta);
        }
    }
}
