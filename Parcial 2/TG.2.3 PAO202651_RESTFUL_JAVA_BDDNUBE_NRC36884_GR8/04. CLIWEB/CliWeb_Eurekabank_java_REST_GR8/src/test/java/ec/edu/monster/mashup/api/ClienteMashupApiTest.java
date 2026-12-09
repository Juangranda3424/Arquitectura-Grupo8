package ec.edu.monster.mashup.api;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.api.RespuestaHttp;
import ec.edu.monster.api.Transporte;
import ec.edu.monster.mashup.modelo.Conversion;
import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.MovimientoDetalle;
import ec.edu.monster.mashup.modelo.UsuarioSesion;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Armado de peticiones y lectura de respuestas del Mashup, con un transporte falso (sin red). */
class ClienteMashupApiTest {

    private static final AccesoMashup ACCESO = new AccesoMashup("jperez", "Cliente123*");
    private static final String OK = "{\"estado\":\"OK\",\"codigo\":\"200\",\"mensaje\":\"Operación exitosa\",\"datos\":%s}";

    /** Registra la última petición y responde lo indicado. */
    private static final class Falso implements Transporte {
        String metodo;
        String ruta;
        String cuerpo;
        String autorizacion;
        final RespuestaHttp respuesta;
        final IOException fallo;

        Falso(int http, String cuerpo) {
            this.respuesta = new RespuestaHttp(http, cuerpo);
            this.fallo = null;
        }

        Falso(IOException fallo) {
            this.respuesta = null;
            this.fallo = fallo;
        }

        @Override
        public RespuestaHttp enviar(String metodo, String ruta, String cuerpoJson, String autorizacion)
                throws IOException {
            this.metodo = metodo;
            this.ruta = ruta;
            this.cuerpo = cuerpoJson;
            this.autorizacion = autorizacion;
            if (fallo != null) {
                throw fallo;
            }
            return respuesta;
        }
    }

    private static Falso ok(String datos) {
        return new Falso(200, OK.formatted(datos));
    }

    @Test
    void elLoginEnviaLasCredencialesEnElCuerpoYNoLlevaAuthorization() {
        Falso t = ok("{\"clienteId\":\"1\",\"nombre\":\"Juan Pérez\",\"rol\":\"CLIENTE\"}");

        UsuarioSesion u = new ClienteMashupApi(t).login("jperez", "Cliente123*");

        assertEquals("POST", t.metodo);
        assertEquals("mashup/auth/login", t.ruta);
        assertEquals("{\"usuario\":\"jperez\",\"clave\":\"Cliente123*\"}", t.cuerpo);
        assertNull(t.autorizacion);
        assertEquals(1L, u.clienteId());
        assertEquals("Juan Pérez", u.nombre());
        assertEquals("CLIENTE", u.rol());
    }

    @Test
    void lasOperacionesAutenticadasLlevanBasicEnCadaPeticion() {
        Falso t = ok("[]");

        new ClienteMashupApi(t).cuentas(ACCESO);

        assertEquals("GET", t.metodo);
        assertEquals("mashup/cuentas", t.ruta);
        assertEquals("Basic anBlcmV6OkNsaWVudGUxMjMq", t.autorizacion);
        assertNull(t.cuerpo);
    }

    @Test
    void lasCuentasSeConvierteCompletasConSuSaldoDecimal() {
        Falso t = ok("[{\"id\":\"1\",\"numero\":\"22000012345\",\"tipo\":\"AHORROS\",\"saldo\":\"2500.00\","
                + "\"moneda\":\"USD\",\"estado\":\"ACTIVA\"}]");

        List<CuentaResumen> cuentas = new ClienteMashupApi(t).cuentas(ACCESO);

        assertEquals(1, cuentas.size());
        assertEquals("2,500.00", cuentas.get(0).getSaldoTexto());
        assertTrue(cuentas.get(0).isActiva());
    }

