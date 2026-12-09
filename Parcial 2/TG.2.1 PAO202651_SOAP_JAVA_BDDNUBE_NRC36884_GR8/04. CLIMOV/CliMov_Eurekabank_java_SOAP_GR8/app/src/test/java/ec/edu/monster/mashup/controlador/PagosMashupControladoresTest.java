package ec.edu.monster.mashup.controlador;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.mashup.ClienteMashupFalso;
import ec.edu.monster.mashup.modelo.AccesoMashup;
import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.DatosComercio;
import ec.edu.monster.mashup.modelo.PagoDetalle;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.servicios.BancaMashupServicio;
import ec.edu.monster.mashup.servicios.PagosMashupServicio;
import ec.edu.monster.mashup.vista.TextosMashup;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/** Pagos con QR del Mashup: lectura, confirmación idempotente, comprobante, historial y sesión no válida. */
public class PagosMashupControladoresTest {

    private static final String TOKEN = "a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0";

    @Rule
    public InstantTaskExecutorRule reglaLiveData = new InstantTaskExecutorRule();

    private final SesionMashup sesion = new SesionMashup();
    private ExcepcionServicio errorEnIdentificar;
    private ExcepcionServicio errorEnPagar;
    private List<CuentaResumen> cuentas;
    private ClienteMashupFalso cliente;
    private PagosMashupServicio pagos;
    private BancaMashupServicio banca;
    private final AtomicInteger claves = new AtomicInteger();

    @Before
    public void preparar() {
        sesion.iniciar("monster", "monster9", "Usuario Monster", "CLIENTE");
        cuentas = new ArrayList<>();
        cuentas.add(new CuentaResumen(7L, "22000011111", "AHORROS", new BigDecimal("1000.00"), "USD", "ACTIVA"));
        cuentas.add(new CuentaResumen(8L, "22000022222", "CORRIENTE", new BigDecimal("50.00"), "USD", "INACTIVA"));
        cliente = new ClienteMashupFalso() {
            @Override
            public DatosComercio identificarComercio(AccesoMashup acceso, String token) {
                registrar("identificar(" + token + ")", acceso);
                if (errorEnIdentificar != null) {
                    throw errorEnIdentificar;
                }
                return new DatosComercio("Supermercado Los Andes", "1799999999001", "Av. Principal y Calle Central");
            }

            @Override
            public List<CuentaResumen> cuentas(AccesoMashup acceso) {
                registrar("cuentas", acceso);
                return cuentas;
            }

            @Override
            public String pagar(AccesoMashup acceso, String idCuenta, String token, String importe, String clave) {
                registrar("pagar(" + idCuenta + "," + token + "," + importe + "," + clave + ")", acceso);
                if (errorEnPagar != null) {
                    throw errorEnPagar;
                }
                return "EB-123";
            }

            @Override
            public PagoDetalle comprobante(AccesoMashup acceso, String referencia) {
                registrar("comprobante(" + referencia + ")", acceso);
                return pago(referencia);
            }

            @Override
            public List<PagoDetalle> historialPagos(AccesoMashup acceso) {
                registrar("historial", acceso);
                List<PagoDetalle> lista = new ArrayList<>();
                lista.add(pago("EB-2"));
                lista.add(pago("EB-1"));
                return lista;
            }
        };
        pagos = new PagosMashupServicio(cliente, sesion);
        banca = new BancaMashupServicio(cliente, sesion);
    }

    private static PagoDetalle pago(String referencia) {
        return new PagoDetalle(referencia, "Usuario Monster", "Supermercado Los Andes", new BigDecimal("3.00"), "USD",
                "22000011111", "CONFIRMADO", "2026-12-01T16:49:29");
    }

    private ConfirmarPagoMashupControlador confirmacion() {
        Supplier<String> generador = () -> "clave-" + claves.incrementAndGet();
        return new ConfirmarPagoMashupControlador(pagos, banca, sesion, generador, Runnable::run);
    }

    private static DatosConfirmacionPago datos(ConfirmarPagoMashupControlador c) {
        return c.getEstado().getValue().datos.valor;
    }

