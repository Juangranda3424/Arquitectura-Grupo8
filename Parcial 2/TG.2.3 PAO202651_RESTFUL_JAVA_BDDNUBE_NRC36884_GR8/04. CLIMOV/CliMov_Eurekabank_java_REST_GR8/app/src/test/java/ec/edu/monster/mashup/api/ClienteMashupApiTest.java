package ec.edu.monster.mashup.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import ec.edu.monster.api.RespuestaHttp;
import ec.edu.monster.api.Transporte;
import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.mashup.modelo.AccesoMashup;
import ec.edu.monster.mashup.modelo.Conversion;
import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.ImagenQr;
import ec.edu.monster.mashup.modelo.MovimientoDetalle;
import ec.edu.monster.mashup.modelo.ResultadoOperacion;
import ec.edu.monster.mashup.modelo.UsuarioMashup;

import java.io.IOException;
import java.util.List;

import org.junit.Test;

/** Armado de peticiones y lectura de respuestas del Mashup con un transporte falso (sin red ni servidor). */
public class ClienteMashupApiTest {

    private static final AccesoMashup ACCESO = new AccesoMashup("jperez", "Cliente123*");
    private static final String OK =
            "{\"estado\":\"OK\",\"codigo\":\"200\",\"mensaje\":\"Operación exitosa\",\"datos\":%s}";

    /** Registra la última petición y responde lo indicado (o falla como una red caída). */
    private static final class Falso implements Transporte {
        String metodo;
        String ruta;
        String cuerpo;
        String autorizacion;
        private final RespuestaHttp respuesta;
        private final IOException fallo;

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
        return new Falso(200, String.format(OK, datos));
    }

    /** Ejecuta la acción y devuelve la excepción del servicio que lanza. */
    private static ExcepcionServicio falla(Runnable accion) {
        try {
            accion.run();
        } catch (ExcepcionServicio e) {
            return e;
        }
        fail("Debía lanzar ExcepcionServicio");
        return null;
    }

    @Test
    public void elLoginEnviaLasCredencialesEnElCuerpoYNoLlevaAuthorization() {
        Falso t = ok("{\"clienteId\":\"6\",\"nombre\":\"Usuario Monster\",\"rol\":\"CLIENTE\"}");

        UsuarioMashup u = new ClienteMashupApi(t).login("monster", "monster9");

        assertEquals("POST", t.metodo);
        assertEquals("mashup/auth/login", t.ruta);
        assertEquals("{\"usuario\":\"monster\",\"clave\":\"monster9\"}", t.cuerpo);
        assertNull(t.autorizacion);
        assertEquals(Long.valueOf(6), u.getClienteId());
        assertEquals("Usuario Monster", u.getNombre());
        assertEquals("CLIENTE", u.getRol());
    }

    @Test
    public void lasOperacionesAutenticadasLlevanBasicEnCadaPeticion() {
        Falso t = ok("[]");

        new ClienteMashupApi(t).cuentas(ACCESO);

        assertEquals("GET", t.metodo);
        assertEquals("mashup/cuentas", t.ruta);
        assertEquals("Basic anBlcmV6OkNsaWVudGUxMjMq", t.autorizacion);
        assertNull(t.cuerpo);
    }

    @Test
    public void lasCuentasSeConvierteConSuSaldoDecimal() {
        Falso t = ok("[{\"id\":\"7\",\"numero\":\"22000011111\",\"tipo\":\"AHORROS\",\"saldo\":\"2500.00\","
                + "\"moneda\":\"USD\",\"estado\":\"ACTIVA\"}]");

        List<CuentaResumen> cuentas = new ClienteMashupApi(t).cuentas(ACCESO);

        assertEquals(1, cuentas.size());
        assertEquals(Long.valueOf(7), cuentas.get(0).getId());
        assertEquals("2,500.00", cuentas.get(0).getSaldoTexto());
        assertTrue(cuentas.get(0).isActiva());
    }

    @Test
    public void losMovimientosUsanLaCuentaEnLaRutaYSeFormatean() {
        Falso t = ok("[{\"fecha\":\"2026-12-01T10:30:00\",\"tipo\":\"RETIRO\",\"valor\":\"10.00\","
                + "\"descripcion\":\"Retiro bancario\",\"saldoResultante\":\"90.00\"}]");

        List<MovimientoDetalle> m = new ClienteMashupApi(t).movimientos(ACCESO, "7");

        assertEquals("mashup/cuentas/7/movimientos", t.ruta);
        assertEquals("01/12/2026 10:30", m.get(0).getFechaTexto());
        assertEquals("-10.00", m.get(0).getValorTexto());
        assertTrue(m.get(0).isSalida());
    }

