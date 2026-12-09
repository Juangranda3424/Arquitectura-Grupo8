package ec.edu.monster.mashup.controlador;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.mashup.ClienteMashupFalso;
import ec.edu.monster.mashup.modelo.AccesoMashup;
import ec.edu.monster.mashup.modelo.ComercioResumen;
import ec.edu.monster.mashup.modelo.ImagenQr;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.modelo.SolicitudComercio;
import ec.edu.monster.mashup.servicios.ComerciosMashupServicio;
import ec.edu.monster.mashup.vista.TextosMashup;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/** Comercios del administrador: lista, alta, generación del QR, el QR mismo y sesión no válida. */
public class ComerciosMashupControladorTest {

    @Rule
    public InstantTaskExecutorRule reglaLiveData = new InstantTaskExecutorRule();

    private final SesionMashup sesion = new SesionMashup();
    private final List<ComercioResumen> servidor = new ArrayList<>();
    private ExcepcionServicio errorEnRegistrar;
    private ExcepcionServicio errorEnGenerar;
    private SolicitudComercio ultimaSolicitud;
    private ClienteMashupFalso cliente;
    private ComerciosMashupServicio servicio;

    @Before
    public void preparar() {
        sesion.iniciar("admin", "Admin123*", "Administrador EurekaBank", "ADMIN");
        servidor.add(new ComercioResumen(1L, "Supermercado Los Andes", "1799999999001", "99000012345", "ACTIVO", 1L,
                "a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0"));
        servidor.add(new ComercioResumen(2L, "Farmacia La Salud", "1788888888001", "99000054321", "INACTIVO", null, null));
        servidor.add(new ComercioResumen(3L, "Panadería", "1790000000001", "99000099999", "ACTIVO", null, null));
        cliente = new ClienteMashupFalso() {
            @Override
            public List<ComercioResumen> comercios(AccesoMashup acceso) {
                registrar("comercios", acceso);
                return new ArrayList<>(servidor);
            }

            @Override
            public List<ComercioResumen> registrarComercio(AccesoMashup acceso, SolicitudComercio solicitud) {
                registrar("registrar(" + solicitud.getRuc() + ")", acceso);
                ultimaSolicitud = solicitud;
                if (errorEnRegistrar != null) {
                    throw errorEnRegistrar;
                }
                servidor.add(new ComercioResumen(4L, solicitud.getNombre(), solicitud.getRuc(), "99000011111", "ACTIVO",
                        null, null));
                return new ArrayList<>(servidor);
            }

            @Override
            public ImagenQr generarQr(AccesoMashup acceso, String idComercio) {
                registrar("generarQr(" + idComercio + ")", acceso);
                if (errorEnGenerar != null) {
                    throw errorEnGenerar;
                }
                // El servidor deja el código vigente del comercio
                servidor.set(2, new ComercioResumen(3L, "Panadería", "1790000000001", "99000099999", "ACTIVO", 9L,
                        "d1e6a338-9f7c-4b2a-9d80-3c4e5f6a7b82"));
                return new ImagenQr(9L, "EUREKABANK|PAY|d1e6a338-9f7c-4b2a-9d80-3c4e5f6a7b82", "AQID");
            }

            @Override
            public ImagenQr qr(AccesoMashup acceso, String idQr) {
                registrar("qr(" + idQr + ")", acceso);
                return new ImagenQr(Long.valueOf(idQr), "EUREKABANK|PAY|x", "AQID");
            }
        };
        servicio = new ComerciosMashupServicio(cliente, sesion);
    }

    private ComerciosMashupControlador controlador() {
        return new ComerciosMashupControlador(servicio, sesion, Runnable::run);
    }

    private static DatosComerciosMashup datos(ComerciosMashupControlador c) {
        return c.getEstado().getValue().datos.valor;
    }

    private static SolicitudComercio solicitud() {
        return new SolicitudComercio(" Tienda Nueva ", "1791234567001", " Calle 1 ", "", " nueva@test.example ");
    }

    @Test
    public void alAbrirCargaLaListaUnaSolaVez() {
        ComerciosMashupControlador c = controlador();

        c.abrir();
        c.abrir();

        assertTrue(datos(c).cargado);
        assertEquals(3, datos(c).comercios.size());
        assertEquals(1, cliente.llamadas.size());
        assertEquals("admin", cliente.ultimoAcceso.getUsuario());
        assertNull(datos(c).qrParaAbrir);
    }

