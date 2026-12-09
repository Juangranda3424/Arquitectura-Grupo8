package ec.edu.monster.mashup.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ec.edu.monster.mashup.config.Transaccional;
import ec.edu.monster.mashup.model.Cliente;
import ec.edu.monster.mashup.model.CodigoQR;
import ec.edu.monster.mashup.model.Cuenta;
import ec.edu.monster.mashup.model.Establecimiento;
import ec.edu.monster.mashup.model.Movimiento;
import ec.edu.monster.mashup.model.Pago;
import ec.edu.monster.mashup.repository.CodigoQRRepository;
import ec.edu.monster.mashup.repository.CuentaRepository;
import ec.edu.monster.mashup.repository.MovimientoRepository;
import ec.edu.monster.mashup.repository.PagoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import org.hibernate.exception.ConstraintViolationException;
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
class PagoServiceTest {

    private static final String TOKEN = "a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0";
    private static final BigDecimal IMPORTE = new BigDecimal("45.50");
    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC);

    @Mock private CodigoQRRepository codigos;
    @Mock private CuentaRepository cuentas;
    @Mock private MovimientoRepository movimientos;
    @Mock private PagoRepository pagos;
    @Mock private EntityManager em;
    @Mock private EntityTransaction transaccion;

    private PagoService servicio;
    private Cuenta origen;
    private Cuenta destino;
    private CodigoQR codigo;

    @BeforeEach
    void preparar() {
        when(em.getTransaction()).thenReturn(transaccion);
        when(transaccion.isActive()).thenReturn(true);
        servicio = new PagoService(codigos, cuentas, movimientos, pagos,
                new Transaccional(() -> em), RELOJ);

        origen = cuenta(1L, 1L, "500.00");
        destino = cuenta(5L, 4L, "1000.00");
        Establecimiento comercio = new Establecimiento();
        comercio.setNombre("Supermercado Los Andes");
        comercio.setEstado("ACTIVO");
        comercio.setCuentaReceptora(destino);
        codigo = new CodigoQR();
        codigo.setEstado("ACTIVO");
        codigo.setEstablecimiento(comercio);

        when(codigos.buscarPorToken(em, TOKEN)).thenReturn(Optional.of(codigo));
        when(cuentas.buscarParaActualizar(em, 1L)).thenReturn(Optional.of(origen));
        when(cuentas.buscarParaActualizar(em, 5L)).thenReturn(Optional.of(destino));
        when(pagos.buscarPorClave(em, "clave")).thenReturn(Optional.empty());
    }

    private static Cuenta cuenta(Long id, Long idCliente, String saldo) {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(idCliente);
        Cuenta cuenta = new Cuenta();
        cuenta.setIdCuenta(id);
        cuenta.setCliente(cliente);
        cuenta.setSaldo(new BigDecimal(saldo));
        cuenta.setMoneda("USD");
        cuenta.setEstado("ACTIVA");
        return cuenta;
    }

    private String pagar() {
        return servicio.pagar(1L, 1L, TOKEN, IMPORTE, "clave");
    }

    private void rechaza(String mensaje) {
        assertEquals(mensaje, assertThrows(ExcepcionNegocio.class, this::pagar).getMessage());
        verify(pagos, never()).guardar(any(), any());
        verify(movimientos, never()).guardar(any(), any());
        verify(transaccion, never()).commit();
        assertEquals(new BigDecimal("1000.00"), destino.getSaldo());
    }

    @Test
    void qr09PagoCorrectoDebitaAcreditaYRegistraTodo() {
        String referencia = pagar();

        assertEquals(new BigDecimal("454.50"), origen.getSaldo());
        assertEquals(new BigDecimal("1045.50"), destino.getSaldo());
        ArgumentCaptor<Pago> pago = ArgumentCaptor.forClass(Pago.class);
        verify(pagos).guardar(any(), pago.capture());
        assertEquals(referencia, pago.getValue().getReferencia());
        assertEquals("CONFIRMADO", pago.getValue().getEstado());
        assertEquals("clave", pago.getValue().getClaveIdempotencia());
        ArgumentCaptor<Movimiento> movimiento = ArgumentCaptor.forClass(Movimiento.class);
        verify(movimientos, times(2)).guardar(any(), movimiento.capture());
        assertEquals("PAGO_QR_SALIDA", movimiento.getAllValues().get(0).getTipo());
        assertEquals("PAGO_QR_ENTRADA", movimiento.getAllValues().get(1).getTipo());
        verify(transaccion).commit();
    }

    @Test
    void lasCuentasSeBloqueanEnOrdenAscendenteAunqueElDestinoSeaMenor() {
        Cuenta grande = cuenta(9L, 1L, "500.00");
        when(cuentas.buscarParaActualizar(em, 9L)).thenReturn(Optional.of(grande));

        servicio.pagar(1L, 9L, TOKEN, IMPORTE, "clave");

        var orden = inOrder(cuentas);
        orden.verify(cuentas).buscarParaActualizar(em, 5L);
        orden.verify(cuentas).buscarParaActualizar(em, 9L);
        assertEquals(new BigDecimal("454.50"), grande.getSaldo());
    }

    @Test
    void qr02Qr03Qr04Qr11CodigoNoUtilizable() {
        when(codigos.buscarPorToken(em, TOKEN)).thenReturn(Optional.empty());
        rechaza(PagoService.QR_INEXISTENTE);

        when(codigos.buscarPorToken(em, TOKEN)).thenReturn(Optional.of(codigo));
        codigo.setEstado("INACTIVO");
        rechaza(PagoService.QR_INACTIVO);

        codigo.setEstado("ACTIVO");
        codigo.setFechaExpiracion(LocalDateTime.now(RELOJ).minusSeconds(1));
        rechaza(PagoService.QR_EXPIRADO);

        codigo.setFechaExpiracion(null);
        codigo.getEstablecimiento().setEstado("INACTIVO");
        rechaza(PagoService.COMERCIO_INACTIVO);
    }

    @Test
    void qr06ImporteNegativo() {
        assertThrows(ExcepcionNegocio.class,
                () -> servicio.pagar(1L, 1L, TOKEN, new BigDecimal("-1"), "clave"));
        verify(pagos, never()).guardar(any(), any());
    }

    @Test
    void qr08CuentaAjena() {
        origen.getCliente().setIdCliente(2L);
        rechaza(PagoService.CUENTA_AJENA);
    }

    @Test
    void qr10SaldoInsuficiente() {
        origen.setSaldo(new BigDecimal("45.49"));
        rechaza(CuentaService.SALDO_INSUFICIENTE);
    }

    @Test
    void qr12MonedasDiferentesYCuentasNoActivas() {
        origen.setMoneda("EUR");
        rechaza(PagoService.MONEDA_DISTINTA);

        origen.setMoneda("USD");
        origen.setEstado("INACTIVA");
        rechaza(PagoService.CUENTA_INACTIVA);

        origen.setEstado("ACTIVA");
        destino.setEstado("INACTIVA");
        rechaza(PagoService.RECEPTORA_NO_DISPONIBLE);
    }

    private Pago pagoPrevio() {
        Pago previo = new Pago();
        previo.setReferencia("EB-previa");
        previo.setCliente(origen.getCliente());
        previo.setCuentaOrigen(origen);
        previo.setImporte(IMPORTE);
        return previo;
    }

    @Test
    void qr13RepetirLaSolicitudDevuelveElMismoPagoSinCobrarOtraVez() {
        when(pagos.buscarPorClave(em, "clave")).thenReturn(Optional.of(pagoPrevio()));

        assertEquals("EB-previa", pagar());
        assertEquals(new BigDecimal("500.00"), origen.getSaldo());
        verify(pagos, never()).guardar(any(), any());

        assertThrows(ExcepcionNegocio.class,
                () -> servicio.pagar(1L, 1L, TOKEN, BigDecimal.ONE, "clave"));
    }

    @Test
    void qr13DosEnviosSimultaneosElSegundoRecibeLaReferenciaDelPrimero() {
        when(pagos.buscarPorClave(em, "clave"))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(pagoPrevio()));
        doThrow(new ConstraintViolationException("duplicado", new SQLException(), "clave"))
                .when(pagos).guardar(any(), any());

        assertEquals("EB-previa", pagar());
        verify(transaccion).rollback();
    }

    @Test
    void qr14UnFalloEnElCreditoRevierteTodo() {
        doNothing().doThrow(new IllegalStateException("fallo al acreditar"))
                .when(movimientos).guardar(any(), any());

        assertThrows(IllegalStateException.class, this::pagar);

        verify(transaccion).rollback();
        verify(transaccion, never()).commit();
    }

    @Test
    void qr16UnComprobanteAjenoNoSeEntrega() {
        when(pagos.buscarPorReferencia(2L, "EB-previa")).thenReturn(Optional.empty());

        assertThrows(ExcepcionNegocio.class, () -> servicio.comprobante(2L, "EB-previa"));
    }

    @Test
    void elTokenSeLeeDelContenidoCompletoOSolo() {
        assertEquals(TOKEN, PagoService.leerToken("EUREKABANK|PAY|" + TOKEN));
        assertEquals(TOKEN, PagoService.leerToken("  " + TOKEN.toUpperCase() + " "));
        for (String texto : new String[]{null, "", "hola", "OTRO|PAY|" + TOKEN}) {
            assertThrows(ExcepcionNegocio.class, () -> PagoService.leerToken(texto));
        }
    }
}