    @Test
    public void elIdentificadorDeLaRutaSeCodificaParaNoEscaparDeEllaNiRomperLaUrl() {
        Falso t = ok("[]");

        new ClienteMashupApi(t).movimientos(ACCESO, "1/../../auth login");

        assertEquals("mashup/cuentas/1%2F..%2F..%2Fauth%20login/movimientos", t.ruta);
    }

    @Test
    public void elDepositoEnviaElValorTalComoLoEscribioElUsuario() {
        Falso t = ok("{\"tipo\":\"DEPOSITO\",\"valor\":\"50.25\",\"saldoAnterior\":\"1000.00\","
                + "\"saldoNuevo\":\"1050.25\",\"numeroCuenta\":\"22000011111\",\"moneda\":\"USD\"}");

        ResultadoOperacion r = new ClienteMashupApi(t).depositar(ACCESO, "7", "50.25");

        assertEquals("POST", t.metodo);
        assertEquals("mashup/cuentas/7/depositos", t.ruta);
        assertEquals("{\"valor\":\"50.25\"}", t.cuerpo);
        assertEquals("Depósito registrado", r.getTitulo());
        assertEquals("1,000.00 → 1,050.25", r.getVariacionTexto());
        assertEquals("+USD 50.25", r.getMontoTexto());
    }

    @Test
    public void laConversionDeMismaMonedaLlegaSinFecha() {
        Falso t = ok("{\"importe\":\"100\",\"origen\":\"USD\",\"destino\":\"USD\",\"tasa\":\"1\",\"resultado\":\"100.00\"}");

        Conversion c = new ClienteMashupApi(t).convertirImporte(ACCESO, "100", "USD", "USD");

        assertEquals("mashup/consultas/conversion?importe=100&origen=USD&destino=USD", t.ruta);
        assertNull(c.getFechaTexto());
        assertEquals("USD 100.00", c.getResultadoTexto());
    }

    @Test
    public void laConversionDeUnaCuentaTraeLaFechaDeLaTasa() {
        Falso t = ok("{\"importe\":\"500.00\",\"origen\":\"EUR\",\"destino\":\"USD\",\"tasa\":\"1.09\","
                + "\"fecha\":\"2026-12-01\",\"resultado\":\"545.00\"}");

        Conversion c = new ClienteMashupApi(t).convertirCuenta(ACCESO, "4", "USD");

        assertEquals("mashup/consultas/conversion?cuenta=4&destino=USD", t.ruta);
        assertEquals("01/12/2026", c.getFechaTexto());
        assertEquals("1 EUR = 1.09 USD", c.getTasaTexto());
    }

    @Test
    public void elQrConservaSuImagenEnBase64() {
        Falso t = ok("{\"idQR\":\"3\",\"contenido\":\"EUREKABANK|PAY|abc\",\"imagenBase64\":\"AQID\"}");

        ImagenQr qr = new ClienteMashupApi(t).generarQr(ACCESO, "1");

        assertEquals("POST", t.metodo);
        assertEquals("mashup/comercios/1/qr", t.ruta);
        assertEquals("{}", t.cuerpo);
        assertEquals(Long.valueOf(3), qr.getIdQr());
        assertEquals("AQID", qr.getImagenBase64());
    }

    @Test
    public void elPagoEnviaLaClaveDeIdempotenciaYDevuelveLaReferencia() {
        Falso t = ok("{\"referencia\":\"EB-123\"}");

        String ref = new ClienteMashupApi(t).pagar(ACCESO, "7", "tok", "5.00", "clave-1");

        assertEquals("EB-123", ref);
        assertEquals("mashup/pagos", t.ruta);
        assertEquals("{\"idCuenta\":\"7\",\"token\":\"tok\",\"importe\":\"5.00\",\"clave\":\"clave-1\"}", t.cuerpo);
    }

    @Test
    public void elComprobanteFormateaLaFechaConSegundos() {
        Falso t = ok("{\"referencia\":\"EB-1\",\"cliente\":\"Usuario Monster\",\"comercio\":\"Supermercado\","
                + "\"importe\":\"3.00\",\"moneda\":\"USD\",\"cuentaOrigen\":\"22000011111\","
                + "\"estado\":\"CONFIRMADO\",\"fecha\":\"2026-12-01T16:49:29\"}");

        assertEquals("01/12/2026 16:49:29", new ClienteMashupApi(t).comprobante(ACCESO, "EB-1").getFechaTexto());
        assertEquals("mashup/pagos/EB-1", t.ruta);
    }