    // ---- Lectura del código ----

    @Test
    public void unCodigoValidoSeNormalizaYNoMuestraError() {
        PagoQrMashupControlador c = new PagoQrMashupControlador(sesion);

        assertEquals(TOKEN, c.leer("  EUREKABANK|PAY|" + TOKEN.toUpperCase() + " "));
        assertNull(c.getMensaje().getValue());
    }

    @Test
    public void unCodigoInvalidoMuestraElErrorYNoAbreLaConfirmacion() {
        PagoQrMashupControlador c = new PagoQrMashupControlador(sesion);

        assertNull(c.leer("EUREKABANK|PAY|123"));
        assertEquals("Código QR no válido", c.getMensaje().getValue());
        assertNull(c.leer(""));
        assertNull(c.leer(null));
    }

    @Test
    public void unCodigoValidoLimpiaElErrorAnterior() {
        PagoQrMashupControlador c = new PagoQrMashupControlador(sesion);
        c.leer("mal");

        c.leer(TOKEN);

        assertNull(c.getMensaje().getValue());
    }

    @Test
    public void elMotivoDeLaConfirmacionSeMuestraEnLaLectura() {
        PagoQrMashupControlador c = new PagoQrMashupControlador(sesion);

        c.rechazado("El código QR ha expirado");

        assertEquals("El código QR ha expirado", c.getMensaje().getValue());
        c.limpiar();
        assertNull(c.getMensaje().getValue());
    }

    // ---- Confirmación ----

    @Test
    public void alAbrirIdentificaElComercioYSoloOfreceLasCuentasActivas() {
        ConfirmarPagoMashupControlador c = confirmacion();

        c.abrir(TOKEN);

        DatosConfirmacionPago d = datos(c);
        assertTrue(d.cargado);
        assertEquals("Supermercado Los Andes", d.comercio.getNombre());
        assertEquals(1, d.cuentas.size());
        assertEquals(Long.valueOf(7), d.cuentas.get(0).getId());
        assertEquals("clave-1", d.clave);
        assertNull(d.referencia);
        // Identificar no paga
        assertFalse(cliente.llamadas.toString().contains("pagar("));
    }

    @Test
    public void abrirDeNuevoAlRotarNoRepiteLaConsultaNiCambiaLaClave() {
        ConfirmarPagoMashupControlador c = confirmacion();
        c.abrir(TOKEN);
        int llamadas = cliente.llamadas.size();

        c.abrir(TOKEN);

        assertEquals(llamadas, cliente.llamadas.size());
        assertEquals("clave-1", datos(c).clave);
    }

    @Test
    public void siElServidorRechazaElCodigoQuedaElErrorYLaPantallaSinCargar() {
        errorEnIdentificar = new ExcepcionServicio("MSH-002", "El código QR ha expirado");
        ConfirmarPagoMashupControlador c = confirmacion();

        c.abrir(TOKEN);

        assertTrue(c.getEstado().getValue().error);
        assertEquals("El código QR ha expirado", c.getEstado().getValue().mensaje);
        assertFalse(datos(c).cargado);
    }

    @Test
    public void pagarEnviaLaCuentaElTokenElImporteYLaClaveDeIdempotencia() {
        ConfirmarPagoMashupControlador c = confirmacion();
        c.abrir(TOKEN);

        c.pagar("7", "3.00");

        assertEquals("EB-123", datos(c).referencia);
        assertFalse(c.getEstado().getValue().error);
        assertTrue(cliente.llamadas.contains("pagar(7," + TOKEN + ",3.00,clave-1)"));
    }

