package ec.edu.monster.servicios;

import static ec.edu.monster.servicios.ClientesFalsos.error;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import ec.edu.monster.dto.RespuestaDepositoDto;
import ec.edu.monster.dto.RespuestaRetiroDto;
import ec.edu.monster.dto.RespuestaTransferenciaDto;
import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.ClientesFalsos.TransaccionFalsa;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class CuentaServicioTest {

    private TransaccionFalsa cliente;
    private Sesion sesion;
    private CuentaServicio servicio;

    @Before
    public void preparar() {
        cliente = new TransaccionFalsa();
        sesion = new Sesion();
        sesion.iniciar("cromero", "chicho", "0001", "Carlos Alberto", "Romero", "Castillo");
        servicio = new CuentaServicio(cliente, sesion);
    }

    // ------------------------------------------------------------------ depósito

    @Test
    public void depositarEnviaLaCuentaElImporteYLasCredencialesDeLaSesion() {
        RespuestaDepositoDto respuesta = servicio.depositar("00100001", "100.50");

        assertSame(cliente.deposito, respuesta);
        assertEquals(List.of("realizarDeposito(00100001,100.50,cromero,chicho)"), cliente.llamadas);
    }

    @Test
    public void elImporteConComaSeEnviaConPuntoDecimal() {
        servicio.depositar("00100001", "100,50");

        assertEquals(List.of("realizarDeposito(00100001,100.50,cromero,chicho)"), cliente.llamadas);
    }

    @Test
    public void depositarRecortaLosEspaciosDeLaCuentaYDelImporte() {
        servicio.depositar("  00100001 ", " 100,5  ");

        assertEquals(List.of("realizarDeposito(00100001,100.5,cromero,chicho)"), cliente.llamadas);
    }

    @Test
    public void unErrorDeNegocioDelDepositoLanzaElCodigoYElMensajeDelServidor() {
        cliente.deposito = error(new RespuestaDepositoDto(), "CTA-001", "La cuenta no existe");

        ExcepcionServicio e = assertThrows(ExcepcionServicio.class, () -> servicio.depositar("99999999", "10"));

        assertEquals("CTA-001", e.getCodigo());
        assertEquals("La cuenta no existe", e.getMessage());
    }

    @Test
    public void unErrorDeFormatoDelServidorSeMuestraTalCualSinValidarEnElCliente() {
        cliente.deposito = error(new RespuestaDepositoDto(), "DATA-001", "El campo importe no puede tener más de 2 decimales");

        ExcepcionServicio e = assertThrows(ExcepcionServicio.class, () -> servicio.depositar("00100001", "10.999"));

        assertEquals("El campo importe no puede tener más de 2 decimales", e.getMessage());
        assertEquals(List.of("realizarDeposito(00100001,10.999,cromero,chicho)"), cliente.llamadas);
    }

    // ------------------------------------------------------------------ retiro

    @Test
    public void retirarEnviaSoloLaCuentaElImporteYLasCredencialesSinClaveDeCuenta() {
        RespuestaRetiroDto respuesta = servicio.retirar("00100001", "50");

        assertSame(cliente.retiro, respuesta);
        assertEquals(List.of("realizarRetiro(00100001,50,cromero,chicho)"), cliente.llamadas);
    }

    @Test
    public void unRetiroConSaldoInsuficienteLanzaElMensajeDelServidor() {
        cliente.retiro = error(new RespuestaRetiroDto(), "CTA-004", "Saldo insuficiente");

        ExcepcionServicio e = assertThrows(ExcepcionServicio.class, () -> servicio.retirar("00100001", "99999999"));

        assertEquals("CTA-004", e.getCodigo());
        assertEquals("Saldo insuficiente", e.getMessage());
    }

    @Test
    public void elImporteDelRetiroConComaSeEnviaConPunto() {
        servicio.retirar("00100001", "50,25");

        assertEquals(List.of("realizarRetiro(00100001,50.25,cromero,chicho)"), cliente.llamadas);
    }

    // ------------------------------------------------------------------ transferencia

    @Test
    public void transferirEnviaLasDosCuentasEnOrdenElImporteYLasCredenciales() {
        RespuestaTransferenciaDto respuesta = servicio.transferir("00200001", "00200002", "200");

        assertSame(cliente.transferencia, respuesta);
        assertEquals(List.of("realizarTransferencia(00200001,00200002,200,cromero,chicho)"), cliente.llamadas);
    }

    @Test
    public void transferirDevuelveElResultadoDeAmbasCuentas() {
        RespuestaTransferenciaDto respuesta = servicio.transferir("00200001", "00200002", "200");

        assertEquals("6800.00", respuesta.getSaldoNuevoOrigen());
        assertEquals("7000.00", respuesta.getSaldoNuevoDestino());
        assertEquals("16", respuesta.getNumeroMovimientoOrigen());
        assertEquals("4", respuesta.getNumeroMovimientoDestino());
    }

    @Test
    public void unErrorDeLaTransferenciaLanzaElMensajeDelServidor() {
        cliente.transferencia = error(new RespuestaTransferenciaDto(), "CTA-006",
                "Las cuentas deben ser de la misma moneda");

        ExcepcionServicio e = assertThrows(ExcepcionServicio.class,
                () -> servicio.transferir("00200001", "00200003", "100"));

        assertEquals("CTA-006", e.getCodigo());
        assertEquals("Las cuentas deben ser de la misma moneda", e.getMessage());
    }

    @Test
    public void elImporteDeLaTransferenciaConComaSeEnviaConPunto() {
        servicio.transferir("00200001", "00200002", "200,5");

        assertEquals(List.of("realizarTransferencia(00200001,00200002,200.5,cromero,chicho)"), cliente.llamadas);
    }

    // ------------------------------------------------------------------ comunes

    @Test
    public void unaRespuestaNulaEsIlegibleEnLasTresOperaciones() {
        cliente.deposito = null;
        cliente.retiro = null;
        cliente.transferencia = null;

        assertTrue(assertThrows(ExcepcionServicio.class, () -> servicio.depositar("00100001", "1")).respuestaIlegible());
        assertTrue(assertThrows(ExcepcionServicio.class, () -> servicio.retirar("00100001", "1")).respuestaIlegible());
        assertTrue(assertThrows(ExcepcionServicio.class, () -> servicio.transferir("00200001", "00200002", "1"))
                .respuestaIlegible());
    }

    @Test
    public void unFalloDeRedSePropagaComoRed() {
        cliente.fallo = new ExcepcionServicio(ExcepcionServicio.RED, ExcepcionServicio.MENSAJE_RED);

        ExcepcionServicio e = assertThrows(ExcepcionServicio.class, () -> servicio.depositar("00100001", "1"));

        assertTrue(e.servidorNoDisponible());
        assertEquals(ExcepcionServicio.MENSAJE_RED, e.getMessage());
    }

    @Test
    public void sinSesionNoSeLlamaAlServidorEnNingunaOperacion() {
        sesion.limpiar();

        assertThrows(IllegalStateException.class, () -> servicio.depositar("00100001", "1"));
        assertThrows(IllegalStateException.class, () -> servicio.retirar("00100001", "1"));
        assertThrows(IllegalStateException.class, () -> servicio.transferir("00200001", "00200002", "1"));
        assertTrue(cliente.llamadas.isEmpty());
    }

    @Test
    public void lasCredencialesSeTomanDeLaSesionEnCadaLlamada() {
        servicio.depositar("00100001", "1");
        sesion.iniciar("lcastro", "flaca", "0002", "Lidia", "Castro", "Vargas");
        servicio.depositar("00100001", "2");

        assertEquals(List.of("realizarDeposito(00100001,1,cromero,chicho)",
                "realizarDeposito(00100001,2,lcastro,flaca)"), cliente.llamadas);
        assertFalse(cliente.llamadas.get(1).contains("cromero"));
    }
}
