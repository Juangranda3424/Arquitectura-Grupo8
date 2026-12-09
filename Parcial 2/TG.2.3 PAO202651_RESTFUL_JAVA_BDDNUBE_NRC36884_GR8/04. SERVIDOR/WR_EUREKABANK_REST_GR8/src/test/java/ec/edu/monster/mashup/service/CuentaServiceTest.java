package ec.edu.monster.mashup.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ec.edu.monster.mashup.config.Transaccional;
import ec.edu.monster.mashup.model.Cliente;
import ec.edu.monster.mashup.model.Cuenta;
import ec.edu.monster.mashup.model.Movimiento;
import ec.edu.monster.mashup.model.ResultadoOperacion;
import ec.edu.monster.mashup.repository.CuentaRepository;
import ec.edu.monster.mashup.repository.MovimientoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CuentaServiceTest {

    @Mock
    private CuentaRepository cuentas;
    @Mock
    private MovimientoRepository movimientos;
    @Mock
    private EntityManager em;
    @Mock
    private EntityTransaction transaccion;

    private CuentaService servicio;
    private Cuenta cuenta;

    @BeforeEach
    void preparar() {
        when(em.getTransaction()).thenReturn(transaccion);
        when(transaccion.isActive()).thenReturn(true);
        servicio = new CuentaService(cuentas, movimientos, new Transaccional(() -> em));

        Cliente cliente = new Cliente();
        cliente.setIdCliente(1L);
        cuenta = new Cuenta();
        cuenta.setIdCuenta(10L);
        cuenta.setCliente(cliente);
        cuenta.setNumeroCuenta("22000012345");
        cuenta.setMoneda("USD");
        cuenta.setEstado("ACTIVA");
        cuenta.setSaldo(new BigDecimal("2500.00"));
        when(cuentas.buscarParaActualizar(em, 10L)).thenReturn(Optional.of(cuenta));
    }

    private static BigDecimal valor(String texto) {
        return new BigDecimal(texto);
    }

    private static void igual(String esperado, BigDecimal obtenido) {
        assertEquals(0, valor(esperado).compareTo(obtenido), () -> "Obtenido: " + obtenido);
    }

    private void rechaza(String mensaje, Runnable operacion) {
        assertEquals(mensaje, assertThrows(ExcepcionNegocio.class, operacion::run).getMessage());
        verify(movimientos, never()).guardar(any(), any());
        verify(transaccion, never()).commit();
    }

    @Test
    void cp02DepositoSumaYRegistraElMovimiento() {
        ResultadoOperacion resultado = servicio.depositar(1L, 10L, valor("500"));

        igual("3000", resultado.getSaldoNuevo());
        igual("3000", cuenta.getSaldo());
        ArgumentCaptor<Movimiento> registrado = ArgumentCaptor.forClass(Movimiento.class);
        verify(movimientos).guardar(any(), registrado.capture());
        assertEquals("DEPOSITO", registrado.getValue().getTipo());
        igual("3000", registrado.getValue().getSaldoResultante());
        verify(transaccion).commit();
    }

    @Test
    void cp03RetiroResta() {
        igual("2200", servicio.retirar(1L, 10L, valor("300")).getSaldoNuevo());
    }

    @Test
    void sePuedeRetirarTodoElSaldo() {
        igual("0", servicio.retirar(1L, 10L, valor("2500")).getSaldoNuevo());
    }

    @Test
    void cp04RetiroMayorAlSaldoSeRechaza() {
        rechaza(CuentaService.SALDO_INSUFICIENTE, () -> servicio.retirar(1L, 10L, valor("5000")));
        igual("2500", cuenta.getSaldo());
    }

    @Test
    void cp05YCp06ValorNegativoOCeroSeRechazaSinTocarLaBase() {
        rechaza(CuentaService.VALOR_NO_POSITIVO, () -> servicio.depositar(1L, 10L, valor("-100")));
        rechaza(CuentaService.VALOR_NO_POSITIVO, () -> servicio.retirar(1L, 10L, valor("0")));
        rechaza(CuentaService.VALOR_INVALIDO, () -> servicio.depositar(1L, 10L, valor("1.005")));
        verifyNoInteractions(cuentas);
    }

    @Test
    void cp07CuentaInexistenteSeRechaza() {
        when(cuentas.buscarParaActualizar(em, 99L)).thenReturn(Optional.empty());

        rechaza(CuentaService.CUENTA_INEXISTENTE, () -> servicio.depositar(1L, 99L, valor("1")));
    }

    @Test
    void cp08CuentaInactivaSeRechaza() {
        cuenta.setEstado("INACTIVA");

        rechaza(CuentaService.CUENTA_INACTIVA, () -> servicio.depositar(1L, 10L, valor("1")));
    }

    @Test
    void unaCuentaAjenaNoSeOperaNiSeConsulta() {
        rechaza(CuentaService.CUENTA_INEXISTENTE, () -> servicio.retirar(2L, 10L, valor("1")));

        when(cuentas.listarPorCliente(2L)).thenReturn(List.of());
        assertThrows(ExcepcionNegocio.class, () -> servicio.historial(2L, 10L));
        verify(movimientos, never()).listarPorCuenta(any());
    }

    @Test
    void elTextoDelFormularioSoloAdmiteNumerosConDosDecimales() {
        assertEquals(valor("10.50"), CuentaService.leerValor(" 10.50 "));
        for (String texto : new String[]{null, "", "abc", "1,5", "1.234", "1e9"}) {
            assertThrows(ExcepcionNegocio.class, () -> CuentaService.leerValor(texto));
        }
    }
}
