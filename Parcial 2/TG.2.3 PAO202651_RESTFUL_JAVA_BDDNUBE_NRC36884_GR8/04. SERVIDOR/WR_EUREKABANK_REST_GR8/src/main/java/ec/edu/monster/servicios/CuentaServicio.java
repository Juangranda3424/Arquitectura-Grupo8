package ec.edu.monster.servicios;

import ec.edu.monster.db.AccesoDB;
import ec.edu.monster.db.CuentaRepositorio;
import ec.edu.monster.db.MovimientoRepositorio;
import ec.edu.monster.dto.OperacionCuentaRespuesta;
import ec.edu.monster.dto.TransferenciaRespuesta;
import ec.edu.monster.excepciones.CodigoError;
import ec.edu.monster.excepciones.ExcepcionMonster;
import ec.edu.monster.modelo.Cuenta;
import ec.edu.monster.modelo.Empleado;
import ec.edu.monster.modelo.Movimiento;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Operaciones que cambian el saldo de las cuentas: depósito, retiro y transferencia.
 * Cada operación es una transacción: o se guardan todos sus cambios o ninguno.
 */
public class CuentaServicio {

    private static final Logger LOGGER = Logger.getLogger(CuentaServicio.class.getName());

    private final AccesoDB accesoDB;
    private final AutenticacionServicio autenticacionServicio;
    private final CuentaRepositorio cuentaRepositorio;
    private final MovimientoRepositorio movimientoRepositorio;

    @Inject
    public CuentaServicio(AccesoDB accesoDB, AutenticacionServicio autenticacionServicio,
            CuentaRepositorio cuentaRepositorio, MovimientoRepositorio movimientoRepositorio) {
        this.accesoDB = accesoDB;
        this.autenticacionServicio = autenticacionServicio;
        this.cuentaRepositorio = cuentaRepositorio;
        this.movimientoRepositorio = movimientoRepositorio;
    }

    // ------------------------------------------------------------------ operaciones

    public OperacionCuentaRespuesta depositar(String codigoCuenta, BigDecimal importe,
            String usuarioEmpleado, String claveEmpleado) throws SQLException {
        return enTransaccion(conexion -> {
            Empleado empleado = autenticacionServicio.autenticar(conexion, usuarioEmpleado, claveEmpleado);
            Cuenta cuenta = cuentaParaActualizar(conexion, codigoCuenta, CodigoError.CTA_001);
            validarActiva(cuenta, null);

            BigDecimal saldoNuevo = calcularSaldoTrasDeposito(cuenta.saldo(), importe);
            int numero = registrarMovimiento(conexion, cuenta, empleado, Movimiento.TIPO_DEPOSITO,
                    importe, null, saldoNuevo);

            return new OperacionCuentaRespuesta(cuenta.codigo(), importe, cuenta.saldo(), saldoNuevo, numero);
        });
    }

    public OperacionCuentaRespuesta retirar(String codigoCuenta, BigDecimal importe,
            String usuarioEmpleado, String claveEmpleado) throws SQLException {
        return enTransaccion(conexion -> {
            Empleado empleado = autenticacionServicio.autenticar(conexion, usuarioEmpleado, claveEmpleado);
            Cuenta cuenta = cuentaParaActualizar(conexion, codigoCuenta, CodigoError.CTA_001);
            validarActiva(cuenta, null);
            exigirSaldoSuficiente(cuenta, importe);

            BigDecimal saldoNuevo = calcularSaldoTrasRetiro(cuenta.saldo(), importe);
            int numero = registrarMovimiento(conexion, cuenta, empleado, Movimiento.TIPO_RETIRO,
                    importe, null, saldoNuevo);

            return new OperacionCuentaRespuesta(cuenta.codigo(), importe, cuenta.saldo(), saldoNuevo, numero);
        });
    }

