package ec.edu.monster.mashup.ws;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.UsuarioSesion;
import ec.edu.monster.ws.generado.mashup.MashupCuenta;
import ec.edu.monster.ws.generado.mashup.RespuestaBase;
import ec.edu.monster.ws.generado.mashup.RespuestaMashupCuentas;
import ec.edu.monster.ws.generado.mashup.RespuestaMashupQr;
import ec.edu.monster.ws.generado.mashup.RespuestaMashupSesion;
import ec.edu.monster.ws.generado.mashup.ServicioMashup;
import jakarta.xml.ws.WebServiceException;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.Base64;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

/** El cliente SOAP del Mashup con el proxy simulado: sin red ni servidor. */
class ClienteMashupWSTest {

    private static final AccesoMashup ACCESO = new AccesoMashup("monster", "monster9");

    private ClienteMashup cliente;

    /** Proxy simulado: cualquier operación del puerto devuelve (o lanza) lo que indique la respuesta. */
    private void puertoResponde(Supplier<Object> respuesta) {
        ServicioMashup puerto = (ServicioMashup) Proxy.newProxyInstance(
                ServicioMashup.class.getClassLoader(), new Class<?>[] {ServicioMashup.class},
                (proxy, metodo, args) -> respuesta.get());
        cliente = new ClienteMashupWS(puerto);
    }

    private static <R extends RespuestaBase> R ok(R respuesta) {
        respuesta.setEstado("OK");
        respuesta.setCodigo("200");
        respuesta.setMensaje("Operación exitosa");
        return respuesta;
    }

    @Test
    void elLoginConvierteLaSesion() {
        RespuestaMashupSesion r = ok(new RespuestaMashupSesion());
        r.setClienteId("7");
        r.setNombre("Monster");
        r.setRol("CLIENTE");
        puertoResponde(() -> r);

        UsuarioSesion sesion = cliente.login("monster", "monster9");

        assertEquals(7L, sesion.clienteId());
        assertEquals("CLIENTE", sesion.rol());
    }

    @Test
    void unErrorDelServidorLlegaConSuCodigoYSuMensaje() {
        RespuestaMashupSesion r = new RespuestaMashupSesion();
        r.setEstado("ERROR");
        r.setCodigo("AUTH-001");
        r.setMensaje("Usuario o clave incorrectos");
        puertoResponde(() -> r);

        ExcepcionMashup e = assertThrows(ExcepcionMashup.class, () -> cliente.login("monster", "mal"));

        assertEquals("AUTH-001", e.getCodigo());
        assertEquals("Usuario o clave incorrectos", e.getMessage());
        assertTrue(e.esSesionNoValida());
    }

    @Test
    void unFalloDeRedSeTraduceACodigoRedSinDejarSalirJaxWs() {
        puertoResponde(() -> {
            throw new WebServiceException("caído");
        });

        ExcepcionMashup e = assertThrows(ExcepcionMashup.class, () -> cliente.cuentas(ACCESO));

        assertEquals(ExcepcionMashup.RED, e.getCodigo());
        assertTrue(e.esTecnico());
    }

    @Test
    void unaRespuestaSinEnvolturaNoSeEntiende() {
        puertoResponde(() -> new RespuestaMashupCuentas());

        ExcepcionMashup e = assertThrows(ExcepcionMashup.class, () -> cliente.cuentas(ACCESO));

        assertEquals(ExcepcionMashup.SRV_000, e.getCodigo());
    }

    @Test
    void lasCuentasSeConviertenYElEstadoVieneDeEstadoCuenta() {
        RespuestaMashupCuentas r = ok(new RespuestaMashupCuentas());
        r.setCuentas(new RespuestaMashupCuentas.Cuentas());
        MashupCuenta c = new MashupCuenta();
        c.setId("3");
        c.setNumero("22000012345");
        c.setTipo("AHORROS");
        c.setSaldo("2500.00");
        c.setMoneda("USD");
        c.setEstadoCuenta("ACTIVA");
        r.getCuentas().getCuenta().add(c);
        puertoResponde(() -> r);

        List<CuentaResumen> cuentas = cliente.cuentas(ACCESO);

        assertEquals(1, cuentas.size());
        assertEquals(new BigDecimal("2500.00"), cuentas.get(0).getSaldo());
        assertEquals("ACTIVA", cuentas.get(0).getEstado());
    }

    @Test
    void unaListaSinContenedorEsUnaListaVacia() {
        puertoResponde(() -> ok(new RespuestaMashupCuentas()));

        assertTrue(cliente.cuentas(ACCESO).isEmpty());
    }

    @Test
    void elQrBase64SeDecodificaAPng() {
        byte[] png = {1, 2, 3, 4};
        RespuestaMashupQr r = ok(new RespuestaMashupQr());
        r.setIdQR("9");
        r.setContenido("EUREKABANK|PAY|abc");
        r.setImagenBase64(Base64.getEncoder().encodeToString(png));
        puertoResponde(() -> r);

        ImagenQr imagen = cliente.qr(new AccesoMashup("admin", "x"), "9");

        assertEquals(9L, imagen.idQr());
        assertArrayEquals(png, imagen.png());
    }

    @Test
    void unValorIlegibleEnLosDatosSeInformaComoRespuestaNoEntendida() {
        RespuestaMashupSesion r = ok(new RespuestaMashupSesion());
        r.setClienteId("no-numero");
        puertoResponde(() -> r);

        ExcepcionMashup e = assertThrows(ExcepcionMashup.class, () -> cliente.login("monster", "monster9"));

        assertEquals(ExcepcionMashup.SRV_000, e.getCodigo());
    }
}
