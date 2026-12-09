package ec.edu.monster.mashup.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ec.edu.monster.mashup.config.Transaccional;
import ec.edu.monster.mashup.model.Cliente;
import ec.edu.monster.mashup.model.CodigoQR;
import ec.edu.monster.mashup.model.Cuenta;
import ec.edu.monster.mashup.model.Establecimiento;
import ec.edu.monster.mashup.model.SolicitudComercio;
import ec.edu.monster.mashup.repository.CodigoQRRepository;
import ec.edu.monster.mashup.repository.EstablecimientoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.time.Clock;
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
class ComercioQRServiceTest {

    @Mock
    private EstablecimientoRepository establecimientos;
    @Mock
    private CodigoQRRepository codigos;
    @Mock
    private EntityManager em;
    @Mock
    private EntityTransaction transaccion;

    private EstablecimientoService comercios;
    private QRService qr;

    @BeforeEach
    void preparar() {
        when(em.getTransaction()).thenReturn(transaccion);
        when(transaccion.isActive()).thenReturn(true);
        Transaccional transaccional = new Transaccional(() -> em);
        comercios = new EstablecimientoService(establecimientos, codigos, transaccional, Clock.systemUTC());
        qr = new QRService(codigos, establecimientos, transaccional, Clock.systemUTC());
    }

    private static SolicitudComercio solicitud(String ruc, String correo) {
        return new SolicitudComercio("Panadería Sol", ruc, "Calle 1", "", correo);
    }

    private String errorAlRegistrar(SolicitudComercio solicitud) {
        return assertThrows(ExcepcionNegocio.class, () -> comercios.registrar(solicitud)).getMessage();
    }

    private Establecimiento comercio(String estado) {
        Establecimiento comercio = new Establecimiento();
        comercio.setIdEstablecimiento(1L);
        comercio.setEstado(estado);
        return comercio;
    }

    @Test
    void elAltaCreaTitularCuentaComercialYComercio() {
        comercios.registrar(solicitud("1790000000001", "sol@example.com"));

        ArgumentCaptor<Cliente> titular = ArgumentCaptor.forClass(Cliente.class);
        ArgumentCaptor<Cuenta> cuenta = ArgumentCaptor.forClass(Cuenta.class);
        ArgumentCaptor<Establecimiento> nuevo = ArgumentCaptor.forClass(Establecimiento.class);
        verify(establecimientos).guardar(eq(em), titular.capture(), cuenta.capture(), nuevo.capture());
        assertEquals("1790000000001", titular.getValue().getIdentificacion());
        assertEquals("COMERCIAL", cuenta.getValue().getTipo());
        assertEquals("0.00", cuenta.getValue().getSaldo().toPlainString());
        assertEquals(true, cuenta.getValue().getNumeroCuenta().matches("99\\d{9}"));
        assertEquals(cuenta.getValue(), nuevo.getValue().getCuentaReceptora());
        assertEquals("ACTIVO", nuevo.getValue().getEstado());
        verify(transaccion).commit();
    }

    @Test
    void rucOCorreoRepetidosNoGuardanNada() {
        when(establecimientos.existeRuc(em, "1790000000001")).thenReturn(true);
        assertEquals(EstablecimientoService.RUC_REPETIDO,
                errorAlRegistrar(solicitud("1790000000001", "sol@example.com")));

        when(establecimientos.existeCorreo(em, "usado@example.com")).thenReturn(true);
        assertEquals(EstablecimientoService.CORREO_REPETIDO,
                errorAlRegistrar(solicitud("1790000000002", "usado@example.com")));

        verify(establecimientos, never()).guardar(any(), any(), any(), any());
        verify(transaccion, never()).commit();
    }

    @Test
    void datosInvalidosNoAbrenTransaccion() {
        assertEquals(EstablecimientoService.RUC_INVALIDO, errorAlRegistrar(solicitud("123", "a@b.com")));
        assertEquals(EstablecimientoService.CORREO_INVALIDO,
                errorAlRegistrar(solicitud("1790000000001", "sin-arroba")));
        assertThrows(ExcepcionNegocio.class,
                () -> comercios.registrar(new SolicitudComercio(" ", "1790000000001", "x", "", "a@b.com")));
        verifyNoInteractions(em);
    }

    @Test
    void generaUnCodigoUuidSoloSiNoHayUnoVigente() {
        when(establecimientos.buscarPorId(em, 1L)).thenReturn(Optional.of(comercio("ACTIVO")));
        when(codigos.buscarVigentePorComercio(eq(em), eq(1L), any())).thenReturn(Optional.empty());

        qr.generar(1L);

        ArgumentCaptor<CodigoQR> creado = ArgumentCaptor.forClass(CodigoQR.class);
        verify(codigos).guardar(eq(em), creado.capture());
        assertEquals(36, creado.getValue().getToken().length());
        assertEquals("ACTIVO", creado.getValue().getEstado());
        assertNotNull(creado.getValue().getFechaCreacion());
    }

    @Test
    void reutilizaElCodigoVigente() {
        CodigoQR existente = new CodigoQR();
        existente.setIdQR(7L);
        when(establecimientos.buscarPorId(em, 1L)).thenReturn(Optional.of(comercio("ACTIVO")));
        when(codigos.buscarVigentePorComercio(eq(em), eq(1L), any())).thenReturn(Optional.of(existente));

        assertEquals(7L, qr.generar(1L));
        verify(codigos, never()).guardar(any(), any());
    }

    @Test
    void unComercioInactivoNoRecibeCodigo() {
        when(establecimientos.buscarPorId(em, 1L)).thenReturn(Optional.of(comercio("INACTIVO")));

        assertThrows(ExcepcionNegocio.class, () -> qr.generar(1L));
        verify(codigos, never()).guardar(any(), any());
    }
}
