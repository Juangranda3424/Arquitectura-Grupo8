package ec.edu.monster.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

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
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Orquestación del servicio con la base de datos simulada: se comprueba qué se pide a los
 * repositorios, en qué orden y cómo termina la transacción.
 */
@ExtendWith(MockitoExtension.class)
class CuentaServicioTest {

    private static final Empleado EMPLEADO = new Empleado("0001", "Romero", "Castillo",
            "Carlos Alberto", "Trujillo", "Calle 1", "cromero");

    @Mock
    private AccesoDB accesoDB;
    @Mock
    private Connection conexion;
    @Mock
    private AutenticacionServicio autenticacionServicio;
    @Mock
    private CuentaRepositorio cuentaRepositorio;
    @Mock
    private MovimientoRepositorio movimientoRepositorio;

    private CuentaServicio servicio;

    @BeforeEach
    void preparar() throws Exception {
        servicio = new CuentaServicio(accesoDB, autenticacionServicio, cuentaRepositorio,
                movimientoRepositorio);
        lenient().when(accesoDB.obtenerConexion()).thenReturn(conexion);
        lenient().when(autenticacionServicio.autenticar(conexion, "cromero", "chicho"))
                .thenReturn(EMPLEADO);
    }

    private static Cuenta cuenta(String codigo, String moneda, String saldo, String estado, int contador) {
        return new Cuenta(codigo, moneda, new BigDecimal(saldo), estado, contador);
    }

    private void existe(Cuenta cuenta, int ultimoNumero) throws SQLException {
        lenient().when(cuentaRepositorio.buscarPorCodigoParaActualizar(conexion, cuenta.codigo()))
                .thenReturn(Optional.of(cuenta));
        lenient().when(movimientoRepositorio.obtenerUltimoNumero(conexion, cuenta.codigo()))
                .thenReturn(ultimoNumero);
    }

    private void verificarTransaccionConfirmada() throws SQLException {
        verify(conexion).setAutoCommit(false);
        verify(conexion).commit();
        verify(conexion, never()).rollback();
        verify(conexion).close();
    }

    private void verificarTransaccionRevertida() throws SQLException {
        verify(conexion).rollback();
        verify(conexion, never()).commit();
        verify(conexion).close();
        verify(movimientoRepositorio, never()).insertar(any(), any());
        verify(cuentaRepositorio, never()).actualizarSaldo(any(), anyString(), any(), anyInt());
    }

    // ------------------------------------------------------------------ depósito

    @Test
    void depositarRegistraUnMovimientoActualizaElSaldoYConfirma() throws Exception {
        existe(cuenta("00100001", "01", "6900.00", "ACTIVO", 7), 7);

        OperacionCuentaRespuesta respuesta =
                servicio.depositar("00100001", new BigDecimal("100"), "cromero", "chicho");

        assertEquals(new BigDecimal("6900.00"), respuesta.saldoAnterior());
        assertEquals(new BigDecimal("7000.00"), respuesta.saldoNuevo());
        assertEquals(8, respuesta.numeroMovimiento());

        ArgumentCaptor<Movimiento> captor = ArgumentCaptor.forClass(Movimiento.class);
        verify(movimientoRepositorio).insertar(eq(conexion), captor.capture());
        Movimiento movimiento = captor.getValue();
        assertEquals("00100001", movimiento.codigoCuenta());
        assertEquals(8, movimiento.numero());
        assertEquals(Movimiento.TIPO_DEPOSITO, movimiento.codigoTipo());
        assertEquals("0001", movimiento.codigoEmpleado());
        assertEquals(new BigDecimal("100"), movimiento.importe());
        assertNull(movimiento.cuentaReferencia());
        verify(cuentaRepositorio).actualizarSaldo(conexion, "00100001", new BigDecimal("7000.00"), 8);
        verificarTransaccionConfirmada();
    }

