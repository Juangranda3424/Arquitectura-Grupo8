package ec.edu.monster.ws;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ec.edu.monster.controlador.AutenticacionControlador;
import ec.edu.monster.controlador.CuentaControlador;
import ec.edu.monster.controlador.MovimientoControlador;
import ec.edu.monster.dto.MovimientoDetalleRespuesta;
import ec.edu.monster.dto.OperacionCuentaRespuesta;
import ec.edu.monster.dto.Resultado;
import ec.edu.monster.excepciones.CodigoError;
import ec.edu.monster.excepciones.ExcepcionMonster;
import ec.edu.monster.modelo.Empleado;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.servicios.CuentaServicio;
import ec.edu.monster.servicios.MovimientoServicio;
import ec.edu.monster.ws.contrato.ConvencionSoap;
import jakarta.xml.ws.Endpoint;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Pruebas de conformidad con CONVENCION_SOAP.md. Publican los tres servicios sin servidor de
 * aplicaciones y con la lógica simulada (no hay base de datos), y verifican el contrato real:
 * WSDL, esquema y mensajes que viajan por el cable.
 */
class ConvencionSoapTest {

    private static final String TNS = ConvencionSoap.TNS;
    private static final String NS_WSDL_SOAP = "http://schemas.xmlsoap.org/wsdl/soap/";
    private static final String NS_SOBRE = "http://schemas.xmlsoap.org/soap/envelope/";
    private static final String NS_XSD = "http://www.w3.org/2001/XMLSchema";

    private static final Empleado EMPLEADO = new Empleado("0001", "Romero", "Castillo",
            "Carlos Alberto", "Trujillo", "Calle 1", "cromero");

    private static final Map<String, Set<String>> OPERACIONES = Map.of(
            "ServicioAutenticacion", Set.of("login"),
            "ServicioTransaccion", Set.of("realizarDeposito", "realizarRetiro", "realizarTransferencia"),
            "ServicioReporte", Set.of("obtenerMovimientos"));

    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final List<Endpoint> ENDPOINTS = new ArrayList<>();
    private static String base;

    @BeforeAll
    static void publicarLosServiciosConLaLogicaSimulada() throws Exception {
        int puerto;
        try (ServerSocket libre = new ServerSocket(0)) {
            puerto = libre.getLocalPort();
        }
        base = "http://127.0.0.1:" + puerto + "/";

        AutenticacionServicio autenticacion = mock(AutenticacionServicio.class);
        when(autenticacion.login("cromero", "chicho")).thenReturn(EMPLEADO);
        when(autenticacion.login("cromero", "mal")).thenThrow(new ExcepcionMonster(CodigoError.AUTH_001));

        CuentaServicio cuenta = mock(CuentaServicio.class);
        when(cuenta.depositar("00100001", new BigDecimal("100.5"), "cromero", "chicho"))
                .thenReturn(new OperacionCuentaRespuesta("00100001", new BigDecimal("100.5"),
                        new BigDecimal("6900.00"), new BigDecimal("7000.50"), 8));
        when(cuenta.retirar("00100001", new BigDecimal("99999999"), "cromero", "chicho"))
                .thenThrow(new ExcepcionMonster(CodigoError.CTA_004));

        MovimientoServicio movimiento = mock(MovimientoServicio.class);
        when(movimiento.obtenerMovimientos("00200001", "cromero", "chicho")).thenReturn(List.of(
                new MovimientoDetalleRespuesta("00200001", 16, LocalDate.of(2026, 10, 26),
                        "Transferencia salida", "SALIDA", new BigDecimal("200"),
                        "Romero Carlos Alberto", "00200002"),
                new MovimientoDetalleRespuesta("00200001", 15, LocalDate.of(2022, 3, 15),
                        "Deposito", "INGRESO", new BigDecimal("1000"), "Ramos Angelica", null)));
        when(movimiento.obtenerMovimientos("99999999", "cromero", "chicho"))
                .thenThrow(new ExcepcionMonster(CodigoError.CTA_001));

        ENDPOINTS.add(Endpoint.publish(base + "ServicioAutenticacion",
                new AutenticacionWS(new AutenticacionControlador(autenticacion))));
        ENDPOINTS.add(Endpoint.publish(base + "ServicioTransaccion",
                new CuentaWS(new CuentaControlador(cuenta))));
        ENDPOINTS.add(Endpoint.publish(base + "ServicioReporte",
                new MovimientoWS(new MovimientoControlador(movimiento))));
    }

