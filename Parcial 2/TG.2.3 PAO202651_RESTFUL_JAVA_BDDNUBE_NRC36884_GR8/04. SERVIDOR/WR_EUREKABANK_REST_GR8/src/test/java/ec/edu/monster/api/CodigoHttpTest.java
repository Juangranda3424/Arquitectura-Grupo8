package ec.edu.monster.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ec.edu.monster.dto.Resultado;
import ec.edu.monster.excepciones.CodigoError;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CodigoHttpTest {

    private static final Map<CodigoError, Integer> HTTP_ESPERADO = Map.ofEntries(
            Map.entry(CodigoError.DATA_001, 400),
            Map.entry(CodigoError.AUTH_001, 401),
            Map.entry(CodigoError.CTA_001, 404),
            Map.entry(CodigoError.CTA_002, 422),
            Map.entry(CodigoError.CTA_004, 422),
            Map.entry(CodigoError.CTA_005, 422),
            Map.entry(CodigoError.CTA_006, 422),
            Map.entry(CodigoError.CTA_007, 404),
            Map.entry(CodigoError.AUTH_002, 401),
            Map.entry(CodigoError.PERM_001, 403),
            Map.entry(CodigoError.MSH_001, 404),
            Map.entry(CodigoError.MSH_002, 422),
            Map.entry(CodigoError.MSH_003, 409),
            Map.entry(CodigoError.MSH_004, 502),
            Map.entry(CodigoError.ERR_404, 404),
            Map.entry(CodigoError.ERR_405, 405));

    @Test
    void todoExitoEsHttp200() {
        assertEquals(200, CodigoHttp.deRespuesta(Resultado.Estado.OK.name(), Resultado.CODIGO_EXITO));
    }

    @Test
    void cadaCodigoDelCatalogoSaleConElHttpDeSuTabla() {
        HTTP_ESPERADO.forEach((error, http) -> assertEquals(http,
                CodigoHttp.deRespuesta(Resultado.Estado.ERROR.name(), error.getCodigo()),
                "HTTP de " + error.getCodigo()));
        assertEquals(415, CodigoHttp.deRespuesta("ERROR", CodigoError.ERR_415.getCodigo()));
        assertEquals(500, CodigoHttp.deRespuesta("ERROR", CodigoError.ERR_500.getCodigo()));
    }

    @Test
    void todaEntradaDelCatalogoTieneHttpDeError() {
        for (CodigoError error : CodigoError.values()) {
            int http = CodigoHttp.deRespuesta("ERROR", error.getCodigo());
            assertEquals(CodigoHttp.deCategoria(error.getCategoria()), http, error.getCodigo());
            assertEquals(true, http >= 400, "un error nunca sale 2xx: " + error.getCodigo());
        }
    }

    @Test
    void cadaCategoriaTieneSuHttp() {
        assertEquals(409, CodigoHttp.deCategoria(CodigoError.Categoria.CONFLICTO));
        assertEquals(405, CodigoHttp.deCategoria(CodigoError.Categoria.METODO_NO_PERMITIDO));
        assertEquals(415, CodigoHttp.deCategoria(CodigoError.Categoria.TIPO_NO_SOPORTADO));
        assertEquals(403, CodigoHttp.deCategoria(CodigoError.Categoria.PROHIBIDO));
        assertEquals(502, CodigoHttp.deCategoria(CodigoError.Categoria.SERVICIO_EXTERNO));
        assertEquals(500, CodigoHttp.deCategoria(CodigoError.Categoria.TECNICO));
    }

    @Test
    void unCodigoDesconocidoSaleComoErrorTecnico() {
        assertEquals(500, CodigoHttp.deRespuesta("ERROR", "XXX-999"));
        assertEquals(500, CodigoHttp.deRespuesta("ERROR", null));
    }
}
