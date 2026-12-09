package ec.edu.monster.mashup.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.monster.mashup.model.Agencia;
import ec.edu.monster.mashup.model.AgenciaMapa;
import ec.edu.monster.mashup.repository.AgenciaRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class AgenciaServiceTest {

    private final AgenciaRepository repositorio = mock(AgenciaRepository.class);
    private final AgenciaService servicio = new AgenciaService(repositorio);

    private static Agencia agencia(String codigo, String latitud, String longitud) {
        Agencia agencia = new Agencia();
        agencia.setCodigo(codigo);
        agencia.setLatitud(latitud == null ? null : new BigDecimal(latitud));
        agencia.setLongitud(longitud == null ? null : new BigDecimal(longitud));
        return agencia;
    }

    @Test
    void map12SeExcluyenLasAgenciasSinCoordenadasValidas() {
        when(repositorio.listarActivas()).thenReturn(List.of(
                agencia("BIEN", "-0.2201640", "-78.5123270"),
                agencia("LIMITE", "90", "-180"),
                agencia("LATITUD", "999", "-78.5"),
                agencia("LONGITUD", "0", "180.0000001"),
                agencia("VACIA", null, "-78.5")));

        List<String> codigos = servicio.disponibles().stream().map(AgenciaMapa::codigo).toList();

        assertEquals(List.of("BIEN", "LIMITE"), codigos);
    }

    @Test
    void elJsonConservaLasCoordenadasComoNumeros() throws Exception {
        when(repositorio.listarActivas())
                .thenReturn(List.of(agencia("AGE001", "-0.2201640", "-78.5123270")));

        String json = new ObjectMapper().writeValueAsString(servicio.disponibles());

        assertTrue(json.contains("\"latitud\":-0.2201640"), json);
        assertTrue(json.contains("\"longitud\":-78.5123270"), json);
        assertTrue(json.contains("\"codigo\":\"AGE001\""), json);
    }
}