    @Test
    void depositarEnUnaCuentaInexistenteLanzaCta001YRevierte() throws Exception {
        when(cuentaRepositorio.buscarPorCodigoParaActualizar(conexion, "99999999"))
                .thenReturn(Optional.empty());

        ExcepcionMonster e = assertThrows(ExcepcionMonster.class,
                () -> servicio.depositar("99999999", new BigDecimal("100"), "cromero", "chicho"));

        assertEquals(CodigoError.CTA_001, e.getError());
        verificarTransaccionRevertida();
    }

    @Test
    void depositarEnUnaCuentaInactivaLanzaCta002YRevierte() throws Exception {
        existe(cuenta("00300001", "01", "0.00", "CANCELADO", 3), 3);

        ExcepcionMonster e = assertThrows(ExcepcionMonster.class,
                () -> servicio.depositar("00300001", new BigDecimal("100"), "cromero", "chicho"));

        assertEquals(CodigoError.CTA_002, e.getError());
        verificarTransaccionRevertida();
    }

    @Test
    void depositarNoExigeLaClaveDeLaCuenta() throws Exception {
        existe(cuenta("00100001", "01", "10.00", "ACTIVO", 1), 1);

        OperacionCuentaRespuesta respuesta =
                servicio.depositar("00100001", new BigDecimal("5"), "cromero", "chicho");

        assertEquals(new BigDecimal("15.00"), respuesta.saldoNuevo());
    }

    @Test
    void conCredencialesDeEmpleadoInvalidasNoSeTocaNingunaCuenta() throws Exception {
        when(autenticacionServicio.autenticar(conexion, "cromero", "mal"))
                .thenThrow(new ExcepcionMonster(CodigoError.AUTH_001));

        ExcepcionMonster e = assertThrows(ExcepcionMonster.class,
                () -> servicio.depositar("00100001", new BigDecimal("100"), "cromero", "mal"));

        assertEquals(CodigoError.AUTH_001, e.getError());
        verifyNoInteractions(cuentaRepositorio, movimientoRepositorio);
        verificarTransaccionRevertida();
    }

    // ------------------------------------------------------------------ retiro

    @Test
    void retirarRegistraUnMovimientoRestaElImporteYConfirma() throws Exception {
        existe(cuenta("00100001", "01", "7000.00", "ACTIVO", 8), 8);

        OperacionCuentaRespuesta respuesta = servicio.retirar("00100001", new BigDecimal("50"), "cromero", "chicho");

        assertEquals(new BigDecimal("6950.00"), respuesta.saldoNuevo());
        assertEquals(9, respuesta.numeroMovimiento());
        ArgumentCaptor<Movimiento> captor = ArgumentCaptor.forClass(Movimiento.class);
        verify(movimientoRepositorio).insertar(eq(conexion), captor.capture());
        assertEquals(Movimiento.TIPO_RETIRO, captor.getValue().codigoTipo());
        verify(cuentaRepositorio).actualizarSaldo(conexion, "00100001", new BigDecimal("6950.00"), 9);
        verificarTransaccionConfirmada();
    }

    @Test
    void retirarMasDelSaldoLanzaCta004YRevierte() throws Exception {
        existe(cuenta("00100001", "01", "7000.00", "ACTIVO", 8), 8);

        ExcepcionMonster e = assertThrows(ExcepcionMonster.class, () -> servicio.retirar("00100001",
                new BigDecimal("99999999"), "cromero", "chicho"));

        assertEquals(CodigoError.CTA_004, e.getError());
        verificarTransaccionRevertida();
    }

    @Test
    void retirarTodoElSaldoEstaPermitidoYDejaLaCuentaEnCero() throws Exception {
        existe(cuenta("00100001", "01", "100.00", "ACTIVO", 8), 8);

        OperacionCuentaRespuesta respuesta = servicio.retirar("00100001", new BigDecimal("100"), "cromero", "chicho");

        assertEquals(0, BigDecimal.ZERO.compareTo(respuesta.saldoNuevo()));
        verificarTransaccionConfirmada();
    }

