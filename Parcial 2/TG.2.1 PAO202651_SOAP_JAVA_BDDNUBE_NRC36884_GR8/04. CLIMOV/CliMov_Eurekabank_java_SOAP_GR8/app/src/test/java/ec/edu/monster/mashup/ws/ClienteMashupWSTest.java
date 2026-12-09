package ec.edu.monster.mashup.ws;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.mashup.modelo.AccesoMashup;
import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.ImagenQr;
import ec.edu.monster.mashup.modelo.UsuarioMashup;
import ec.edu.monster.ws.ClienteSoapHttp;
import ec.edu.monster.ws.SoapXml;

import org.junit.Test;
import org.w3c.dom.Element;

import java.util.List;
import java.util.Map;

/** El cliente SOAP del Mashup con un transporte simulado: sin red ni servidor. */
public class ClienteMashupWSTest {

    private static final String NS = "http://ws.monster.edu.ec/";
    private static final AccesoMashup ACCESO = new AccesoMashup("monster", "monster9");

    /** Transporte que contesta con un sobre fijo y recuerda la operación y los parámetros recibidos. */
    private static final class TransporteFalso extends ClienteSoapHttp {
        private final String cuerpoRespuesta;
        String operacion;
        Map<String, String> parametros;

        TransporteFalso(String operacion, String cuerpoRespuesta) {
            super("http://localhost/ServicioMashup", "ServicioMashup");
            this.cuerpoRespuesta = "<S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\"><S:Body>"
                    + "<ns2:" + operacion + "Response xmlns:ns2=\"" + NS + "\"><ns2:respuesta>"
                    + cuerpoRespuesta + "</ns2:respuesta></ns2:" + operacion + "Response></S:Body></S:Envelope>";
        }

        @Override
        public Element enviar(String operacion, Map<String, String> parametros) {
            this.operacion = operacion;
            this.parametros = parametros;
            return SoapXml.extraerRespuesta(cuerpoRespuesta);
        }
    }

    private static String ok(String datos) {
        return "<ns2:estado>OK</ns2:estado><ns2:codigo>200</ns2:codigo><ns2:mensaje>Operación exitosa</ns2:mensaje>" + datos;
    }

    @Test
    public void elLoginEnviaSoloUsuarioYClaveYConvierteLaSesion() {
        TransporteFalso t = new TransporteFalso("mashupIniciarSesion", ok(
                "<ns2:clienteId>7</ns2:clienteId><ns2:nombre>Monster</ns2:nombre><ns2:rol>CLIENTE</ns2:rol>"));

        UsuarioMashup u = new ClienteMashupWS(t).login("monster", "monster9");

        assertEquals("mashupIniciarSesion", t.operacion);
        assertEquals("[usuario, clave]", t.parametros.keySet().toString());
        assertEquals(Long.valueOf(7), u.getClienteId());
        assertEquals("CLIENTE", u.getRol());
    }

    @Test
    public void unErrorDelServidorLlegaConSuCodigoYSuMensaje() {
        TransporteFalso t = new TransporteFalso("mashupIniciarSesion",
                "<ns2:estado>ERROR</ns2:estado><ns2:codigo>AUTH-001</ns2:codigo>"
                        + "<ns2:mensaje>Usuario o clave incorrectos</ns2:mensaje>");
        try {
            new ClienteMashupWS(t).login("monster", "mal");
            fail("Debía lanzar");
        } catch (ExcepcionServicio e) {
            assertEquals("AUTH-001", e.getCodigo());
            assertEquals("Usuario o clave incorrectos", e.getMessage());
        }
    }

    @Test
    public void lasCuentasSeConviertenYElEstadoVieneDeEstadoCuenta() {
        TransporteFalso t = new TransporteFalso("mashupListarCuentas", ok(
                "<ns2:cuentas><ns2:cuenta><ns2:id>3</ns2:id><ns2:numero>22000012345</ns2:numero>"
                        + "<ns2:tipo>AHORROS</ns2:tipo><ns2:saldo>2500.00</ns2:saldo><ns2:moneda>USD</ns2:moneda>"
                        + "<ns2:estadoCuenta>ACTIVA</ns2:estadoCuenta></ns2:cuenta></ns2:cuentas>"));

        List<CuentaResumen> cuentas = new ClienteMashupWS(t).cuentas(ACCESO);

        assertEquals(1, cuentas.size());
        assertEquals("22000012345", cuentas.get(0).getNumero());
        assertEquals("ACTIVA", cuentas.get(0).getEstado());
        assertEquals("monster", t.parametros.get("usuario"));
    }

    @Test
    public void unaListaSinContenedorEsUnaListaVacia() {
        TransporteFalso t = new TransporteFalso("mashupListarCuentas", ok(""));

        assertTrue(new ClienteMashupWS(t).cuentas(ACCESO).isEmpty());
    }

    @Test
    public void elPagoEnviaLaClaveDeIdempotenciaConSuNombreDeContrato() {
        TransporteFalso t = new TransporteFalso("mashupPagarConQr", ok("<ns2:referencia>EB-1</ns2:referencia>"));

        String referencia = new ClienteMashupWS(t).pagar(ACCESO, "3", "tok", "45.50", "clave-1");

        assertEquals("EB-1", referencia);
        assertEquals("clave-1", t.parametros.get("claveIdempotencia"));
        assertEquals("[usuario, clave, idCuenta, token, importe, claveIdempotencia]",
                t.parametros.keySet().toString());
    }

    @Test
    public void laConversionPorImporteDejaVaciaLaCuentaYLaPorCuentaDejaVaciosImporteYOrigen() {
        TransporteFalso t = new TransporteFalso("mashupConvertirMoneda", ok(
                "<ns2:importe>100.00</ns2:importe><ns2:origen>USD</ns2:origen><ns2:destino>EUR</ns2:destino>"
                        + "<ns2:tasa>0.9</ns2:tasa><ns2:resultado>90.00</ns2:resultado>"));

        new ClienteMashupWS(t).convertirImporte(ACCESO, "100", "USD", "EUR");
        assertEquals("", t.parametros.get("cuenta"));
        assertEquals("100", t.parametros.get("importe"));

        new ClienteMashupWS(t).convertirCuenta(ACCESO, "3", "EUR");
        assertEquals("3", t.parametros.get("cuenta"));
        assertEquals("", t.parametros.get("importe"));
    }

    @Test
    public void elQrConservaLaImagenEnBase64() {
        TransporteFalso t = new TransporteFalso("mashupObtenerQr", ok(
                "<ns2:idQR>9</ns2:idQR><ns2:contenido>EUREKABANK|PAY|abc</ns2:contenido>"
                        + "<ns2:imagenBase64>UE5H</ns2:imagenBase64>"));

        ImagenQr qr = new ClienteMashupWS(t).qr(ACCESO, "9");

        assertEquals(Long.valueOf(9), qr.getIdQr());
        assertEquals("UE5H", qr.getImagenBase64());
    }

    @Test
    public void unValorIlegibleSeInformaComoRespuestaNoEntendida() {
        TransporteFalso t = new TransporteFalso("mashupIniciarSesion", ok("<ns2:clienteId>x</ns2:clienteId>"));
        try {
            new ClienteMashupWS(t).login("monster", "monster9");
            fail("Debía lanzar");
        } catch (ExcepcionServicio e) {
            assertEquals(ExcepcionServicio.SRV_000, e.getCodigo());
        }
    }
}