    @Test
    void losMovimientosUsanLaCuentaEnLaRutaYSeFormatean() {
        Falso t = ok("[{\"fecha\":\"2026-12-01T10:30:00\",\"tipo\":\"RETIRO\",\"valor\":\"10.00\","
                + "\"descripcion\":\"Retiro bancario\",\"saldoResultante\":\"90.00\"}]");

        List<MovimientoDetalle> m = new ClienteMashupApi(t).movimientos(ACCESO, "7");

        assertEquals("mashup/cuentas/7/movimientos", t.ruta);
        assertEquals("01/12/2026 10:30", m.get(0).getFechaTexto());
        assertEquals("-10.00", m.get(0).getValorTexto());
        assertTrue(m.get(0).isSalida());
    }

    @Test
    void elIdentificadorDeLaRutaSeCodificaParaNoEscaparDeEllaNiRomperLaUrl() {
        Falso t = ok("[]");

        new ClienteMashupApi(t).movimientos(ACCESO, "1/../../auth login");

        assertEquals("mashup/cuentas/1%2F..%2F..%2Fauth%20login/movimientos", t.ruta);
    }

    @Test
    void elDepositoEnviaElValorTalComoLoEscribioElUsuario() {
        Falso t = ok("{\"tipo\":\"DEPOSITO\",\"valor\":\"50.25\",\"saldoAnterior\":\"1000.00\","
                + "\"saldoNuevo\":\"1050.25\",\"numeroCuenta\":\"22000011111\",\"moneda\":\"USD\"}");

        var r = new ClienteMashupApi(t).depositar(ACCESO, "7", "50.25");

        assertEquals("POST", t.metodo);
        assertEquals("mashup/cuentas/7/depositos", t.ruta);
        assertEquals("{\"valor\":\"50.25\"}", t.cuerpo);
        assertEquals("Depósito registrado", r.getTitulo());
        assertEquals("1,000.00 → 1,050.25", r.getVariacionTexto());
    }

    @Test
    void laConversionDeMismaMonedaLlegaSinFecha() {
        Falso t = ok("{\"importe\":\"100\",\"origen\":\"USD\",\"destino\":\"USD\",\"tasa\":\"1\",\"resultado\":\"100.00\"}");

        Conversion c = new ClienteMashupApi(t).convertirImporte(ACCESO, "100", "USD", "USD");

        assertEquals("mashup/consultas/conversion?importe=100&origen=USD&destino=USD", t.ruta);
        assertNull(c.getFechaTexto());
        assertEquals("USD 100.00", c.getResultadoTexto());
    }

    @Test
    void laConversionDeUnaCuentaConFechaDeLaTasa() {
        Falso t = ok("{\"importe\":\"500.00\",\"origen\":\"EUR\",\"destino\":\"USD\",\"tasa\":\"1.09\","
                + "\"fecha\":\"2026-12-01\",\"resultado\":\"545.00\"}");

        Conversion c = new ClienteMashupApi(t).convertirCuenta(ACCESO, "4", "USD");

        assertEquals("mashup/consultas/conversion?cuenta=4&destino=USD", t.ruta);
        assertEquals("01/12/2026", c.getFechaTexto());
    }

    @Test
    void elQrSeDecodificaDeBase64() {
        Falso t = ok("{\"idQR\":\"3\",\"contenido\":\"EUREKABANK|PAY|abc\",\"imagenBase64\":\"AQID\"}");

        ImagenQr qr = new ClienteMashupApi(t).generarQr(ACCESO, "1");

        assertEquals("POST", t.metodo);
        assertEquals("mashup/comercios/1/qr", t.ruta);
        assertEquals(3L, qr.idQr());
        assertArrayEquals(new byte[] {1, 2, 3}, qr.png());
    }

    @Test
    void elPagoEnviaLaClaveDeIdempotenciaYDevuelveLaReferencia() {
        Falso t = ok("{\"referencia\":\"EB-123\"}");

        String ref = new ClienteMashupApi(t).pagar(ACCESO, "7", "tok", "5.00", "clave-1");

        assertEquals("EB-123", ref);
        assertEquals("mashup/pagos", t.ruta);
        assertEquals("{\"idCuenta\":\"7\",\"token\":\"tok\",\"importe\":\"5.00\",\"clave\":\"clave-1\"}", t.cuerpo);
    }

