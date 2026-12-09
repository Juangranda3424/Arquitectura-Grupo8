package ec.edu.monster.controlador;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import ec.edu.monster.dto.RespuestaDepositoDto;
import ec.edu.monster.dto.RespuestaLoginDto;
import ec.edu.monster.dto.RespuestaRetiroDto;
import ec.edu.monster.dto.RespuestaTransferenciaDto;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.servicios.CuentaServicio;
import ec.edu.monster.api.TransaccionCliente;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/** Depósito, retiro y transferencia: validación en el orden de la pantalla, tarjetas del resultado y sesión no válida. */
public class OperacionControladorTest {

    @Rule
    public InstantTaskExecutorRule reglaLiveData = new InstantTaskExecutorRule();

    private final Sesion sesion = new Sesion();
    private final List<String> llamadas = new ArrayList<>();
    private String codigoDeError;
    private CuentaServicio cuenta;
    private AutenticacionServicio autenticacion;

    @Before
    public void preparar() {
        sesion.iniciar("cromero", "chicho", "0001", "Carlos Alberto", "Romero", "Castillo");
        autenticacion = new AutenticacionServicio((usuario, clave) -> new RespuestaLoginDto(), sesion);
        cuenta = new CuentaServicio(new TransaccionCliente() {
            @Override
            public RespuestaDepositoDto realizarDeposito(String c, String importe, String u, String k) {
                llamadas.add("deposito(" + c + "," + importe + ")");
                RespuestaDepositoDto r = new RespuestaDepositoDto();
                llenar(r);
                r.setCodigoCuenta(c);
                r.setImporte(importe);
                r.setSaldoAnterior("1000.00");
                r.setSaldoNuevo("1250.00");
                r.setNumeroMovimiento("12");
                return r;
            }

            @Override
            public RespuestaRetiroDto realizarRetiro(String c, String importe, String u, String k) {
                llamadas.add("retiro(" + c + "," + importe + ")");
                RespuestaRetiroDto r = new RespuestaRetiroDto();
                llenar(r);
                r.setCodigoCuenta(c);
                r.setImporte(importe);
                r.setSaldoAnterior("1000.00");
                r.setSaldoNuevo("750.00");
                r.setNumeroMovimiento("13");
                return r;
            }

            @Override
            public RespuestaTransferenciaDto realizarTransferencia(String o, String d, String importe, String u, String k) {
                llamadas.add("transferencia(" + o + "," + d + "," + importe + ")");
                RespuestaTransferenciaDto r = new RespuestaTransferenciaDto();
                llenar(r);
                r.setCuentaOrigen(o);
                r.setCuentaDestino(d);
                r.setImporte(importe);
                r.setSaldoAnteriorOrigen("1000.00");
                r.setSaldoNuevoOrigen("800.00");
                r.setSaldoAnteriorDestino("50.00");
                r.setSaldoNuevoDestino("250.00");
                r.setNumeroMovimientoOrigen("5");
                r.setNumeroMovimientoDestino("6");
                return r;
            }

            private void llenar(ec.edu.monster.dto.RespuestaBaseDto r) {
                if (codigoDeError == null) {
                    r.setEstado("OK");
                    r.setCodigo("200");
                    r.setMensaje("Operación exitosa");
                } else {
                    r.setEstado("ERROR");
                    r.setCodigo(codigoDeError);
                    r.setMensaje("Mensaje del servidor");
                }
            }
        }, sesion);
    }

    private DepositoControlador deposito() {
        return new DepositoControlador(cuenta, autenticacion, sesion, Runnable::run);
    }

    private static <D> ControladorBase.Estado<D> estado(ControladorBase<D> c) {
        return c.getEstado().getValue();
    }

    @Test
    public void elDepositoValidaLosVaciosEnElOrdenDeLaPantallaSinLlamarAlServidor() {
        DepositoControlador c = deposito();

        c.depositar("", "");
        assertEquals("El campo código de cuenta es obligatorio", estado(c).mensaje);
        c.depositar("00100001", " ");
        assertEquals("El campo importe es obligatorio", estado(c).mensaje);

        assertTrue(llamadas.isEmpty());
    }

