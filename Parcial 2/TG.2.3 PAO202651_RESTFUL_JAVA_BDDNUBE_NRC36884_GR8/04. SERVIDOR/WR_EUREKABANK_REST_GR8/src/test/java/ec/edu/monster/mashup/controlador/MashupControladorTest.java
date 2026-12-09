package ec.edu.monster.mashup.controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ec.edu.monster.dto.Resultado;
import ec.edu.monster.excepciones.CodigoError;
import ec.edu.monster.excepciones.ExcepcionMonster;
import ec.edu.monster.mashup.api.contrato.ContratoMashup;
import ec.edu.monster.mashup.controlador.MashupControlador.Acceso;
import ec.edu.monster.mashup.model.ComercioResumen;
import ec.edu.monster.mashup.model.CuentaResumen;
import ec.edu.monster.mashup.model.UsuarioSesion;
import ec.edu.monster.mashup.service.AutenticacionService;
import ec.edu.monster.mashup.service.CuentaService;
import ec.edu.monster.mashup.service.EstablecimientoService;
import ec.edu.monster.mashup.service.ExcepcionNegocio;
import ec.edu.monster.mashup.service.PagoService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Autenticación por petición, reglas de rol y traducción de errores, sin base de datos ni red. */
class MashupControladorTest {

    private static final Acceso CLIENTE = new Acceso("jperez", "Cliente123*", "127.0.0.1");
    private static final Acceso ADMIN = new Acceso("admin", "Admin123*", "127.0.0.1");

    private AutenticacionService autenticacion;
    private CuentaService cuentas;
    private EstablecimientoService establecimientos;
    private PagoService pagos;
    private MashupControlador controlador;

    @BeforeEach
    void preparar() {
        autenticacion = mock(AutenticacionService.class);
        cuentas = mock(CuentaService.class);
        establecimientos = mock(EstablecimientoService.class);
        pagos = mock(PagoService.class);
        controlador = new MashupControlador(new ServiciosMashup(autenticacion, null, cuentas, null, null,
                establecimientos, null, pagos, null));
        when(autenticacion.autenticar("jperez", "Cliente123*", "127.0.0.1"))
                .thenReturn(new UsuarioSesion(1L, "Juan Pérez", UsuarioSesion.ROL_CLIENTE));
        when(autenticacion.autenticar("admin", "Admin123*", "127.0.0.1"))
                .thenReturn(new UsuarioSesion(3L, "Administrador EurekaBank", UsuarioSesion.ROL_ADMIN));
    }

    @Test
    void elLoginExitosoDevuelveLosDatosDeLaSesionSinClave() {
        Resultado<ContratoMashup.Sesion> r = controlador.login("jperez", "Cliente123*", "127.0.0.1");

        assertEquals(Resultado.Estado.OK, r.estado());
        assertEquals(new ContratoMashup.Sesion("1", "Juan Pérez", "CLIENTE"), r.datos());
    }

    @Test
    void lasCredencialesInvalidasSalenComoAuth001ConElMensajeDelServicio() {
        when(autenticacion.autenticar("jperez", "mala", "127.0.0.1")).thenThrow(
                new ExcepcionNegocio(ExcepcionNegocio.Tipo.AUTENTICACION, "Usuario o contraseña incorrectos"));

        Resultado<ContratoMashup.Sesion> r = controlador.login("jperez", "mala", "127.0.0.1");

        assertEquals(Resultado.Estado.ERROR, r.estado());
        assertEquals("AUTH-001", r.codigo());
        assertEquals("Usuario o contraseña incorrectos", r.mensaje());
    }

    @Test
    void elBloqueoPorIntentosSaleComoAuth002() {
        when(autenticacion.autenticar("jperez", "x", "127.0.0.1")).thenThrow(
                new ExcepcionNegocio(ExcepcionNegocio.Tipo.BLOQUEO, "Demasiados intentos fallidos"));

        assertEquals("AUTH-002", controlador.login("jperez", "x", "127.0.0.1").codigo());
    }

    @Test
    void unAdministradorNoPuedeUsarLasOperacionesDelCliente() {
        assertEquals("PERM-001", controlador.cuentas(ADMIN).codigo());
        assertEquals("PERM-001", controlador.pagar(ADMIN, "1", "t", "1.00", "k").codigo());
        verifyNoInteractions(cuentas, pagos);
    }