    @Test
    public void unErrorDelServidorLlegaConSuCodigoYSuMensajeAunqueElHttpSeaDeError() {
        final Falso t = new Falso(422, "{\"estado\":\"ERROR\",\"codigo\":\"MSH-002\",\"mensaje\":\"Saldo insuficiente\"}");

        ExcepcionServicio e = falla(() -> new ClienteMashupApi(t).retirar(ACCESO, "7", "9999"));

        assertEquals("MSH-002", e.getCodigo());
        assertEquals("Saldo insuficiente", e.getMessage());
        assertFalse(CodigosMashup.esSesionNoValida(e));
        assertFalse(CodigosMashup.esSinPermiso(e));
    }

    @Test
    public void auth001YPerm001SeDistinguenParaTratarlosAparte() {
        ExcepcionServicio auth = falla(() -> new ClienteMashupApi(new Falso(401,
                "{\"estado\":\"ERROR\",\"codigo\":\"AUTH-001\",\"mensaje\":\"x\"}")).cuentas(ACCESO));
        ExcepcionServicio perm = falla(() -> new ClienteMashupApi(new Falso(403,
                "{\"estado\":\"ERROR\",\"codigo\":\"PERM-001\",\"mensaje\":\"x\"}")).comercios(ACCESO));

        assertTrue(CodigosMashup.esSesionNoValida(auth));
        assertTrue(CodigosMashup.esSinPermiso(perm));
    }

    @Test
    public void sinRespuestaDelServidorSeInformaQueNoEstaDisponible() {
        ExcepcionServicio e = falla(() -> new ClienteMashupApi(new Falso(new IOException("conexión rechazada")))
                .cuentas(ACCESO));

        assertEquals(ExcepcionServicio.RED, e.getCodigo());
        assertEquals("Servidor no disponible, intente más tarde", e.getMessage());
        assertTrue(e.servidorNoDisponible());
    }

    @Test
    public void unaRespuestaQueNoEsDelServidorSeInformaComoIlegible() {
        ExcepcionServicio html = falla(() -> new ClienteMashupApi(new Falso(502, "<html>Bad Gateway</html>"))
                .cuentas(ACCESO));
        ExcepcionServicio vacia = falla(() -> new ClienteMashupApi(new Falso(200, "")).cuentas(ACCESO));

        assertEquals(ExcepcionServicio.SRV_000, html.getCodigo());
        assertTrue(html.getMessage().contains("HTTP 502"));
        assertEquals(ExcepcionServicio.SRV_000, vacia.getCodigo());
    }

    @Test
    public void unOkSinLosDatosEsperadosOConValoresRotosTambienEsIlegible() {
        ExcepcionServicio sinDatos = falla(() -> new ClienteMashupApi(
                new Falso(200, "{\"estado\":\"OK\",\"codigo\":\"200\"}")).cuentas(ACCESO));
        ExcepcionServicio saldoRoto = falla(() -> new ClienteMashupApi(
                ok("[{\"id\":\"1\",\"saldo\":\"no-es-numero\"}]")).cuentas(ACCESO));
        ExcepcionServicio fechaRota = falla(() -> new ClienteMashupApi(ok("[{\"fecha\":\"ayer\",\"tipo\":\"RETIRO\","
                + "\"valor\":\"1\",\"saldoResultante\":\"1\"}]")).movimientos(ACCESO, "7"));
        ExcepcionServicio tipoDesconocido = falla(() -> new ClienteMashupApi(ok(
                "{\"tipo\":\"OTRO\",\"valor\":\"1\",\"saldoAnterior\":\"1\",\"saldoNuevo\":\"1\"}"))
                .depositar(ACCESO, "7", "1"));

        assertEquals(ExcepcionServicio.SRV_000, sinDatos.getCodigo());
        assertEquals(ExcepcionServicio.SRV_000, saldoRoto.getCodigo());
        assertEquals(ExcepcionServicio.SRV_000, fechaRota.getCodigo());
        assertEquals(ExcepcionServicio.SRV_000, tipoDesconocido.getCodigo());
    }

    @Test
    public void laClaveNuncaSaleEnLaRepresentacionDelAcceso() {
        assertEquals("AccesoMashup[usuario=jperez]", ACCESO.toString());
    }
}