    @Test
    public void unAltaCorrectaMuestraElExitoLaListaActualizadaYCuentaElRegistro() {
        ComerciosMashupControlador c = controlador();
        c.abrir();
        assertEquals(0, datos(c).registros);

        c.registrar(solicitud());

        assertFalse(c.getEstado().getValue().error);
        assertEquals(TextosMashup.COMERCIO_REGISTRADO, c.getEstado().getValue().mensaje);
        assertEquals(4, datos(c).comercios.size());
        assertEquals(1, datos(c).registros);
        // los datos llegan recortados al servidor
        assertEquals("Tienda Nueva", ultimaSolicitud.getNombre());
        assertEquals("Calle 1", ultimaSolicitud.getDireccion());
        assertEquals("nueva@test.example", ultimaSolicitud.getCorreo());
        assertEquals("", ultimaSolicitud.getTelefono());
    }

    @Test
    public void unAltaRechazadaMuestraElMensajeConservaLaListaYNoCuentaElRegistro() {
        ComerciosMashupControlador c = controlador();
        c.abrir();
        errorEnRegistrar = new ExcepcionServicio("DATA-001", "El RUC debe tener 13 dígitos");

        c.registrar(solicitud());

        assertTrue(c.getEstado().getValue().error);
        assertEquals("El RUC debe tener 13 dígitos", c.getEstado().getValue().mensaje);
        assertEquals(3, datos(c).comercios.size());
        assertEquals(0, datos(c).registros);
    }

    @Test
    public void generarElQrActualizaLaListaYDejaElCodigoParaAbrir() {
        ComerciosMashupControlador c = controlador();
        c.abrir();

        c.generarQr("3");

        assertEquals(Long.valueOf(9), datos(c).qrParaAbrir);
        assertTrue(cliente.llamadas.contains("generarQr(3)"));
        ComercioResumen panaderia = datos(c).comercios.get(2);
        assertEquals(Long.valueOf(9), panaderia.getIdQr());
        assertEquals("EUREKABANK|PAY|d1e6a338-9f7c-4b2a-9d80-3c4e5f6a7b82", panaderia.getContenidoQr());
    }

    @Test
    public void siFallaLaGeneracionNoQuedaNingunCodigoParaAbrir() {
        ComerciosMashupControlador c = controlador();
        c.abrir();
        c.generarQr("3");
        errorEnGenerar = new ExcepcionServicio("MSH-001", "El comercio no está disponible");

        c.generarQr("2");

        assertTrue(c.getEstado().getValue().error);
        assertEquals("El comercio no está disponible", c.getEstado().getValue().mensaje);
        assertNull("el código anterior no debe volver a abrirse", datos(c).qrParaAbrir);
    }

    @Test
    public void unAltaDespuesDeGenerarNoDejaElCodigoAnteriorParaAbrir() {
        ComerciosMashupControlador c = controlador();
        c.abrir();
        c.generarQr("3");

        c.registrar(solicitud());

        assertNull(datos(c).qrParaAbrir);
    }

    @Test
    public void auth001OPermisoDenegadoSeTratanComoSesionNoValidaOMensaje() {
        ComerciosMashupControlador c = controlador();
        c.abrir();
        errorEnRegistrar = new ExcepcionServicio("AUTH-001", "x");

        c.registrar(solicitud());

        assertTrue(c.getEstado().getValue().datos.sesionNoValida);
        assertFalse(sesion.estaActiva());
    }

    @Test
    public void unClienteSinPermisoRecibeElMensajeDelServidor() {
        ClienteMashupFalso denegado = new ClienteMashupFalso() {
            @Override
            public List<ComercioResumen> comercios(AccesoMashup acceso) {
                throw new ExcepcionServicio("PERM-001", "No tiene permiso para esta operación");
            }
        };
        ComerciosMashupControlador c = new ComerciosMashupControlador(
                new ComerciosMashupServicio(denegado, sesion), sesion, Runnable::run);

        c.abrir();

        assertEquals("No tiene permiso para esta operación", c.getEstado().getValue().mensaje);
        assertFalse(datos(c).cargado);
        assertTrue(sesion.estaActiva());
    }

    // ---- Código QR ----

    @Test
    public void elQrSeConsultaUnaVezYSuNombreDeArchivoEsElDelWeb() {
        QrComercioMashupControlador c = new QrComercioMashupControlador(servicio, sesion, Runnable::run);

        c.cargar("9");
        c.cargar("9");

        ImagenQr qr = c.getEstado().getValue().datos.valor;
        assertEquals(Long.valueOf(9), qr.getIdQr());
        assertEquals("qr-comercio-9.png", qr.nombreArchivo());
        assertEquals(1, cliente.llamadas.size());
    }

    @Test
    public void sinSesionElServicioDeComerciosNoLlamaAlServidor() {
        sesion.limpiar();

        try {
            servicio.comercios();
            org.junit.Assert.fail("Debía lanzar ExcepcionServicio");
        } catch (ExcepcionServicio e) {
            assertEquals("AUTH-001", e.getCodigo());
        }
        assertTrue(cliente.llamadas.isEmpty());
    }
}
