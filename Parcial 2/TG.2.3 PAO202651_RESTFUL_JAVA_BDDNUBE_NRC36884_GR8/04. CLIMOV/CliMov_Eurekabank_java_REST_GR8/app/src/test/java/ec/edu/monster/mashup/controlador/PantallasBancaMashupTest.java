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
import ec.edu.monster.mashup.modelo.PerfilCliente;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.servicios.AutenticacionMashupServicio;
import ec.edu.monster.mashup.servicios.BancaMashupServicio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/** Perfil, cuentas, panel por rol y el servicio de banca (credenciales y limpieza de los datos de pantalla). */
public class PantallasBancaMashupTest {

    @Rule
    public InstantTaskExecutorRule reglaLiveData = new InstantTaskExecutorRule();

    private final SesionMashup sesion = new SesionMashup();
    private ExcepcionServicio error;
    private ClienteMashupFalso cliente;
    private BancaMashupServicio banca;

    @Before
    public void preparar() {
        sesion.iniciar("monster", "monster9", "Usuario Monster", "CLIENTE");
        cliente = new ClienteMashupFalso() {
            @Override
            public PerfilCliente perfil(AccesoMashup acceso) {
                registrar("perfil", acceso);
                if (error != null) {
                    throw error;
                }
                return new PerfilCliente("Usuario Monster", "1755555555", "monster@eurekabank.example", null);
            }

            @Override
            public List<CuentaResumen> cuentas(AccesoMashup acceso) {
                registrar("cuentas", acceso);
                if (error != null) {
                    throw error;
                }
                List<CuentaResumen> cuentas = new ArrayList<>();
                cuentas.add(new CuentaResumen(7L, "22000011111", "AHORROS", new BigDecimal("2500"), "USD", "ACTIVA"));
                return cuentas;
            }
        };
        banca = new BancaMashupServicio(cliente, sesion);
    }

    // ---- Perfil ----

    @Test
    public void elPerfilSeConsultaUnaVezYSeConservaAlRotar() {
        PerfilMashupControlador c = new PerfilMashupControlador(banca, sesion, Runnable::run);

        c.cargar();
        c.cargar();

        assertEquals("Usuario Monster", c.getEstado().getValue().datos.valor.getNombreCompleto());
        assertNull(c.getEstado().getValue().datos.valor.getTelefono());
        assertEquals(1, cliente.llamadas.size());
    }

    @Test
    public void unErrorAlConsultarElPerfilSeMuestraYPermiteReintentar() {
        PerfilMashupControlador c = new PerfilMashupControlador(banca, sesion, Runnable::run);
        error = new ExcepcionServicio(ExcepcionServicio.RED, ExcepcionServicio.MENSAJE_RED);

        c.cargar();
        assertTrue(c.getEstado().getValue().error);
        assertNull(c.getEstado().getValue().datos.valor);

        error = null;
        c.cargar();
        assertEquals("1755555555", c.getEstado().getValue().datos.valor.getIdentificacion());
    }

    // ---- Cuentas ----

    @Test
    public void lasCuentasSeConsultanUnaVezYSeFormateanComoEnElWeb() {
        CuentasMashupControlador c = new CuentasMashupControlador(banca, sesion, Runnable::run);

        c.cargar();
        c.cargar();

        List<CuentaResumen> cuentas = c.getEstado().getValue().datos.valor;
        assertEquals(1, cuentas.size());
        assertEquals("2,500.00", cuentas.get(0).getSaldoTexto());
        assertEquals(1, cliente.llamadas.size());
    }

    @Test
    public void auth001AlConsultarLasCuentasCierraLaSesion() {
        CuentasMashupControlador c = new CuentasMashupControlador(banca, sesion, Runnable::run);
        error = new ExcepcionServicio("AUTH-001", "x");

        c.cargar();

        assertTrue(c.getEstado().getValue().datos.sesionNoValida);
        assertFalse(sesion.estaActiva());
    }

    // ---- Panel por rol ----

    private List<String> claves(SesionMashup s) {
        DashboardMashupControlador panel = new DashboardMashupControlador(
                new AutenticacionMashupServicio(cliente, s), s);
        List<String> claves = new ArrayList<>();
        for (OpcionMashup o : panel.opciones()) {
            claves.add(o.clave);
        }
        return claves;
    }

    @Test
    public void elClienteVeSusModulosYNoElDeComercios() {
        List<String> claves = claves(sesion);

        assertEquals(java.util.Arrays.asList(OpcionMashup.CUENTAS, OpcionMashup.MOVIMIENTOS, OpcionMashup.CONVERSION,
                OpcionMashup.PAGO_QR, OpcionMashup.HISTORIAL_PAGOS, OpcionMashup.AGENCIAS, OpcionMashup.PERFIL), claves);
    }

    @Test
    public void elAdministradorSoloVeComerciosAgenciasYPerfil() {
        SesionMashup admin = new SesionMashup();
        admin.iniciar("admin", "Admin123*", "Administrador", "ADMIN");

        assertEquals(java.util.Arrays.asList(OpcionMashup.COMERCIOS, OpcionMashup.AGENCIAS, OpcionMashup.PERFIL),
                claves(admin));
    }

    // ---- Servicio de banca ----

    @Test
    public void elServicioDeBancaLlevaLasCredencialesDeLaSesionEnCadaLlamada() {
        banca.cuentas();

        assertEquals("monster", cliente.ultimoAcceso.getUsuario());
        assertEquals("monster9", cliente.ultimoAcceso.getClave());
    }

    @Test
    public void sinSesionElServicioResponde401YNoLlamaAlServidor() {
        sesion.limpiar();

        try {
            banca.cuentas();
            org.junit.Assert.fail("Debía lanzar ExcepcionServicio");
        } catch (ExcepcionServicio e) {
            assertEquals("AUTH-001", e.getCodigo());
        }
        assertTrue(cliente.llamadas.isEmpty());
    }

    @Test
    public void elServicioNormalizaLosCodigosDeMonedaYRecortaLosValores() {
        final List<String> vistos = new ArrayList<>();
        ClienteMashupFalso otro = new ClienteMashupFalso() {
            @Override
            public ec.edu.monster.mashup.modelo.Conversion convertirImporte(AccesoMashup a, String importe,
                    String origen, String destino) {
                vistos.add(importe + "|" + origen + "|" + destino);
                return null;
            }
        };

        new BancaMashupServicio(otro, sesion).convertirImporte(" 100 ", " usd ", "eur");

        assertEquals("100|USD|EUR", vistos.get(0));
    }
}
