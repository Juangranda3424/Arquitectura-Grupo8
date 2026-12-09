package ec.edu.monster.ws;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import ec.edu.monster.dto.MovimientoDetalleDto;
import ec.edu.monster.dto.RespuestaDepositoDto;
import ec.edu.monster.dto.RespuestaLoginDto;
import ec.edu.monster.dto.RespuestaMovimientosDto;
import ec.edu.monster.dto.RespuestaTransferenciaDto;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Los tres clientes SOAP de EurekaBank contra un servidor falso que responde con XML tal como lo devuelve Payara
 * (copiado del servidor real: campos calificados con el namespace por defecto): lo que se ENVÍA (operación, orden de los
 * parámetros, SOAPAction) y cómo se COPIA cada respuesta al DTO.
 */
public class ClientesWsTest {

    private static final String TNS = ConfiguracionServicio.TNS;

    private ServidorFalso servidor;

    @Before
    public void levantar() throws Exception {
        servidor = new ServidorFalso();
    }

    @After
    public void detener() throws Exception {
        servidor.close();
    }

    private static String respuesta(String operacion, String contenido) {
        return ServidorFalso.sobre("<" + operacion + "Response xmlns=\"" + TNS + "\"><respuesta>" + contenido
                + "</respuesta></" + operacion + "Response>");
    }

    // ------------------------------------------------------------------ autenticación

    @Test
    public void loginEnviaUsuarioYClaveEnOrdenYCopiaLosDatosDelEmpleado() {
        servidor.respuesta = respuesta("login", "<estado>OK</estado><codigo>200</codigo><mensaje>Operación exitosa</mensaje>"
                + "<codigoEmpleado>0001</codigoEmpleado><paterno>Romero</paterno><materno>Castillo</materno>"
                + "<nombre>Carlos Alberto</nombre><ciudad>Trujillo</ciudad><direccion>Call1 1 Nro. 456</direccion>"
                + "<usuario>cromero</usuario>");

        RespuestaLoginDto r = new AutenticacionClienteWS(servidor.url("/WS/ServicioAutenticacion")).login("cromero", "chicho");

        assertTrue(r.esOk());
        assertEquals("0001", r.getCodigoEmpleado());
        assertEquals("Carlos Alberto", r.getNombre());
        assertEquals("Romero", r.getPaterno());
        assertEquals("Castillo", r.getMaterno());
        assertEquals("Trujillo", r.getCiudad());
        assertEquals("cromero", r.getUsuario());
        assertEquals("\"" + TNS + "ServicioAutenticacion/login\"", servidor.accionRecibida);
        assertEquals("/WS/ServicioAutenticacion", servidor.rutaRecibida);
        assertTrue(servidor.cuerpoRecibido.contains("<ns:usuario>cromero</ns:usuario><ns:clave>chicho</ns:clave>"));
    }

    @Test
    public void unLoginInvalidoLlegaComoRespuestaDeErrorConSuMensaje() {
        servidor.respuesta = respuesta("login", "<estado>ERROR</estado><codigo>AUTH-001</codigo>"
                + "<mensaje>Usuario o clave incorrectos</mensaje>");

        RespuestaLoginDto r = new AutenticacionClienteWS(servidor.url("/s")).login("cromero", "mal");

        assertFalse(r.esOk());
        assertEquals("AUTH-001", r.getCodigo());
        assertEquals("Usuario o clave incorrectos", r.getMensaje());
        assertNull(r.getNombre());
    }

    // ------------------------------------------------------------------ transacciones

    @Test
    public void depositoEnviaLosParametrosEnElOrdenDelContratoYCopiaElResultado() {
        servidor.respuesta = respuesta("realizarDeposito", "<estado>OK</estado><codigo>200</codigo><mensaje>Operación exitosa</mensaje>"
                + "<codigoCuenta>00100001</codigoCuenta><importe>100.50</importe><saldoAnterior>7000.00</saldoAnterior>"
                + "<saldoNuevo>7100.50</saldoNuevo><numeroMovimiento>17</numeroMovimiento>");

        RespuestaDepositoDto r = new TransaccionClienteWS(servidor.url("/s"))
                .realizarDeposito("00100001", "100.50", "cromero", "chicho");

        assertEquals("00100001", r.getCodigoCuenta());
        assertEquals("7000.00", r.getSaldoAnterior());
        assertEquals("7100.50", r.getSaldoNuevo());
        assertEquals("17", r.getNumeroMovimiento());
        assertEquals("\"" + TNS + "ServicioTransaccion/realizarDeposito\"", servidor.accionRecibida);
        assertTrue(servidor.cuerpoRecibido.contains("<ns:codigoCuenta>00100001</ns:codigoCuenta><ns:importe>100.50</ns:importe>"
                + "<ns:usuarioEmpleado>cromero</ns:usuarioEmpleado><ns:claveEmpleado>chicho</ns:claveEmpleado>"));
    }

