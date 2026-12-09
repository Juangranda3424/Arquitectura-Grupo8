package ec.edu.monster.mashup.ws;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ec.edu.monster.dto.Resultado;
import ec.edu.monster.mashup.controlador.MashupControlador;
import ec.edu.monster.mashup.dto.DatosMashup;
import ec.edu.monster.ws.contrato.ConvencionSoap;
import jakarta.xml.ws.Endpoint;
import java.io.ByteArrayInputStream;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * Conformidad de ServicioMashup con CONVENCION_SOAP.md: publica el servicio sin servidor de aplicaciones y con
 * el controlador simulado, y verifica el contrato real (WSDL, esquema y mensajes).
 */
class MashupConvencionSoapTest {

    private static final String TNS = ConvencionSoap.TNS;
    private static final String SERVICIO = ConvencionSoap.SERVICIO_MASHUP;
    private static final String NS_SOBRE = "http://schemas.xmlsoap.org/soap/envelope/";
    private static final String NS_XSD = "http://www.w3.org/2001/XMLSchema";

    private static final Set<String> OPERACIONES = Set.of(
            "mashupIniciarSesion", "mashupObtenerPerfil", "mashupListarCuentas", "mashupListarMovimientos",
            "mashupDepositar", "mashupRetirar", "mashupConvertirMoneda", "mashupListarAgencias",
            "mashupListarComercios", "mashupRegistrarComercio", "mashupGenerarQr", "mashupObtenerQr",
            "mashupIdentificarComercio", "mashupPagarConQr", "mashupObtenerComprobante",
            "mashupListarHistorialPagos");

    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static Endpoint endpoint;
    private static String base;

    @BeforeAll
    static void publicarConElControladorSimulado() throws Exception {
        int puerto;
        try (ServerSocket libre = new ServerSocket(0)) {
            puerto = libre.getLocalPort();
        }
        base = "http://127.0.0.1:" + puerto + "/";

        MashupControlador controlador = mock(MashupControlador.class);
        when(controlador.login(eq("monster"), eq("monster9"), any()))
                .thenReturn(Resultado.exito(new DatosMashup.Sesion("1", "Monster", "CLIENTE")));
        when(controlador.login(eq("monster"), eq("mal"), any()))
                .thenReturn(Resultado.error("AUTH-001", "Usuario o clave incorrectos"));
        when(controlador.cuentas(any())).thenReturn(Resultado.exito(List.of(
                new DatosMashup.Cuenta("1", "22000012345", "AHORROS", "2500.00", "USD", "ACTIVA"))));
        when(controlador.comercios(any())).thenReturn(Resultado.error("PERM-001",
                "No tiene permiso para esta operación"));
        when(controlador.qr(any(), eq("7"))).thenReturn(Resultado.exito(
                new DatosMashup.Qr("7", "EUREKABANK|PAY|abc", "UE5H")));
        endpoint = Endpoint.publish(base + SERVICIO, new MashupWS(controlador));
    }

    @AfterAll
    static void detener() {
        endpoint.stop();
    }