    @Test
    public void unDepositoCorrectoPublicaUnaTarjetaDeIngresoSinMensajeAparte() {
        DepositoControlador c = deposito();

        c.depositar("00100001", "250,00");

        assertEquals("deposito(00100001,250.00)", llamadas.get(0));
        ControladorBase.Estado<DatosOperacion> e = estado(c);
        assertFalse(e.error);
        assertNull(e.mensaje);
        assertEquals(1, e.datos.tarjetas.size());
        assertEquals("Depósito realizado correctamente", e.datos.tarjetas.get(0).titulo);
        assertTrue(e.datos.tarjetas.get(0).suma);
        assertEquals("1250.00", e.datos.tarjetas.get(0).saldoNuevo);
        assertEquals("12", e.datos.tarjetas.get(0).numeroMovimiento);
    }

    @Test
    public void unRetiroCorrectoPublicaUnaTarjetaDeSalida() {
        RetiroControlador c = new RetiroControlador(cuenta, autenticacion, sesion, Runnable::run);

        c.retirar("00100001", "250");

        assertEquals("Retiro realizado correctamente", estado(c).datos.tarjetas.get(0).titulo);
        assertFalse(estado(c).datos.tarjetas.get(0).suma);
    }

    @Test
    public void laTransferenciaValidaEnElOrdenOrigenDestinoImporte() {
        TransferenciaControlador c = new TransferenciaControlador(cuenta, autenticacion, sesion, Runnable::run);

        c.transferir("", "", "");
        assertEquals("El campo cuenta de origen es obligatorio", estado(c).mensaje);
        c.transferir("00200001", "", "");
        assertEquals("El campo cuenta de destino es obligatorio", estado(c).mensaje);
        c.transferir("00200001", "00200002", "");
        assertEquals("El campo importe es obligatorio", estado(c).mensaje);

        assertTrue(llamadas.isEmpty());
    }

    @Test
    public void unaTransferenciaCorrectaPublicaDosTarjetasYUnSoloMensajeDeExito() {
        TransferenciaControlador c = new TransferenciaControlador(cuenta, autenticacion, sesion, Runnable::run);

        c.transferir("00200001", "00200002", "200");

        ControladorBase.Estado<DatosOperacion> e = estado(c);
        assertEquals("Transferencia realizada correctamente", e.mensaje);
        assertFalse(e.error);
        assertEquals(2, e.datos.tarjetas.size());
        assertEquals("Cuenta de origen", e.datos.tarjetas.get(0).titulo);
        assertFalse(e.datos.tarjetas.get(0).suma);
        assertEquals("800.00", e.datos.tarjetas.get(0).saldoNuevo);
        assertEquals("Cuenta de destino", e.datos.tarjetas.get(1).titulo);
        assertTrue(e.datos.tarjetas.get(1).suma);
        assertEquals("250.00", e.datos.tarjetas.get(1).saldoNuevo);
    }

    @Test
    public void unErrorDeNegocioMuestraSoloSuMensajeYNoPublicaTarjetas() {
        codigoDeError = "CTA-004";
        DepositoControlador c = deposito();

        c.depositar("00100001", "100");

        assertTrue(estado(c).error);
        assertEquals("Mensaje del servidor", estado(c).mensaje);
        assertTrue(estado(c).datos.tarjetas.isEmpty());
        assertFalse(estado(c).datos.sesionNoValida);
        assertTrue(sesion.estaActiva());
    }

    @Test
    public void unAuth001DuranteUnaOperacionBorraLaSesionYPideVolverAlLogin() {
        codigoDeError = "AUTH-001";
        DepositoControlador c = deposito();

        c.depositar("00100001", "100");

        assertTrue(estado(c).datos.sesionNoValida);
        assertEquals("Su sesión ya no es válida, inicie sesión nuevamente", estado(c).mensaje);
        assertFalse(sesion.estaActiva());
        assertFalse(c.haySesion());
    }
}