    @AfterAll
    static void detenerLosServicios() {
        ENDPOINTS.forEach(Endpoint::stop);
    }

    // ------------------------------------------------------------------ utilidades

    private static HttpResponse<String> get(String ruta) throws Exception {
        return HTTP.send(HttpRequest.newBuilder(URI.create(base + ruta)).build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private static HttpResponse<String> post(String servicio, String operacion, String cuerpo)
            throws Exception {
        String sobre = "<soapenv:Envelope xmlns:soapenv=\"" + NS_SOBRE + "\" xmlns:ws=\"" + TNS
                + "\"><soapenv:Body>" + cuerpo + "</soapenv:Body></soapenv:Envelope>";
        return enviar(servicio, TNS + servicio + "/" + operacion, sobre);
    }

    private static HttpResponse<String> enviar(String servicio, String accion, String sobre)
            throws Exception {
        HttpRequest peticion = HttpRequest.newBuilder(URI.create(base + servicio))
                .header("Content-Type", "text/xml; charset=utf-8")
                .header("SOAPAction", "\"" + accion + "\"")
                .POST(HttpRequest.BodyPublishers.ofString(sobre, StandardCharsets.UTF_8)).build();
        return HTTP.send(peticion, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private static Document xml(String contenido) throws Exception {
        DocumentBuilderFactory fabrica = DocumentBuilderFactory.newInstance();
        fabrica.setNamespaceAware(true);
        return fabrica.newDocumentBuilder()
                .parse(new ByteArrayInputStream(contenido.getBytes(StandardCharsets.UTF_8)));
    }

    /** Primer elemento con ese nombre local dentro del TNS, o null si no existe. */
    private static Element elemento(Node raiz, String nombre) {
        NodeList nodos = raiz instanceof Document d
                ? d.getElementsByTagNameNS(TNS, nombre)
                : ((Element) raiz).getElementsByTagNameNS(TNS, nombre);
        return nodos.getLength() == 0 ? null : (Element) nodos.item(0);
    }

    private static String texto(Node raiz, String nombre) {
        Element e = elemento(raiz, nombre);
        return e == null ? null : e.getTextContent();
    }

    private static List<String> hijos(Element padre) {
        List<String> nombres = new ArrayList<>();
        for (Node n = padre.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n instanceof Element e) {
                nombres.add(e.getLocalName());
            }
        }
        return nombres;
    }

    private static Document llamar(String servicio, String operacion, String cuerpo) throws Exception {
        HttpResponse<String> respuesta = post(servicio, operacion, cuerpo);
        assertEquals(200, respuesta.statusCode(), respuesta.body());
        return xml(respuesta.body());
    }

    private static String loginCon(String usuario, String clave) {
        return "<ws:login><ws:usuario>" + usuario + "</ws:usuario><ws:clave>" + clave
                + "</ws:clave></ws:login>";
    }

    // ------------------------------------------------------------------ WSDL y esquema (R1, R2, R3, R4, R5)

    @Test
    void elWsdlEsDocumentLiteralConElTnsFijoYLaSoapActionConUriDeCadaOperacion() throws Exception {
        for (var servicio : OPERACIONES.entrySet()) {
            Document wsdl = xml(get(servicio.getKey() + "?wsdl").body());

            assertEquals(TNS, wsdl.getDocumentElement().getAttribute("targetNamespace"));
            Element enlace = (Element) wsdl.getElementsByTagNameNS(NS_WSDL_SOAP, "binding").item(0);
            assertEquals("document", enlace.getAttribute("style"));
            assertEquals("literal", ((Element) wsdl.getElementsByTagNameNS(NS_WSDL_SOAP, "body")
                    .item(0)).getAttribute("use"));

            Set<String> acciones = new TreeSet<>();
            NodeList operaciones = wsdl.getElementsByTagNameNS(NS_WSDL_SOAP, "operation");
            for (int i = 0; i < operaciones.getLength(); i++) {
                acciones.add(((Element) operaciones.item(i)).getAttribute("soapAction"));
            }
            Set<String> esperadas = new TreeSet<>();
            servicio.getValue().forEach(op -> esperadas.add(TNS + servicio.getKey() + "/" + op));
            assertEquals(esperadas, acciones, servicio.getKey());
        }
    }

    @Test
    void elWsdlNombraElServicioYElPuertoSinDependerDeLaPlataforma() throws Exception {
        for (String servicio : OPERACIONES.keySet()) {
            Document wsdl = xml(get(servicio + "?wsdl").body());

            assertEquals(servicio, wsdl.getDocumentElement().getAttribute("name"));
        }
    }

    @Test
    void elEsquemaCalificaTodosLosElementosConElTns() throws Exception {
        for (String servicio : OPERACIONES.keySet()) {
            Element esquema = xml(get(servicio + "?xsd=1").body()).getDocumentElement();

            assertEquals(TNS, esquema.getAttribute("targetNamespace"), servicio);
            assertEquals("qualified", esquema.getAttribute("elementFormDefault"), servicio);
        }
    }

    @Test
    void todaOperacionDevuelveUnUnicoElementoRespuestaDeUnTipoQueExtiendeLaEnvoltura() throws Exception {
        for (var servicio : OPERACIONES.entrySet()) {
            Document esquema = xml(get(servicio.getKey() + "?xsd=1").body());
            NodeList tipos = esquema.getElementsByTagNameNS(NS_XSD, "complexType");

            for (String operacion : servicio.getValue()) {
                Element respuestaOperacion = tipoNombrado(tipos, operacion + "Response");
                List<String> campos = camposDe(respuestaOperacion);
                assertEquals(List.of("respuesta"), campos, operacion);

                String tipo = ((Element) respuestaOperacion.getElementsByTagNameNS(NS_XSD, "element")
                        .item(0)).getAttribute("type");
                Element tipoRespuesta = tipoNombrado(tipos, tipo.substring(tipo.indexOf(':') + 1));
                Element extension = (Element) tipoRespuesta.getElementsByTagNameNS(NS_XSD, "extension")
                        .item(0);
                assertNotNull(extension, tipo + " debe extender RespuestaBase");
                assertEquals("tns:RespuestaBase", extension.getAttribute("base"));
            }
            Element envoltura = tipoNombrado(tipos, "RespuestaBase");
            assertEquals(List.of("estado", "codigo", "mensaje"), camposDe(envoltura));
        }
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

    // ------------------------------------------------------------------ mensajes (R3, R6, R7, R8)

    @Test
    void unExitoResponde200ConEstadoOkCodigo200YMensajeFijoEnElCuerpo() throws Exception {
        Document doc = llamar("ServicioAutenticacion", "login", loginCon("cromero", "chicho"));

        assertEquals("OK", texto(doc, "estado"));
        assertEquals("200", texto(doc, "codigo"));
        assertEquals(Resultado.MENSAJE_EXITO, texto(doc, "mensaje"));
        assertEquals("0001", texto(doc, "codigoEmpleado"));
        assertNull(texto(doc, "clave"), "La respuesta nunca incluye la clave");
    }

    @Test
    void elRetornoSeLlamaRespuestaYTodosSusCamposVanCalificadosConElTns() throws Exception {
        Document doc = llamar("ServicioAutenticacion", "login", loginCon("cromero", "chicho"));

        Element respuesta = elemento(doc, "respuesta");
        assertNotNull(respuesta, "Debe existir <respuesta> en el TNS");
        assertEquals(List.of("estado", "codigo", "mensaje", "codigoEmpleado", "paterno", "materno",
                "nombre", "ciudad", "direccion", "usuario"), hijos(respuesta));
        for (String campo : hijos(respuesta)) {
            assertEquals(TNS, elemento(respuesta, campo).getNamespaceURI(), campo);
        }
    }

    @Test
    void unErrorDeNegocioResponde200ConEstadoErrorYSinSoapFault() throws Exception {
        HttpResponse<String> respuesta = post("ServicioAutenticacion", "login", loginCon("cromero", "mal"));

        assertEquals(200, respuesta.statusCode());
        Document doc = xml(respuesta.body());
        assertEquals("ERROR", texto(doc, "estado"));
        assertEquals("AUTH-001", texto(doc, "codigo"));
        assertEquals(CodigoError.AUTH_001.getMensaje(), texto(doc, "mensaje"));
        assertEquals(0, doc.getElementsByTagNameNS(NS_SOBRE, "Fault").getLength());
    }

    @Test
    void unaValidacionDeFormaTambienResponde200ConElErrorEnElCuerpo() throws Exception {
        Document doc = llamar("ServicioTransaccion", "realizarDeposito",
                "<ws:realizarDeposito><ws:codigoCuenta>00100001</ws:codigoCuenta><ws:importe>abc"
                        + "</ws:importe><ws:usuarioEmpleado>cromero</ws:usuarioEmpleado>"
                        + "<ws:claveEmpleado>chicho</ws:claveEmpleado></ws:realizarDeposito>");

        assertEquals("ERROR", texto(doc, "estado"));
        assertEquals("DATA-001", texto(doc, "codigo"));
    }

    @Test
    void enUnErrorLosCamposPropiosSeOmitenYSoloQuedaLaEnvoltura() throws Exception {
        Document doc = llamar("ServicioTransaccion", "realizarRetiro",
                "<ws:realizarRetiro><ws:codigoCuenta>00100001</ws:codigoCuenta><ws:importe>99999999</ws:importe><ws:usuarioEmpleado>cromero"
                        + "</ws:usuarioEmpleado><ws:claveEmpleado>chicho</ws:claveEmpleado>"
                        + "</ws:realizarRetiro>");

        assertEquals("CTA-004", texto(doc, "codigo"));
        assertEquals(List.of("estado", "codigo", "mensaje"), hijos(elemento(doc, "respuesta")));
    }

    @Test
    void todoDatoViajaComoTextoConPuntoDecimalYDosDecimales() throws Exception {
        Document doc = llamar("ServicioTransaccion", "realizarDeposito",
                "<ws:realizarDeposito><ws:codigoCuenta>00100001</ws:codigoCuenta><ws:importe>100.5"
                        + "</ws:importe><ws:usuarioEmpleado>cromero</ws:usuarioEmpleado>"
                        + "<ws:claveEmpleado>chicho</ws:claveEmpleado></ws:realizarDeposito>");

        assertEquals("OK", texto(doc, "estado"));
        assertEquals("100.50", texto(doc, "importe"));
        assertEquals("6900.00", texto(doc, "saldoAnterior"));
        assertEquals("7000.50", texto(doc, "saldoNuevo"));
        assertEquals("8", texto(doc, "numeroMovimiento"));
    }

    @Test
    void laListaSeEnvuelveEnUnContenedorConLaFechaIsoYLosOpcionalesOmitidos() throws Exception {
        Document doc = llamar("ServicioReporte", "obtenerMovimientos",
                "<ws:obtenerMovimientos><ws:codigoCuenta>00200001</ws:codigoCuenta>"
                        + "<ws:usuarioEmpleado>cromero</ws:usuarioEmpleado><ws:claveEmpleado>chicho"
                        + "</ws:claveEmpleado></ws:obtenerMovimientos>");

        Element contenedor = elemento(doc, "movimientos");
        assertNotNull(contenedor);
        NodeList items = contenedor.getElementsByTagNameNS(TNS, "movimiento");
        assertEquals(2, items.getLength());
        Element primero = (Element) items.item(0);
        assertEquals("2026-10-26", texto(primero, "fecha"));
        assertEquals("200.00", texto(primero, "importe"));
        assertEquals("00200002", texto(primero, "cuentaReferencia"));
        Element segundo = (Element) items.item(1);
        assertEquals("2022-03-15", texto(segundo, "fecha"));
        assertFalse(hijos(segundo).contains("cuentaReferencia"),
                "Un campo opcional sin valor se omite");
    }

    @Test
    void enUnErrorLaListaLlegaVaciaPeroNuncaAusente() throws Exception {
        Document doc = llamar("ServicioReporte", "obtenerMovimientos",
                "<ws:obtenerMovimientos><ws:codigoCuenta>99999999</ws:codigoCuenta>"
                        + "<ws:usuarioEmpleado>cromero</ws:usuarioEmpleado><ws:claveEmpleado>chicho"
                        + "</ws:claveEmpleado></ws:obtenerMovimientos>");

        assertEquals("ERROR", texto(doc, "estado"));
        assertEquals("CTA-001", texto(doc, "codigo"));
        Element contenedor = elemento(doc, "movimientos");
        assertNotNull(contenedor, "El contenedor debe estar presente");
        assertTrue(hijos(contenedor).isEmpty());
    }

    // ------------------------------------------------------------------ fallos de protocolo (R8)

    @Test
    void unXmlMalFormadoProduceUnSoapFaultGeneradoPorLaPlataforma() throws Exception {
        HttpResponse<String> respuesta = enviar("ServicioAutenticacion",
                TNS + "ServicioAutenticacion/login", "<esto no es xml");

        assertEquals(500, respuesta.statusCode());
        assertTrue(respuesta.body().contains("Fault"));
    }

    @Test
    void unaOperacionInexistenteProduceUnSoapFault() throws Exception {
        HttpResponse<String> respuesta = post("ServicioAutenticacion", "noExiste",
                "<ws:noExiste/>");

        assertEquals(500, respuesta.statusCode());
        assertTrue(respuesta.body().contains("Fault"));
    }
}
