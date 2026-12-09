package ec.edu.monster.mashup.controlador;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.mashup.ClienteMashupFalso;
import ec.edu.monster.mashup.modelo.AccesoMashup;
import ec.edu.monster.mashup.modelo.AgenciaMapa;
import ec.edu.monster.mashup.modelo.AgenciasJson;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.servicios.AgenciasMashupServicio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/** Agencias y rutas: consulta al abrir, reintento tras un fallo, sesión no válida y el JSON que recibe la página del mapa. */
public class AgenciasMashupControladorTest {

    @Rule
    public InstantTaskExecutorRule reglaLiveData = new InstantTaskExecutorRule();

    private final SesionMashup sesion = new SesionMashup();
    private ExcepcionServicio error;
    private ClienteMashupFalso cliente;
    private AgenciasMashupServicio servicio;

    private static AgenciaMapa centro() {
        return new AgenciaMapa(1L, "AG-001", "Agencia EurekaBank Centro", "Centro Histórico de Quito", "Quito",
                "Pichincha", "022345678", "Lunes a viernes 09:00-17:00", "Cajeros, depósitos",
                new BigDecimal("-0.2201641"), new BigDecimal("-78.5123274"));
    }

    @Before
    public void preparar() {
        sesion.iniciar("monster", "monster9", "Usuario Monster", "CLIENTE");
        cliente = new ClienteMashupFalso() {
            @Override
            public List<AgenciaMapa> agencias(AccesoMashup acceso) {
                registrar("agencias", acceso);
                if (error != null) {
                    throw error;
                }
                List<AgenciaMapa> lista = new ArrayList<>();
                lista.add(centro());
                return lista;
            }
        };
        servicio = new AgenciasMashupServicio(cliente, sesion);
    }

    private AgenciasMashupControlador controlador() {
        return new AgenciasMashupControlador(servicio, sesion, Runnable::run);
    }

    @Test
    public void alCargarPideLasAgenciasConLasCredencialesDeLaSesion() {
        AgenciasMashupControlador c = controlador();

        c.cargar();

        assertEquals(1, c.getEstado().getValue().datos.valor.size());
        assertEquals(1, cliente.llamadas.size());
        assertEquals("monster", cliente.ultimoAcceso.getUsuario());
        assertFalse(c.getEstado().getValue().error);
    }

    @Test
    public void noRepiteLaConsultaSiYaTieneLasAgencias() {
        AgenciasMashupControlador c = controlador();

        c.cargar();
        c.cargar();

        assertEquals(1, cliente.llamadas.size());
    }

    @Test
    public void siLaConsultaFallaMuestraElMensajeYLaReintenta() {
        error = new ExcepcionServicio("MSH-002", "Servicio no disponible");
        AgenciasMashupControlador c = controlador();

        c.cargar();

        assertTrue(c.getEstado().getValue().error);
        assertEquals("Servicio no disponible", c.getEstado().getValue().mensaje);

        error = null;
        c.cargar();

        assertFalse(c.getEstado().getValue().error);
        assertEquals(1, c.getEstado().getValue().datos.valor.size());
        assertEquals(2, cliente.llamadas.size());
    }

    @Test
    public void unaSesionNoValidaSeSeñalaParaVolverAlAcceso() {
        error = new ExcepcionServicio("AUTH-001", "Credenciales inválidas");
        AgenciasMashupControlador c = controlador();

        c.cargar();

        assertTrue(c.getEstado().getValue().datos.sesionNoValida);
    }

    @Test
    public void elJsonDeLaPaginaTrae_idYCoordenadasComoNumerosYOmiteLoQueNoTieneValor() {
        List<AgenciaMapa> lista = new ArrayList<>();
        lista.add(centro());
        lista.add(new AgenciaMapa(2L, null, "Agencia \"Norte\"", "Av. <Amazonas>", "Quito", null, null, null, null,
                new BigDecimal("-0.1"), new BigDecimal("-78.4")));

        JsonArray json = JsonParser.parseString(AgenciasJson.aJson(lista)).getAsJsonArray();

        assertEquals(2, json.size());
        JsonObject primera = json.get(0).getAsJsonObject();
        assertTrue(primera.get("id").getAsJsonPrimitive().isNumber());
        assertTrue(primera.get("latitud").getAsJsonPrimitive().isNumber());
        assertEquals(-0.2201641, primera.get("latitud").getAsDouble(), 0.0);
        assertEquals("Agencia EurekaBank Centro", primera.get("nombre").getAsString());
        JsonObject segunda = json.get(1).getAsJsonObject();
        assertFalse(segunda.has("telefono"));
        assertFalse(segunda.has("codigo"));
        // Las comillas y los signos de HTML llegan como texto, sin romper el JSON
        assertEquals("Agencia \"Norte\"", segunda.get("nombre").getAsString());
        assertEquals("Av. <Amazonas>", segunda.get("direccion").getAsString());
    }

    @Test
    public void unaListaVaciaDaUnArregloVacio() {
        assertEquals("[]", AgenciasJson.aJson(new ArrayList<AgenciaMapa>()));
    }
}
