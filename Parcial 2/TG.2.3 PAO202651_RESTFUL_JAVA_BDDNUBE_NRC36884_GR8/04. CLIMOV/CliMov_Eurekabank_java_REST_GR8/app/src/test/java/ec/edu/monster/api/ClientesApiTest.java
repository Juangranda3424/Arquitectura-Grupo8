package ec.edu.monster.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import ec.edu.monster.dto.RespuestaLoginDto;
import ec.edu.monster.excepciones.ExcepcionServicio;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

/** Verbo, ruta, cuerpo y credenciales de cada operación (ENDPOINTS_REST.md §3), con un transporte falso y sin red. */
public class ClientesApiTest {

    private static final String OK = "{\"estado\":\"OK\",\"codigo\":\"200\",\"mensaje\":\"Operación exitosa\"}";
    private static final String BASIC = "Basic Y3JvbWVybzpjaGljaG8=";

    /** Registra la última petición y responde siempre lo mismo. */
    private static final class Falso implements Transporte {
        final List<String> peticiones = new ArrayList<>();
        String metodo, ruta, cuerpo, autorizacion;

        @Override
        public RespuestaHttp enviar(String metodo, String ruta, String cuerpo, String autorizacion) {
            this.metodo = metodo;
            this.ruta = ruta;
            this.cuerpo = cuerpo;
            this.autorizacion = autorizacion;
            peticiones.add(metodo + " " + ruta);
            return new RespuestaHttp(200, OK);
        }
    }

    @Test
    public void loginEnviaLasCredencialesEnElCuerpoYSinCabeceraAuthorization() {
        Falso t = new Falso();

        RespuestaLoginDto r = new AutenticacionClienteApi(t).login("cromero", "chicho");

        assertTrue(r.esOk());
        assertEquals("POST", t.metodo);
        assertEquals("auth/login", t.ruta);
        assertEquals("{\"usuario\":\"cromero\",\"clave\":\"chicho\"}", t.cuerpo);
        assertNull(t.autorizacion);
    }

    @Test
    public void depositoVaAlSubrecursoDepositosConBasicYSoloElImporteEnElCuerpo() {
        Falso t = new Falso();

        new TransaccionClienteApi(t).realizarDeposito("00100001", "100.50", "cromero", "chicho");

        assertEquals("POST", t.metodo);
        assertEquals("cuentas/00100001/depositos", t.ruta);
        assertEquals("{\"importe\":\"100.50\"}", t.cuerpo);
        assertEquals(BASIC, t.autorizacion);
    }

    @Test
    public void retiroVaAlSubrecursoRetirosConBasic() {
        Falso t = new Falso();

        new TransaccionClienteApi(t).realizarRetiro("00100001", "10.00", "cromero", "chicho");

        assertEquals("POST", t.metodo);
        assertEquals("cuentas/00100001/retiros", t.ruta);
        assertEquals("{\"importe\":\"10.00\"}", t.cuerpo);
        assertEquals(BASIC, t.autorizacion);
    }

    @Test
    public void transferenciaUsaLaCuentaOrigenEnLaRutaYElDestinoEnElCuerpo() {
        Falso t = new Falso();

        new TransaccionClienteApi(t).realizarTransferencia("00200001", "00200002", "200.00", "cromero", "chicho");

        assertEquals("POST", t.metodo);
        assertEquals("cuentas/00200001/transferencias", t.ruta);
        assertEquals("{\"cuentaDestino\":\"00200002\",\"importe\":\"200.00\"}", t.cuerpo);
        assertEquals(BASIC, t.autorizacion);
    }

    @Test
    public void movimientosEsUnGetSinCuerpoConBasic() {
        Falso t = new Falso();

        new ReporteClienteApi(t).obtenerMovimientos("00100001", "cromero", "chicho");

        assertEquals("GET", t.metodo);
        assertEquals("cuentas/00100001/movimientos", t.ruta);
        assertNull(t.cuerpo);
        assertEquals(BASIC, t.autorizacion);
    }

    @Test
    public void laClaveNuncaViajaEnLaRutaNiEnElCuerpoDeLasOperacionesConBasic() {
        Falso t = new Falso();

        new TransaccionClienteApi(t).realizarDeposito("00100001", "1.00", "cromero", "chicho");

        assertTrue(!t.ruta.contains("chicho"));
        assertTrue(!t.cuerpo.contains("chicho"));
    }

    @Test
    public void sinRespuestaDelServidorElClienteLanzaRed() {
        Transporte caido = (metodo, ruta, cuerpo, autorizacion) -> {
            throw new java.io.IOException("Connection refused");
        };

        ExcepcionServicio e = assertThrows(ExcepcionServicio.class,
                () -> new AutenticacionClienteApi(caido).login("cromero", "chicho"));

        assertEquals(ExcepcionServicio.RED, e.getCodigo());
    }

    @Test
    public void unaPaginaDeProxyConHttp502ElClienteLanzaSrv000() {
        Transporte proxy = (metodo, ruta, cuerpo, autorizacion) -> new RespuestaHttp(502, "<html>Bad Gateway</html>");

        ExcepcionServicio e = assertThrows(ExcepcionServicio.class,
                () -> new ReporteClienteApi(proxy).obtenerMovimientos("00100001", "cromero", "chicho"));

        assertEquals(ExcepcionServicio.SRV_000, e.getCodigo());
    }

    @Test
    public void unCodigoDeCuentaConCaracteresEspecialesSeCodificaEnLaRuta() {
        Falso t = new Falso();

        new ReporteClienteApi(t).obtenerMovimientos("a b/../x", "cromero", "chicho");

        assertEquals("cuentas/a%20b%2F..%2Fx/movimientos", t.ruta);
    }
}
