package ec.edu.monster.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.dto.RespuestaBaseDto;
import ec.edu.monster.dto.RespuestaDepositoDto;
import ec.edu.monster.dto.RespuestaMovimientosDto;
import ec.edu.monster.excepciones.ExcepcionServicio;
import java.io.IOException;
import org.junit.jupiter.api.Test;

class TraductorApiTest {

    @Test
    void codificaLasVariablesDeRutaConPorcientoNoMas() {
        assertEquals("a%20b%2Fc", TraductorApi.codificar("a b/c"));
        assertEquals("00100001", TraductorApi.codificar("00100001"));
    }

    @Test
    void laAutorizacionBasicLlevaUsuarioYClaveEnBase64Utf8() {
        // base64("cromero:chicho")
        assertEquals("Basic Y3JvbWVybzpjaGljaG8=", TraductorApi.autorizacionBasic("cromero", "chicho"));
    }

    @Test
    void elCuerpoEsUnObjetoJsonConCamposDeTexto() {
        assertEquals("{\"cuentaDestino\":\"00200002\",\"importe\":\"200.00\"}",
                TraductorApi.cuerpo("cuentaDestino", "00200002", "importe", "200.00"));
    }

    @Test
    void leeLaEnvolturaDeUnExitoConSusCamposPropios() {
        String json = "{\"estado\":\"OK\",\"codigo\":\"200\",\"mensaje\":\"Operación exitosa\","
                + "\"codigoCuenta\":\"00100001\",\"importe\":\"100.50\",\"saldoAnterior\":\"7000.00\","
                + "\"saldoNuevo\":\"7100.50\",\"numeroMovimiento\":\"17\"}";

        RespuestaDepositoDto r = TraductorApi.leer(new RespuestaHttp(200, json), RespuestaDepositoDto.class);

        assertTrue(r.esOk());
        assertEquals("7100.50", r.getSaldoNuevo());
        assertEquals("17", r.getNumeroMovimiento());
    }

    @Test
    void leeLaEnvolturaTambienConHttpDeErrorSinDescartarElMensaje() {
        for (int http : new int[] {400, 401, 404, 422, 500}) {
            String json = "{\"estado\":\"ERROR\",\"codigo\":\"CTA-004\",\"mensaje\":\"Saldo insuficiente\"}";

            RespuestaBaseDto r = TraductorApi.leer(new RespuestaHttp(http, json), RespuestaDepositoDto.class);

            assertEquals("CTA-004", r.getCodigo());
            assertEquals("Saldo insuficiente", r.getMensaje());
        }
    }

    @Test
    void laListaDeMovimientosLlegaVaciaEnUnErrorYConItemsEnUnExito() {
        RespuestaMovimientosDto error = TraductorApi.leer(new RespuestaHttp(404,
                "{\"estado\":\"ERROR\",\"codigo\":\"CTA-001\",\"mensaje\":\"La cuenta no existe\",\"movimientos\":[]}"),
                RespuestaMovimientosDto.class);
        RespuestaMovimientosDto ok = TraductorApi.leer(new RespuestaHttp(200,
                "{\"estado\":\"OK\",\"codigo\":\"200\",\"mensaje\":\"x\",\"movimientos\":[{\"codigoCuenta\":\"00100001\","
                        + "\"numeroMovimiento\":\"3\",\"fecha\":\"2026-10-29\",\"tipoMovimiento\":\"Deposito\","
                        + "\"accion\":\"INGRESO\",\"importe\":\"10.00\",\"empleadoNombre\":\"Romero Carlos\"}]}"),
                RespuestaMovimientosDto.class);

        assertTrue(error.getMovimientos().isEmpty());
        assertEquals(1, ok.getMovimientos().size());
        assertEquals("3", ok.getMovimientos().get(0).getNumeroMovimiento());
        assertEquals(null, ok.getMovimientos().get(0).getCuentaReferencia());
    }

    @Test
    void unCuerpoQueNoEsJsonVacioOSinEstadoEsSrv000ConElCodigoHttp() {
        String[] cuerpos = {"<html>Bad Gateway</html>", "", "   ", null, "[]", "{\"otro\":\"x\"}"};
        for (String cuerpo : cuerpos) {
            ExcepcionServicio e = assertThrows(ExcepcionServicio.class,
                    () -> TraductorApi.leer(new RespuestaHttp(502, cuerpo), RespuestaDepositoDto.class));

            assertEquals(ExcepcionServicio.SRV_000, e.getCodigo());
            assertTrue(e.getMessage().contains("HTTP 502"));
        }
    }

    @Test
    void sinRespuestaDelServidorEsRedConLaCausaOriginal() {
        IOException causa = new IOException("Connection refused");
        Transporte caido = (metodo, ruta, cuerpo, autorizacion) -> {
            throw causa;
        };

        ExcepcionServicio e = assertThrows(ExcepcionServicio.class,
                () -> TraductorApi.llamar(caido, "GET", "x", null, null, RespuestaDepositoDto.class));

        assertEquals(ExcepcionServicio.RED, e.getCodigo());
        assertEquals(ExcepcionServicio.MENSAJE_RED, e.getMessage());
        assertSame(causa, e.getCause());
    }

    @Test
    void unErrorDeProgramacionQueNoEsDeRedNoSeDisfrazaDeRed() {
        Transporte roto = (metodo, ruta, cuerpo, autorizacion) -> {
            throw new IllegalStateException("error de programación");
        };

        assertThrows(IllegalStateException.class,
                () -> TraductorApi.llamar(roto, "GET", "x", null, null, RespuestaDepositoDto.class));
        assertNotNull(TraductorApi.codificar("x"));
    }
}