    @Test
    public void unPagoRechazadoConservaTodoYReintentaConLaMismaClave() {
        ConfirmarPagoMashupControlador c = confirmacion();
        c.abrir(TOKEN);
        errorEnPagar = new ExcepcionServicio("MSH-002", "Saldo insuficiente");

        c.pagar("7", "999999");

        assertTrue(c.getEstado().getValue().error);
        assertEquals("Saldo insuficiente", c.getEstado().getValue().mensaje);
        assertNull(datos(c).referencia);
        assertTrue(datos(c).cargado);
        assertEquals(1, datos(c).cuentas.size());

        errorEnPagar = null;
        c.pagar("7", "5.00");

        assertEquals("EB-123", datos(c).referencia);
        // Los dos envíos llevaron la misma clave: el servidor nunca puede cobrar dos veces por esta solicitud
        assertTrue(cliente.llamadas.contains("pagar(7," + TOKEN + ",999999,clave-1)"));
        assertTrue(cliente.llamadas.contains("pagar(7," + TOKEN + ",5.00,clave-1)"));
        assertEquals(1, claves.get());
    }

    @Test
    public void sinCuentasActivasNoSeLlamaAlServidor() {
        cuentas.remove(0);
        ConfirmarPagoMashupControlador c = confirmacion();
        c.abrir(TOKEN);
        assertTrue(datos(c).cuentas.isEmpty());

        c.pagar("7", "3.00");

        assertEquals(TextosMashup.SIN_CUENTAS_ACTIVAS, c.getEstado().getValue().mensaje);
        assertFalse(cliente.llamadas.toString().contains("pagar("));
    }

    @Test
    public void auth001AlPagarCierraLaSesion() {
        ConfirmarPagoMashupControlador c = confirmacion();
        c.abrir(TOKEN);
        errorEnPagar = new ExcepcionServicio("AUTH-001", "x");

        c.pagar("7", "3.00");

        assertTrue(c.getEstado().getValue().datos.sesionNoValida);
        assertFalse(sesion.estaActiva());
    }

    // ---- Comprobante e historial ----

    @Test
    public void elComprobanteSeConsultaUnaVezYSeFormateaComoEnElWeb() {
        ComprobanteMashupControlador c = new ComprobanteMashupControlador(pagos, sesion, Runnable::run);

        c.cargar("EB-123");
        c.cargar("EB-123");

        PagoDetalle p = c.getEstado().getValue().datos.valor;
        assertEquals("EB-123", p.getReferencia());
        assertEquals("USD 3.00", p.getImporteTexto());
        assertEquals("01/12/2026 16:49:29", p.getFechaTexto());
        assertEquals(1, cliente.llamadas.size());
    }

    @Test
    public void unComprobanteQueElServidorNoEntregaMuestraSuMensaje() {
        cliente = new ClienteMashupFalso() {
            @Override
            public PagoDetalle comprobante(AccesoMashup acceso, String referencia) {
                throw new ExcepcionServicio("MSH-001", "El comprobante no está disponible");
            }
        };
        ComprobanteMashupControlador c = new ComprobanteMashupControlador(
                new PagosMashupServicio(cliente, sesion), sesion, Runnable::run);

        c.cargar("EB-ajeno");

        assertTrue(c.getEstado().getValue().error);
        assertEquals("El comprobante no está disponible", c.getEstado().getValue().mensaje);
        assertNull(c.getEstado().getValue().datos.valor);
    }

    @Test
    public void elHistorialLlegaEnElOrdenDelServidorYSeConsultaUnaVez() {
        HistorialPagosMashupControlador c = new HistorialPagosMashupControlador(pagos, sesion, Runnable::run);

        c.cargar();
        c.cargar();

        List<PagoDetalle> lista = c.getEstado().getValue().datos.valor;
        assertEquals(2, lista.size());
        assertEquals("EB-2", lista.get(0).getReferencia());
        assertEquals(1, cliente.llamadas.size());
    }

    @Test
    public void sinSesionElServicioDePagosNoLlamaAlServidor() {
        sesion.limpiar();

        try {
            pagos.historial();
            org.junit.Assert.fail("Debía lanzar ExcepcionServicio");
        } catch (ExcepcionServicio e) {
            assertEquals("AUTH-001", e.getCodigo());
        }
        assertTrue(cliente.llamadas.isEmpty());
    }

    @Test
    public void elServicioRecortaLosValoresAntesDeEnviarlos() {
        pagos.pagar(" 7 ", " " + TOKEN + " ", " 3.00 ", " k ");

        assertEquals("pagar(7," + TOKEN + ",3.00,k)", cliente.llamadas.get(0));
    }
}