    public TransferenciaRespuesta transferir(String cuentaOrigen, String cuentaDestino,
            BigDecimal importe, String usuarioEmpleado, String claveEmpleado) throws SQLException {
        return enTransaccion(conexion -> {
            Empleado empleado = autenticacionServicio.autenticar(conexion, usuarioEmpleado, claveEmpleado);
            if (cuentaOrigen.equals(cuentaDestino)) {
                throw new ExcepcionMonster(CodigoError.CTA_005);
            }

            // Se bloquean las dos filas siempre en el mismo orden (código ascendente)
            // para que dos transferencias cruzadas no se bloqueen entre sí.
            Cuenta origen;
            Cuenta destino;
            if (cuentaOrigen.compareTo(cuentaDestino) < 0) {
                origen = cuentaParaActualizar(conexion, cuentaOrigen, CodigoError.CTA_001);
                destino = cuentaParaActualizar(conexion, cuentaDestino, CodigoError.CTA_007);
            } else {
                destino = cuentaParaActualizar(conexion, cuentaDestino, CodigoError.CTA_007);
                origen = cuentaParaActualizar(conexion, cuentaOrigen, CodigoError.CTA_001);
            }

            validarActiva(origen, null);
            validarActiva(destino, "La cuenta destino no está activa");
            if (!origen.codigoMoneda().equals(destino.codigoMoneda())) {
                throw new ExcepcionMonster(CodigoError.CTA_006);
            }
            exigirSaldoSuficiente(origen, importe);

            BigDecimal saldoNuevoOrigen = calcularSaldoTrasRetiro(origen.saldo(), importe);
            BigDecimal saldoNuevoDestino = calcularSaldoTrasDeposito(destino.saldo(), importe);
            int numeroOrigen = registrarMovimiento(conexion, origen, empleado,
                    Movimiento.TIPO_TRANSFERENCIA_SALIDA, importe, destino.codigo(), saldoNuevoOrigen);
            int numeroDestino = registrarMovimiento(conexion, destino, empleado,
                    Movimiento.TIPO_TRANSFERENCIA_INGRESO, importe, origen.codigo(), saldoNuevoDestino);

            return new TransferenciaRespuesta(origen.codigo(), destino.codigo(), importe,
                    origen.saldo(), saldoNuevoOrigen, destino.saldo(), saldoNuevoDestino,
                    numeroOrigen, numeroDestino);
        });
    }

    // ------------------------------------------------------------------ cálculos (sin acceso a datos)

    public static BigDecimal calcularSaldoTrasDeposito(BigDecimal saldo, BigDecimal importe) {
        return saldo.add(importe);
    }

    public static BigDecimal calcularSaldoTrasRetiro(BigDecimal saldo, BigDecimal importe) {
        return saldo.subtract(importe);
    }

    public static boolean haySaldoSuficiente(BigDecimal saldo, BigDecimal importe) {
        return saldo.compareTo(importe) >= 0;
    }

    // ------------------------------------------------------------------ reglas

    private Cuenta cuentaParaActualizar(Connection conexion, String codigo, CodigoError noExiste)
            throws SQLException {
        return cuentaRepositorio.buscarPorCodigoParaActualizar(conexion, codigo)
                .orElseThrow(() -> new ExcepcionMonster(noExiste));
    }

    private void validarActiva(Cuenta cuenta, String mensaje) {
        if (!cuenta.estaActiva()) {
            throw mensaje == null
                    ? new ExcepcionMonster(CodigoError.CTA_002)
                    : new ExcepcionMonster(CodigoError.CTA_002, mensaje);
        }
    }

    private void exigirSaldoSuficiente(Cuenta cuenta, BigDecimal importe) {
        if (!haySaldoSuficiente(cuenta.saldo(), importe)) {
            throw new ExcepcionMonster(CodigoError.CTA_004);
        }
    }

    // ------------------------------------------------------------------ persistencia

    /**
     * Registra un movimiento y actualiza el saldo y el contador de la cuenta.
     *
     * @return número del movimiento registrado
     */
    private int registrarMovimiento(Connection conexion, Cuenta cuenta, Empleado empleado,
            String tipo, BigDecimal importe, String cuentaReferencia, BigDecimal saldoNuevo)
            throws SQLException {
        int numero = movimientoRepositorio.obtenerUltimoNumero(conexion, cuenta.codigo()) + 1;
        movimientoRepositorio.insertar(conexion, new Movimiento(cuenta.codigo(), numero,
                LocalDate.now(), empleado.codigo(), tipo, importe, cuentaReferencia));
        cuentaRepositorio.actualizarSaldo(conexion, cuenta.codigo(), saldoNuevo,
                cuenta.contadorMovimientos() + 1);
        return numero;
    }

    @FunctionalInterface
    private interface OperacionTransaccional<T> {
        T ejecutar(Connection conexion) throws SQLException;
    }

    /**
     * Patrón único de conexión y transacción: abre la conexión, ejecuta la operación,
     * confirma si todo salió bien, revierte si hubo una excepción (que continúa hacia
     * el controlador) y cierra siempre la conexión.
     */
    private <T> T enTransaccion(OperacionTransaccional<T> operacion) throws SQLException {
        try (Connection conexion = accesoDB.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                T resultado = operacion.ejecutar(conexion);
                conexion.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                revertir(conexion);
                throw e;
            }
        }
    }

    private void revertir(Connection conexion) {
        try {
            conexion.rollback();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "No se pudo revertir la transacción", e);
        }
    }
}