    @Test
    void unErrorDelServidorLlegaConSuCodigoYSuMensajeAunqueElHttpSeaDeError() {
        Falso t = new Falso(422, "{\"estado\":\"ERROR\",\"codigo\":\"MSH-002\",\"mensaje\":\"Saldo insuficiente\"}");

        ExcepcionMashup e = assertThrows(ExcepcionMashup.class, () -> new ClienteMashupApi(t).retirar(ACCESO, "7", "9999"));

        assertEquals("MSH-002", e.getCodigo());
        assertEquals("Saldo insuficiente", e.getMessage());
        assertTrue(!e.esSesionNoValida() && !e.esSinPermiso() && !e.esTecnico());
    }

    @Test
    void auth001YPerm001SeDistinguenParaTratarlosAparte() {
        ExcepcionMashup auth = assertThrows(ExcepcionMashup.class, () -> new ClienteMashupApi(new Falso(401,
                "{\"estado\":\"ERROR\",\"codigo\":\"AUTH-001\",\"mensaje\":\"x\"}")).cuentas(ACCESO));
        ExcepcionMashup perm = assertThrows(ExcepcionMashup.class, () -> new ClienteMashupApi(new Falso(403,
                "{\"estado\":\"ERROR\",\"codigo\":\"PERM-001\",\"mensaje\":\"x\"}")).comercios(ACCESO));

        assertTrue(auth.esSesionNoValida());
        assertTrue(perm.esSinPermiso());
    }

    @Test
    void sinRespuestaDelServidorSeInformaQueNoEstaDisponible() {
        ExcepcionMashup e = assertThrows(ExcepcionMashup.class,
                () -> new ClienteMashupApi(new Falso(new IOException("conexión rechazada"))).cuentas(ACCESO));

        assertEquals(ExcepcionMashup.RED, e.getCodigo());
        assertEquals("Servidor no disponible, intente más tarde", e.getMessage());
        assertTrue(e.esTecnico());
    }

    @Test
    void unaRespuestaQueNoEsDelServidorSeInformaComoIlegible() {
        ExcepcionMashup html = assertThrows(ExcepcionMashup.class,
                () -> new ClienteMashupApi(new Falso(502, "<html>Bad Gateway</html>")).cuentas(ACCESO));
        ExcepcionMashup vacia = assertThrows(ExcepcionMashup.class,
                () -> new ClienteMashupApi(new Falso(200, "")).cuentas(ACCESO));

        assertEquals(ExcepcionMashup.SRV_000, html.getCodigo());
        assertTrue(html.getMessage().contains("HTTP 502"));
        assertEquals(ExcepcionMashup.SRV_000, vacia.getCodigo());
    }

    @Test
    void unOkSinLosDatosEsperadosTambienEsIlegible() {
        ExcepcionMashup sinDatos = assertThrows(ExcepcionMashup.class,
                () -> new ClienteMashupApi(new Falso(200, "{\"estado\":\"OK\",\"codigo\":\"200\"}")).cuentas(ACCESO));
        ExcepcionMashup valorRoto = assertThrows(ExcepcionMashup.class,
                () -> new ClienteMashupApi(ok("[{\"id\":\"1\",\"saldo\":\"no-es-numero\"}]")).cuentas(ACCESO));

        assertEquals(ExcepcionMashup.SRV_000, sinDatos.getCodigo());
        assertEquals(ExcepcionMashup.SRV_000, valorRoto.getCodigo());
    }

    @Test
    void laClaveNuncaSaleEnLaRepresentacionDelAcceso() {
        assertEquals("AccesoMashup[usuario=jperez]", ACCESO.toString());
        assertTrue(new ArrayList<>(List.of(ACCESO.toString())).stream().noneMatch(s -> s.contains("Cliente123")));
    }
}