    @Test
    void unClienteNoPuedeUsarLasOperacionesDelAdministrador() {
        assertEquals("PERM-001", controlador.comercios(CLIENTE).codigo());
        assertEquals("PERM-001", controlador.registrarComercio(CLIENTE, "n", "r", "d", "t", "c").codigo());
        assertEquals("PERM-001", controlador.generarQr(CLIENTE, "1").codigo());
        verifyNoInteractions(establecimientos);
    }

    @Test
    void elClienteSoloVeSusCuentas() {
        when(cuentas.listar(1L)).thenReturn(List.of(
                new CuentaResumen(1L, "22000012345", "AHORROS", new BigDecimal("2500.00"), "USD", "ACTIVA")));

        Resultado<List<ContratoMashup.Cuenta>> r = controlador.cuentas(CLIENTE);

        assertEquals(List.of(new ContratoMashup.Cuenta("1", "22000012345", "AHORROS", "2500.00", "USD", "ACTIVA")),
                r.datos());
        verify(cuentas).listar(1L);
    }

    @Test
    void elAdministradorListaLosComercios() {
        when(establecimientos.listar()).thenReturn(List.of(
                new ComercioResumen(1L, "Supermercado", "1799999999001", "99000012345", "ACTIVO", null, null)));

        Resultado<List<ContratoMashup.Comercio>> r = controlador.comercios(ADMIN);

        assertEquals("1", r.datos().get(0).id());
        assertEquals(null, r.datos().get(0).idQR());
    }

    @Test
    void unValorIlegibleSeRechazaComoDato001SinTocarLaCuenta() {
        Resultado<ContratoMashup.Operacion> r = controlador.depositar(CLIENTE, "1", "abc");

        assertEquals("DATA-001", r.codigo());
        verify(cuentas, never()).depositar(anyLong(), any(), any());
    }

    @Test
    void laClaveDePagoAusenteOExcesivaSeRechazaSinPagar() {
        assertEquals("DATA-001", controlador.pagar(CLIENTE, "1", "t", "1.00", null).codigo());
        assertEquals("DATA-001", controlador.pagar(CLIENTE, "1", "t", "1.00", "x".repeat(65)).codigo());
        verifyNoInteractions(pagos);
    }

    @Test
    void unIdentificadorIlegibleEquivaleAUnaCuentaInexistente() {
        when(cuentas.historial(1L, null)).thenThrow(
                new ExcepcionNegocio(ExcepcionNegocio.Tipo.NO_ENCONTRADO, "La cuenta no existe"));

        Resultado<List<ContratoMashup.Movimiento>> r = controlador.movimientos(CLIENTE, "no-es-un-numero");

        assertEquals("MSH-001", r.codigo());
        assertEquals("La cuenta no existe", r.mensaje());
    }

    @Test
    void unFalloInesperadoSaleComoErr500SinDetalles() {
        when(cuentas.listar(1L)).thenThrow(new IllegalStateException("detalle interno secreto"));

        Resultado<List<ContratoMashup.Cuenta>> r = controlador.cuentas(CLIENTE);

        assertEquals("ERR-500", r.codigo());
        assertEquals(CodigoError.ERR_500.getMensaje(), r.mensaje());
    }

    @Test
    void cadaTipoDeErrorDeNegocioTieneSuCodigoDelCatalogo() {
        assertEquals(CodigoError.DATA_001, traducir(ExcepcionNegocio.Tipo.VALIDACION));
        assertEquals(CodigoError.AUTH_001, traducir(ExcepcionNegocio.Tipo.AUTENTICACION));
        assertEquals(CodigoError.AUTH_002, traducir(ExcepcionNegocio.Tipo.BLOQUEO));
        assertEquals(CodigoError.MSH_001, traducir(ExcepcionNegocio.Tipo.NO_ENCONTRADO));
        assertEquals(CodigoError.MSH_002, traducir(ExcepcionNegocio.Tipo.OPERACION));
        assertEquals(CodigoError.MSH_003, traducir(ExcepcionNegocio.Tipo.CONFLICTO));
        assertEquals(CodigoError.MSH_004, traducir(ExcepcionNegocio.Tipo.SERVICIO_EXTERNO));
    }

    private static CodigoError traducir(ExcepcionNegocio.Tipo tipo) {
        ExcepcionMonster e = MashupControlador.traducir(new ExcepcionNegocio(tipo, "mensaje específico"));
        assertEquals("mensaje específico", e.getMessage());
        assertNotNull(e.getError());
        return e.getError();
    }
}
