package ec.edu.monster.mashup.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import ec.edu.monster.api.CodigoHttp;
import ec.edu.monster.dto.Resultado;
import ec.edu.monster.mashup.api.contrato.ContratoMashup;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Forma del JSON y HTTP de las respuestas del Mashup (sin servidor: no hay runtime JAX-RS en las pruebas). */
class ContratoMashupJsonTest {

    private final Jsonb jsonb = JsonbBuilder.create();

    @Test
    void laEnvolturaSaleAntesQueLosDatos() {
        ContratoMashup.Respuesta r = RespuestasMashup.respuesta(
                Resultado.exito(new ContratoMashup.Sesion("1", "Juan Pérez", "CLIENTE")));

        assertEquals("{\"estado\":\"OK\",\"codigo\":\"200\",\"mensaje\":\"Operación exitosa\","
                + "\"datos\":{\"clienteId\":\"1\",\"nombre\":\"Juan Pérez\",\"rol\":\"CLIENTE\"}}",
                jsonb.toJson(r));
    }

    @Test
    void unaListaVaciaLlegaComoArregloVacioNuncaAusente() {
        ContratoMashup.Respuesta r = RespuestasMashup.respuesta(Resultado.exito(List.<ContratoMashup.Cuenta>of()));

        assertEquals("{\"estado\":\"OK\",\"codigo\":\"200\",\"mensaje\":\"Operación exitosa\",\"datos\":[]}",
                jsonb.toJson(r));
    }

    @Test
    void losCamposSinValorSeOmiten() {
        ContratoMashup.Respuesta r = RespuestasMashup.respuesta(Resultado.exito(new ContratoMashup.Conversion(
                "100.00", "USD", "USD", "1", null, "100.00")));

        assertEquals("{\"estado\":\"OK\",\"codigo\":\"200\",\"mensaje\":\"Operación exitosa\","
                + "\"datos\":{\"destino\":\"USD\",\"importe\":\"100.00\",\"origen\":\"USD\","
                + "\"resultado\":\"100.00\",\"tasa\":\"1\"}}", jsonb.toJson(r));
    }

    @Test
    void unErrorNoLlevaDatos() {
        ContratoMashup.Respuesta r = RespuestasMashup.respuesta(Resultado.<String>error("PERM-001", "No tiene permiso"));

        assertNull(r.getDatos());
        assertEquals("{\"estado\":\"ERROR\",\"codigo\":\"PERM-001\",\"mensaje\":\"No tiene permiso\"}",
                jsonb.toJson(r));
    }

    @Test
    void cadaErrorDelMashupSaleConElHttpDeSuCategoria() {
        assertEquals(401, CodigoHttp.deRespuesta("ERROR", "AUTH-001"));
        assertEquals(401, CodigoHttp.deRespuesta("ERROR", "AUTH-002"));
        assertEquals(403, CodigoHttp.deRespuesta("ERROR", "PERM-001"));
        assertEquals(404, CodigoHttp.deRespuesta("ERROR", "MSH-001"));
        assertEquals(422, CodigoHttp.deRespuesta("ERROR", "MSH-002"));
        assertEquals(409, CodigoHttp.deRespuesta("ERROR", "MSH-003"));
        assertEquals(502, CodigoHttp.deRespuesta("ERROR", "MSH-004"));
    }

    @Test
    void sinCabeceraAuthorizationNoSeEjecutaLaOperacionYSeResponde401() {
        boolean[] ejecutada = {false};

        Resultado<String> r = RespuestasMashup.resultado(null, null, acceso -> {
            ejecutada[0] = true;
            return Resultado.exito("x");
        });

        assertFalse(ejecutada[0]);
        assertEquals("AUTH-001", r.codigo());
        assertEquals(401, CodigoHttp.deRespuesta(r.estado().name(), r.codigo()));
    }

    @Test
    void conCabeceraBasicLaOperacionRecibeUsuarioClaveYOrigen() {
        Resultado<String> r = RespuestasMashup.resultado("Basic anBlcmV6OkNsaWVudGUxMjMq", null, acceso -> {
            assertEquals("jperez", acceso.usuario());
            assertEquals("Cliente123*", acceso.clave());
            assertEquals("desconocido", acceso.origen());
            return Resultado.exito("ok");
        });

        assertEquals("ok", r.datos());
    }
}
