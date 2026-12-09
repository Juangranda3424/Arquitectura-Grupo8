package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.Verificador.igual;
import static ec.edu.monster.pruebas.Verificador.lanza;
import static ec.edu.monster.pruebas.Verificador.verdadero;

import ec.edu.monster.api.AutenticacionClienteApi;
import ec.edu.monster.api.ReporteClienteApi;
import ec.edu.monster.api.RespuestaHttp;
import ec.edu.monster.api.Transporte;
import ec.edu.monster.api.TransaccionClienteApi;
import ec.edu.monster.dto.RespuestaLoginDto;
import ec.edu.monster.excepciones.ExcepcionServicio;
import java.io.IOException;

/**
 * Pruebas manuales de la capa {@code api} (ejecutar con <i>Run File</i>). Cada una replica un método JUnit del mismo
 * nombre de {@code ClientesApiTest}; usan un transporte falso, sin red.
 */
public class PruebasApi {

    private static final String OK = "{\"estado\":\"OK\",\"codigo\":\"200\",\"mensaje\":\"Operación exitosa\"}";
    private static final String BASIC = "Basic Y3JvbWVybzpjaGljaG8=";

    /** Registra la última petición y responde siempre OK. */
    private static final class Falso implements Transporte {
        String metodo, ruta, cuerpo, autorizacion;

        @Override
        public RespuestaHttp enviar(String metodo, String ruta, String cuerpo, String autorizacion) {
            this.metodo = metodo;
            this.ruta = ruta;
            this.cuerpo = cuerpo;
            this.autorizacion = autorizacion;
            return new RespuestaHttp(200, OK);
        }
    }

    public static void main(String[] args) {
        System.exit(ejecutar(1).resumen());
    }

    public static Verificador ejecutar(int primera) {
        Verificador v = new Verificador("Pruebas de api", primera);
        PruebasApi p = new PruebasApi();

        v.ejecutar("loginEnviaLasCredencialesEnElCuerpoYSinCabeceraAuthorization",
                p::loginEnviaLasCredencialesEnElCuerpoYSinCabeceraAuthorization);
        v.ejecutar("depositoVaAlSubrecursoDepositosConBasicYSoloElImporteEnElCuerpo",
                p::depositoVaAlSubrecursoDepositosConBasicYSoloElImporteEnElCuerpo);
        v.ejecutar("transferenciaUsaLaCuentaOrigenEnLaRutaYElDestinoEnElCuerpo",
                p::transferenciaUsaLaCuentaOrigenEnLaRutaYElDestinoEnElCuerpo);
        v.ejecutar("movimientosEsUnGetSinCuerpoConBasic", p::movimientosEsUnGetSinCuerpoConBasic);
        v.ejecutar("sinRespuestaDelServidorElClienteLanzaRed", p::sinRespuestaDelServidorElClienteLanzaRed);
        v.ejecutar("unaPaginaDeProxyConHttp502ElClienteLanzaSrv000",
                p::unaPaginaDeProxyConHttp502ElClienteLanzaSrv000);
        return v;
    }

    /** Réplica de ClientesApiTest.loginEnviaLasCredencialesEnElCuerpoYSinCabeceraAuthorization */
    private void loginEnviaLasCredencialesEnElCuerpoYSinCabeceraAuthorization() {
        Falso t = new Falso();

        RespuestaLoginDto r = new AutenticacionClienteApi(t).login("cromero", "chicho");

        verdadero(r.esOk(), "respuesta OK");
        igual("POST", t.metodo);
        igual("auth/login", t.ruta);
        igual("{\"usuario\":\"cromero\",\"clave\":\"chicho\"}", t.cuerpo);
        verdadero(t.autorizacion == null, "sin cabecera Authorization");
    }

    /** Réplica de ClientesApiTest.depositoVaAlSubrecursoDepositosConBasicYSoloElImporteEnElCuerpo */
    private void depositoVaAlSubrecursoDepositosConBasicYSoloElImporteEnElCuerpo() {
        Falso t = new Falso();

        new TransaccionClienteApi(t).realizarDeposito("00100001", "100.50", "cromero", "chicho");

        igual("POST", t.metodo);
        igual("cuentas/00100001/depositos", t.ruta);
        igual("{\"importe\":\"100.50\"}", t.cuerpo);
        igual(BASIC, t.autorizacion);
    }

    /** Réplica de ClientesApiTest.transferenciaUsaLaCuentaOrigenEnLaRutaYElDestinoEnElCuerpo */
    private void transferenciaUsaLaCuentaOrigenEnLaRutaYElDestinoEnElCuerpo() {
        Falso t = new Falso();

        new TransaccionClienteApi(t).realizarTransferencia("00200001", "00200002", "200.00", "cromero", "chicho");

        igual("POST", t.metodo);
        igual("cuentas/00200001/transferencias", t.ruta);
        igual("{\"cuentaDestino\":\"00200002\",\"importe\":\"200.00\"}", t.cuerpo);
        igual(BASIC, t.autorizacion);
    }

    /** Réplica de ClientesApiTest.movimientosEsUnGetSinCuerpoConBasic */
    private void movimientosEsUnGetSinCuerpoConBasic() {
        Falso t = new Falso();

        new ReporteClienteApi(t).obtenerMovimientos("00100001", "cromero", "chicho");

        igual("GET", t.metodo);
        igual("cuentas/00100001/movimientos", t.ruta);
        verdadero(t.cuerpo == null, "sin cuerpo");
        igual(BASIC, t.autorizacion);
    }

    /** Réplica de ClientesApiTest.sinRespuestaDelServidorElClienteLanzaRed */
    private void sinRespuestaDelServidorElClienteLanzaRed() {
        Transporte caido = (metodo, ruta, cuerpo, autorizacion) -> {
            throw new IOException("Connection refused");
        };

        lanza(ExcepcionServicio.RED, () -> new AutenticacionClienteApi(caido).login("cromero", "chicho"));
    }

    /** Réplica de ClientesApiTest.unaPaginaDeProxyConHttp502ElClienteLanzaSrv000 */
    private void unaPaginaDeProxyConHttp502ElClienteLanzaSrv000() {
        Transporte proxy = (metodo, ruta, cuerpo, autorizacion) -> new RespuestaHttp(502, "<html>Bad Gateway</html>");

        lanza(ExcepcionServicio.SRV_000,
                () -> new ReporteClienteApi(proxy).obtenerMovimientos("00100001", "cromero", "chicho"));
    }
}