    @Test
    public void retiroUsaSuPropiaOperacion() {
        servidor.respuesta = respuesta("realizarRetiro", "<estado>ERROR</estado><codigo>CTA-004</codigo><mensaje>Saldo insuficiente</mensaje>");

        assertEquals("CTA-004", new TransaccionClienteWS(servidor.url("/s"))
                .realizarRetiro("00100001", "9999", "cromero", "chicho").getCodigo());
        assertEquals("\"" + TNS + "ServicioTransaccion/realizarRetiro\"", servidor.accionRecibida);
    }

    @Test
    public void transferenciaCopiaElResultadoDeAmbasCuentas() {
        servidor.respuesta = respuesta("realizarTransferencia", "<estado>OK</estado><codigo>200</codigo><mensaje>Operación exitosa</mensaje>"
                + "<cuentaOrigen>00200001</cuentaOrigen><cuentaDestino>00200002</cuentaDestino><importe>200.00</importe>"
                + "<saldoAnteriorOrigen>1000.00</saldoAnteriorOrigen><saldoNuevoOrigen>800.00</saldoNuevoOrigen>"
                + "<saldoAnteriorDestino>50.00</saldoAnteriorDestino><saldoNuevoDestino>250.00</saldoNuevoDestino>"
                + "<numeroMovimientoOrigen>5</numeroMovimientoOrigen><numeroMovimientoDestino>6</numeroMovimientoDestino>");

        RespuestaTransferenciaDto r = new TransaccionClienteWS(servidor.url("/s"))
                .realizarTransferencia("00200001", "00200002", "200", "cromero", "chicho");

        assertEquals("800.00", r.getSaldoNuevoOrigen());
        assertEquals("250.00", r.getSaldoNuevoDestino());
        assertEquals("5", r.getNumeroMovimientoOrigen());
        assertEquals("6", r.getNumeroMovimientoDestino());
        assertTrue(servidor.cuerpoRecibido.contains("<ns:cuentaOrigen>00200001</ns:cuentaOrigen><ns:cuentaDestino>00200002</ns:cuentaDestino>"
                + "<ns:importe>200</ns:importe><ns:usuarioEmpleado>cromero</ns:usuarioEmpleado>"));
    }

    // ------------------------------------------------------------------ reporte

    @Test
    public void movimientosConservanElOrdenDelServidorYLaCuentaDeReferenciaEsOpcional() {
        servidor.respuesta = respuesta("obtenerMovimientos", "<estado>OK</estado><codigo>200</codigo><mensaje>Operación exitosa</mensaje>"
                + "<movimientos>"
                + "<movimiento><codigoCuenta>00100001</codigoCuenta><numeroMovimiento>16</numeroMovimiento><fecha>2026-10-26</fecha>"
                + "<tipoMovimiento>Deposito</tipoMovimiento><accion>INGRESO</accion><importe>400.00</importe>"
                + "<empleadoNombre>Romero Carlos Alberto</empleadoNombre></movimiento>"
                + "<movimiento><codigoCuenta>00100001</codigoCuenta><numeroMovimiento>15</numeroMovimiento><fecha>2026-10-25</fecha>"
                + "<tipoMovimiento>Transferencia</tipoMovimiento><accion>SALIDA</accion><importe>100.00</importe>"
                + "<empleadoNombre>Romero Carlos Alberto</empleadoNombre><cuentaReferencia>00200002</cuentaReferencia></movimiento>"
                + "</movimientos>");

        RespuestaMovimientosDto r = new ReporteClienteWS(servidor.url("/s")).obtenerMovimientos("00100001", "cromero", "chicho");

        assertEquals(2, r.getMovimientos().size());
        MovimientoDetalleDto primero = r.getMovimientos().get(0);
        assertEquals("16", primero.getNumeroMovimiento());
        assertEquals("2026-10-26", primero.getFecha());
        assertEquals("INGRESO", primero.getAccion());
        assertEquals("400.00", primero.getImporte());
        assertNull(primero.getCuentaReferencia());
        assertEquals("15", r.getMovimientos().get(1).getNumeroMovimiento());
        assertEquals("00200002", r.getMovimientos().get(1).getCuentaReferencia());
        assertEquals("\"" + TNS + "ServicioReporte/obtenerMovimientos\"", servidor.accionRecibida);
        assertTrue(servidor.cuerpoRecibido.contains("<ns:codigoCuenta>00100001</ns:codigoCuenta>"
                + "<ns:usuarioEmpleado>cromero</ns:usuarioEmpleado><ns:claveEmpleado>chicho</ns:claveEmpleado>"));
    }

    @Test
    public void unaCuentaSinMovimientosOUnErrorLlegaConLaListaVaciaYNoNula() {
        servidor.respuesta = respuesta("obtenerMovimientos", "<estado>ERROR</estado><codigo>CTA-001</codigo>"
                + "<mensaje>La cuenta no existe</mensaje><movimientos/>");

        RespuestaMovimientosDto r = new ReporteClienteWS(servidor.url("/s")).obtenerMovimientos("99999999", "cromero", "chicho");

        assertFalse(r.esOk());
        assertTrue(r.getMovimientos().isEmpty());
    }
}
