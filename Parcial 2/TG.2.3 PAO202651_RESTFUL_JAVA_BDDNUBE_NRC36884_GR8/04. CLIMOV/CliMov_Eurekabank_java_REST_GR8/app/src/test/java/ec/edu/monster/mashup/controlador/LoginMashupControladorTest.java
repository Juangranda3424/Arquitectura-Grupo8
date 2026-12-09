package ec.edu.monster.mashup.controlador;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import ec.edu.monster.controlador.ControladorBase;
import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.mashup.api.ClienteMashup;
import ec.edu.monster.mashup.modelo.AccesoMashup;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.modelo.UsuarioMashup;
import ec.edu.monster.mashup.servicios.AutenticacionMashupServicio;
import ec.edu.monster.mashup.vista.TextosMashup;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/** Acceso y panel del Mashup: validación local, sesión propia, errores del servidor y cierre de sesión. */
public class LoginMashupControladorTest {

    @Rule
    public InstantTaskExecutorRule reglaLiveData = new InstantTaskExecutorRule();

    private final SesionMashup sesion = new SesionMashup();
    private final List<String> llamadas = new ArrayList<>();
    private ExcepcionServicio errorDelServidor;
    private AutenticacionMashupServicio servicio;

    /** Cliente que solo implementa el login; cualquier otra operación sería un error de la prueba. */
    private ClienteMashup clienteFalso() {
        InvocationHandler manejador = (proxy, metodo, args) -> {
            if (!"login".equals(metodo.getName())) {
                throw new UnsupportedOperationException(metodo.getName());
            }
            llamadas.add("login(" + args[0] + ")");
            if (errorDelServidor != null) {
                throw errorDelServidor;
            }
            return new UsuarioMashup(6L, "Usuario Monster", "CLIENTE");
        };
        return (ClienteMashup) Proxy.newProxyInstance(ClienteMashup.class.getClassLoader(),
                new Class<?>[] {ClienteMashup.class}, manejador);
    }

    @Before
    public void preparar() {
        servicio = new AutenticacionMashupServicio(clienteFalso(), sesion);
    }

    private LoginMashupControlador controlador() {
        return new LoginMashupControlador(servicio, sesion, Runnable::run);
    }

    @Test
    public void conUsuarioOClaveVaciosNoLlamaAlServidor() {
        LoginMashupControlador c = controlador();

        c.iniciarSesion("  ", "x");
        assertEquals(TextosMashup.CAMPOS_VACIOS, c.getEstado().getValue().mensaje);
        assertTrue(c.getEstado().getValue().error);

        c.iniciarSesion("monster", "");
        assertEquals(TextosMashup.CAMPOS_VACIOS, c.getEstado().getValue().mensaje);
        c.iniciarSesion(null, null);
        assertTrue(llamadas.isEmpty());
        assertFalse(sesion.estaActiva());
    }

    @Test
    public void unLoginCorrectoIniciaLaSesionDelMashupYAvisaQueEstaAutenticado() {
        LoginMashupControlador c = controlador();
        assertFalse(c.getEstado().getValue().datos);

        c.iniciarSesion("  monster ", "monster9");

        ControladorBase.Estado<Boolean> estado = c.getEstado().getValue();
        assertTrue(estado.datos);
        assertFalse(estado.error);
        assertEquals("login(monster)", llamadas.get(0));
        assertTrue(sesion.estaActiva());
        assertEquals("monster", sesion.getUsuario());
        assertEquals("Usuario Monster", sesion.getNombre());
        assertFalse(sesion.esAdmin());
        AccesoMashup acceso = sesion.acceso();
        assertEquals("monster", acceso.getUsuario());
        assertEquals("monster9", acceso.getClave());
    }

    @Test
    public void unErrorDelServidorSeMuestraConSuMensajeYNoIniciaSesion() {
        errorDelServidor = new ExcepcionServicio("AUTH-001", "Usuario o contraseña incorrectos");
        LoginMashupControlador c = controlador();

        c.iniciarSesion("monster", "mala");

        ControladorBase.Estado<Boolean> estado = c.getEstado().getValue();
        assertTrue(estado.error);
        assertEquals("Usuario o contraseña incorrectos", estado.mensaje);
        assertFalse(estado.datos);
        assertFalse(sesion.estaActiva());
    }

    @Test
    public void sinRespuestaDelServidorSeMuestraElMensajeDeRed() {
        errorDelServidor = new ExcepcionServicio(ExcepcionServicio.RED, ExcepcionServicio.MENSAJE_RED);
        LoginMashupControlador c = controlador();

        c.iniciarSesion("monster", "monster9");

        assertEquals(ExcepcionServicio.MENSAJE_RED, c.getEstado().getValue().mensaje);
    }

    @Test
    public void conUnaSesionActivaElAccesoYaNacePasandoAlPanel() {
        sesion.iniciar("monster", "monster9", "Usuario Monster", "CLIENTE");

        assertTrue(controlador().getEstado().getValue().datos);
    }

    @Test
    public void unAvisoDeOtraPantallaSeMuestraSinLlamarAlServidor() {
        LoginMashupControlador c = controlador();

        c.avisar(TextosMashup.SESION_CERRADA, false);
        assertEquals(TextosMashup.SESION_CERRADA, c.getEstado().getValue().mensaje);
        assertFalse(c.getEstado().getValue().error);

        c.avisar("Sesión no válida", true);
        assertTrue(c.getEstado().getValue().error);
        assertTrue(llamadas.isEmpty());
    }

    @Test
    public void elPanelSaludaSegunElRolYCierraLaSesion() {
        DashboardMashupControlador panel = new DashboardMashupControlador(servicio, sesion);
        assertFalse(panel.haySesion());

        sesion.iniciar("monster", "monster9", "Usuario Monster", "CLIENTE");
        assertTrue(panel.haySesion());
        assertEquals("Bienvenido, Usuario Monster.", panel.saludo());

        sesion.iniciar("admin", "Admin123*", "Administrador", "ADMIN");
        assertTrue(panel.esAdmin());
        assertEquals("Bienvenido, Administrador (administrador).", panel.saludo());

        panel.cerrarSesion();
        assertFalse(panel.haySesion());
        assertNull(sesion.acceso());
    }

    @Test
    public void laSesionNuncaImprimeLaClave() {
        sesion.iniciar("monster", "monster9", "Usuario Monster", "CLIENTE");

        assertFalse(sesion.toString().contains("monster9"));
        assertFalse(sesion.acceso().toString().contains("monster9"));
    }
}