    // ------------------------------------------------------------------ transferencia

    @Test
    void transferirRegistraSalidaEIngresoYActualizaAmbasCuentas() throws Exception {
        existe(cuenta("00200001", "01", "7000.00", "ACTIVO", 15), 15);
        existe(cuenta("00200002", "01", "6800.00", "ACTIVO", 3), 3);

        TransferenciaRespuesta respuesta = servicio.transferir("00200001", "00200002", new BigDecimal("200"), "cromero", "chicho");

        assertEquals(new BigDecimal("6800.00"), respuesta.saldoNuevoOrigen());
        assertEquals(new BigDecimal("7000.00"), respuesta.saldoNuevoDestino());
        assertEquals(16, respuesta.numeroMovimientoOrigen());
        assertEquals(4, respuesta.numeroMovimientoDestino());

        ArgumentCaptor<Movimiento> captor = ArgumentCaptor.forClass(Movimiento.class);
        verify(movimientoRepositorio, org.mockito.Mockito.times(2)).insertar(eq(conexion), captor.capture());
        Movimiento salida = captor.getAllValues().get(0);
        Movimiento ingreso = captor.getAllValues().get(1);
        assertEquals("00200001", salida.codigoCuenta());
        assertEquals(Movimiento.TIPO_TRANSFERENCIA_SALIDA, salida.codigoTipo());
        assertEquals("00200002", salida.cuentaReferencia());
        assertEquals("00200002", ingreso.codigoCuenta());
        assertEquals(Movimiento.TIPO_TRANSFERENCIA_INGRESO, ingreso.codigoTipo());
        assertEquals("00200001", ingreso.cuentaReferencia());
        assertEquals("0001", salida.codigoEmpleado());
        assertEquals("0001", ingreso.codigoEmpleado());
        verify(cuentaRepositorio).actualizarSaldo(conexion, "00200001", new BigDecimal("6800.00"), 16);
        verify(cuentaRepositorio).actualizarSaldo(conexion, "00200002", new BigDecimal("7000.00"), 4);
        verificarTransaccionConfirmada();
    }

    @Test
    void transferirBloqueaLasDosCuentasSiempreEnOrdenAscendenteDeCodigo() throws Exception {
        existe(cuenta("00200001", "01", "7000.00", "ACTIVO", 15), 15);
        existe(cuenta("00200002", "01", "6800.00", "ACTIVO", 3), 3);

        // el origen tiene el código mayor: igual se bloquea primero el menor
        servicio.transferir("00200002", "00200001", new BigDecimal("100"), "cromero", "chicho");

        InOrder orden = inOrder(cuentaRepositorio);
        orden.verify(cuentaRepositorio).buscarPorCodigoParaActualizar(conexion, "00200001");
        orden.verify(cuentaRepositorio).buscarPorCodigoParaActualizar(conexion, "00200002");
    }

    @Test
    void transferirALaMismaCuentaLanzaCta005SinBloquearNada() throws Exception {
        ExcepcionMonster e = assertThrows(ExcepcionMonster.class, () -> servicio.transferir("00200001",
                "00200001", new BigDecimal("100"), "cromero", "chicho"));

        assertEquals(CodigoError.CTA_005, e.getError());
        verifyNoInteractions(cuentaRepositorio);
        verificarTransaccionRevertida();
    }

    @Test
    void transferirEntreMonedasDistintasLanzaCta006() throws Exception {
        existe(cuenta("00200001", "01", "7000.00", "ACTIVO", 15), 15);
        existe(cuenta("00200003", "02", "6000.00", "ACTIVO", 6), 6);

        ExcepcionMonster e = assertThrows(ExcepcionMonster.class, () -> servicio.transferir("00200001",
                "00200003", new BigDecimal("100"), "cromero", "chicho"));

        assertEquals(CodigoError.CTA_006, e.getError());
        verificarTransaccionRevertida();
    }