    private static HttpResponse<String> get(String ruta) throws Exception {
        return HTTP.send(HttpRequest.newBuilder(URI.create(base + ruta)).build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private static Document llamar(String operacion, String cuerpo) throws Exception {
        String sobre = "<soapenv:Envelope xmlns:soapenv=\"" + NS_SOBRE + "\" xmlns:ws=\"" + TNS
                + "\"><soapenv:Body>" + cuerpo + "</soapenv:Body></soapenv:Envelope>";
        HttpRequest peticion = HttpRequest.newBuilder(URI.create(base + SERVICIO))
                .header("Content-Type", "text/xml; charset=utf-8")
                .header("SOAPAction", "\"" + TNS + SERVICIO + "/" + operacion + "\"")
                .POST(HttpRequest.BodyPublishers.ofString(sobre, StandardCharsets.UTF_8)).build();
        HttpResponse<String> r = HTTP.send(peticion, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        assertEquals(200, r.statusCode(), r.body());
        return xml(r.body());
    }

    private static Document xml(String contenido) throws Exception {
        DocumentBuilderFactory fabrica = DocumentBuilderFactory.newInstance();
        fabrica.setNamespaceAware(true);
        return fabrica.newDocumentBuilder()
                .parse(new ByteArrayInputStream(contenido.getBytes(StandardCharsets.UTF_8)));
    }

    private static String texto(Document doc, String nombre) {
        NodeList nodos = doc.getElementsByTagNameNS(TNS, nombre);
        return nodos.getLength() == 0 ? null : nodos.item(0).getTextContent();
    }

    private static String credenciales(String usuario, String clave) {
        return "<ws:usuario>" + usuario + "</ws:usuario><ws:clave>" + clave + "</ws:clave>";
    }

    private static Element tipoNombrado(NodeList tipos, String nombre) {
        for (int i = 0; i < tipos.getLength(); i++) {
            Element tipo = (Element) tipos.item(i);
            if (nombre.equals(tipo.getAttribute("name"))) {
                return tipo;
            }
        }
        throw new AssertionError("El esquema no declara el tipo " + nombre);
    }

    private static List<String> camposDe(Element tipo) {
        List<String> campos = new ArrayList<>();
        NodeList elementos = tipo.getElementsByTagNameNS(NS_XSD, "element");
        for (int i = 0; i < elementos.getLength(); i++) {
            campos.add(((Element) elementos.item(i)).getAttribute("name"));
        }
        return campos;
    }

    @Test
    void elWsdlPublicaLasDieciseisOperacionesConPrefijoMashupYSuSoapActionConUri() throws Exception {
        String wsdl = get(SERVICIO + "?wsdl").body();

        for (String operacion : OPERACIONES) {
            assertTrue(wsdl.contains("soapAction=\"" + TNS + SERVICIO + "/" + operacion + "\""), operacion);
        }
        assertTrue(wsdl.contains("name=\"" + SERVICIO + "\""));
        assertTrue(wsdl.contains("name=\"" + SERVICIO + "Port\""));
        assertTrue(wsdl.contains("style=\"document\""));
    }

    @Test
    void todaOperacionDevuelveUnUnicoElementoRespuestaDeUnTipoQueExtiendeLaEnvoltura() throws Exception {
        Document esquema = xml(get(SERVICIO + "?xsd=1").body());
        NodeList tipos = esquema.getElementsByTagNameNS(NS_XSD, "complexType");

        for (String operacion : OPERACIONES) {
            Element respuestaOperacion = tipoNombrado(tipos, operacion + "Response");
            assertEquals(List.of("respuesta"), camposDe(respuestaOperacion), operacion);
            String tipo = ((Element) respuestaOperacion.getElementsByTagNameNS(NS_XSD, "element")
                    .item(0)).getAttribute("type");
            Element tipoRespuesta = tipoNombrado(tipos, tipo.substring(tipo.indexOf(':') + 1));
            Element extension = (Element) tipoRespuesta.getElementsByTagNameNS(NS_XSD, "extension").item(0);
            assertNotNull(extension, tipo + " debe extender RespuestaBase");
            assertEquals("tns:RespuestaBase", extension.getAttribute("base"));
            for (String campo : camposDe(tipoRespuesta)) {
                assertFalse(Set.of("estado", "codigo", "mensaje").contains(campo),
                        tipo + " repite un campo de la envoltura: " + campo);
            }
        }
    }

    @Test
    void unExitoResponde200ConLaEnvolturaYLosCamposCalificados() throws Exception {
        Document doc = llamar("mashupIniciarSesion",
                "<ws:mashupIniciarSesion>" + credenciales("monster", "monster9") + "</ws:mashupIniciarSesion>");

        assertEquals("OK", texto(doc, "estado"));
        assertEquals("200", texto(doc, "codigo"));
        assertEquals("1", texto(doc, "clienteId"));
        assertEquals("CLIENTE", texto(doc, "rol"));
    }

    @Test
    void unErrorDeNegocioResponde200ConEstadoErrorYSinSoapFault() throws Exception {
        Document doc = llamar("mashupIniciarSesion",
                "<ws:mashupIniciarSesion>" + credenciales("monster", "mal") + "</ws:mashupIniciarSesion>");

        assertEquals("ERROR", texto(doc, "estado"));
        assertEquals("AUTH-001", texto(doc, "codigo"));
        assertEquals(0, doc.getElementsByTagNameNS(NS_SOBRE, "Fault").getLength());
        assertNull(texto(doc, "clienteId"));
    }

    @Test
    void laListaSeEnvuelveEnUnContenedorConElEstadoComoEstadoCuenta() throws Exception {
        Document doc = llamar("mashupListarCuentas",
                "<ws:mashupListarCuentas>" + credenciales("monster", "monster9") + "</ws:mashupListarCuentas>");

        assertEquals(1, doc.getElementsByTagNameNS(TNS, "cuentas").getLength());
        assertEquals("ACTIVA", texto(doc, "estadoCuenta"));
        assertEquals("2500.00", texto(doc, "saldo"));
    }

    @Test
    void unPermisoDenegadoEnUnaListaLlegaSinElementosPeroConLaEnvoltura() throws Exception {
        Document doc = llamar("mashupListarComercios",
                "<ws:mashupListarComercios>" + credenciales("monster", "monster9")
                        + "</ws:mashupListarComercios>");

        assertEquals("ERROR", texto(doc, "estado"));
        assertEquals("PERM-001", texto(doc, "codigo"));
        assertEquals(0, doc.getElementsByTagNameNS(TNS, "comercio").getLength());
    }

    @Test
    void elQrViajaComoTextoBase64() throws Exception {
        Document doc = llamar("mashupObtenerQr", "<ws:mashupObtenerQr>" + credenciales("admin", "x")
                + "<ws:idQr>7</ws:idQr></ws:mashupObtenerQr>");

        assertEquals("UE5H", texto(doc, "imagenBase64"));
    }

    @Test
    void unaOperacionInexistenteProduceUnSoapFault() throws Exception {
        String sobre = "<soapenv:Envelope xmlns:soapenv=\"" + NS_SOBRE + "\" xmlns:ws=\"" + TNS
                + "\"><soapenv:Body><ws:noExiste/></soapenv:Body></soapenv:Envelope>";
        HttpResponse<String> r = HTTP.send(HttpRequest.newBuilder(URI.create(base + SERVICIO))
                .header("Content-Type", "text/xml; charset=utf-8")
                .POST(HttpRequest.BodyPublishers.ofString(sobre, StandardCharsets.UTF_8)).build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        assertTrue(r.body().contains("Fault"));
    }
}