    @Test
    void transferirAUnaCuentaDestinoInexistenteLanzaCta007() throws Exception {
        existe(cuenta("00200001", "01", "7000.00", "ACTIVO", 15), 15);
        when(cuentaRepositorio.buscarPorCodigoParaActualizar(conexion, "99999999"))
                .thenReturn(Optional.empty());

        ExcepcionMonster e = assertThrows(ExcepcionMonster.class, () -> servicio.transferir("00200001",
                "99999999", new BigDecimal("100"), "cromero", "chicho"));

        assertEquals(CodigoError.CTA_007, e.getError());
        verificarTransaccionRevertida();
    }

    @Test
    void transferirAUnaCuentaOrigenInexistenteLanzaCta001() throws Exception {
        existe(cuenta("00200002", "01", "6800.00", "ACTIVO", 3), 3);
        when(cuentaRepositorio.buscarPorCodigoParaActualizar(conexion, "00200001"))
                .thenReturn(Optional.empty());

        ExcepcionMonster e = assertThrows(ExcepcionMonster.class, () -> servicio.transferir("00200001",
                "00200002", new BigDecimal("100"), "cromero", "chicho"));

        assertEquals(CodigoError.CTA_001, e.getError());
    }

    @Test
    void transferirAUnaCuentaDestinoInactivaLanzaCta002ConMensajeDeDestino() throws Exception {
        existe(cuenta("00200001", "01", "7000.00", "ACTIVO", 15), 15);
        existe(cuenta("00300001", "01", "0.00", "CANCELADO", 3), 3);

        ExcepcionMonster e = assertThrows(ExcepcionMonster.class, () -> servicio.transferir("00200001",
                "00300001", new BigDecimal("100"), "cromero", "chicho"));

        assertEquals(CodigoError.CTA_002, e.getError());
        assertEquals("La cuenta destino no está activa", e.getMessage());
    }

    @Test
    void transferirMasDelSaldoDeOrigenLanzaCta004() throws Exception {
        existe(cuenta("00200001", "01", "50.00", "ACTIVO", 15), 15);
        existe(cuenta("00200002", "01", "6800.00", "ACTIVO", 3), 3);

        ExcepcionMonster e = assertThrows(ExcepcionMonster.class, () -> servicio.transferir("00200001",
                "00200002", new BigDecimal("100"), "cromero", "chicho"));

        assertEquals(CodigoError.CTA_004, e.getError());
        verificarTransaccionRevertida();
    }

    // ------------------------------------------------------------------ fallos técnicos

    @Test
    void unFalloDeBaseDeDatosRevierteLaTransaccionYLaExcepcionContinua() throws Exception {
        existe(cuenta("00100001", "01", "6900.00", "ACTIVO", 7), 7);
        SQLException fallo = new SQLException("fallo simulado");
        doThrow(fallo).when(movimientoRepositorio).insertar(eq(conexion), any(Movimiento.class));

        SQLException lanzada = assertThrows(SQLException.class,
                () -> servicio.depositar("00100001", new BigDecimal("100"), "cromero", "chicho"));

        assertSame(fallo, lanzada);
        verify(conexion).rollback();
        verify(conexion, never()).commit();
        verify(conexion).close();
    }

    @Test
    void siElRollbackFallaSePropagaElErrorOriginalYSeCierraLaConexion() throws Exception {
        existe(cuenta("00100001", "01", "6900.00", "ACTIVO", 7), 7);
        SQLException fallo = new SQLException("fallo simulado");
        doThrow(fallo).when(movimientoRepositorio).insertar(eq(conexion), any(Movimiento.class));
        doThrow(new SQLException("rollback fallido")).when(conexion).rollback();

        SQLException lanzada = assertThrows(SQLException.class,
                () -> servicio.depositar("00100001", new BigDecimal("100"), "cromero", "chicho"));

        assertSame(fallo, lanzada);
        verify(conexion).close();
    }
}
