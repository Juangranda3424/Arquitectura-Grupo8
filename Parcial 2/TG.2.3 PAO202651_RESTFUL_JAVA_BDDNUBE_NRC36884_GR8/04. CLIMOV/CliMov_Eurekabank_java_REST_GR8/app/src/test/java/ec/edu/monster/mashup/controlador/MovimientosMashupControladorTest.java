package ec.edu.monster.mashup.controlador;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import ec.edu.monster.controlador.ControladorBase;
import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.mashup.ClienteMashupFalso;
import ec.edu.monster.mashup.modelo.AccesoMashup;
import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.MovimientoDetalle;
import ec.edu.monster.mashup.modelo.ResultadoOperacion;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.modelo.TipoMovimiento;
import ec.edu.monster.mashup.servicios.BancaMashupServicio;
import ec.edu.monster.mashup.vista.TextosMashup;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/** Movimientos del Mashup: cuenta elegida, historial, depósitos y retiros, errores y sesión no válida. */
public class MovimientosMashupControladorTest {

    @Rule
    public InstantTaskExecutorRule reglaLiveData = new InstantTaskExecutorRule();

    private final SesionMashup sesion = new SesionMashup();
    private BigDecimal saldo = new BigDecimal("1000.00");
    private final List<MovimientoDetalle> historial = new ArrayList<>();
    private ExcepcionServicio errorEnOperacion;
    private ExcepcionServicio errorEnCuentas;
    private ClienteMashupFalso cliente;
    private MovimientosMashupControlador controlador;

    @Before
    public void preparar() {
        sesion.iniciar("monster", "monster9", "Usuario Monster", "CLIENTE");
        historial.add(new MovimientoDetalle("2026-12-01T10:00:00", TipoMovimiento.DEPOSITO, new BigDecimal("1000.00"),
                "Depósito inicial", new BigDecimal("1000.00")));
        cliente = new ClienteMashupFalso() {
            @Override
            public List<CuentaResumen> cuentas(AccesoMashup acceso) {
                registrar("cuentas", acceso);
                if (errorEnCuentas != null) {
                    throw errorEnCuentas;
                }
                List<CuentaResumen> cuentas = new ArrayList<>();
                cuentas.add(new CuentaResumen(7L, "22000011111", "AHORROS", saldo, "USD", "ACTIVA"));
                cuentas.add(new CuentaResumen(8L, "22000022222", "CORRIENTE", new BigDecimal("50.00"), "USD", "INACTIVA"));
                return cuentas;
            }

            @Override
            public List<MovimientoDetalle> movimientos(AccesoMashup acceso, String idCuenta) {
                registrar("movimientos(" + idCuenta + ")", acceso);
                return new ArrayList<>(historial);
            }

            @Override
            public ResultadoOperacion depositar(AccesoMashup acceso, String idCuenta, String valor) {
                registrar("depositar(" + idCuenta + "," + valor + ")", acceso);
                if (errorEnOperacion != null) {
                    throw errorEnOperacion;
                }
                BigDecimal anterior = saldo;
                saldo = saldo.add(new BigDecimal(valor));
                historial.add(0, new MovimientoDetalle("2026-12-01T11:00:00", TipoMovimiento.DEPOSITO,
                        new BigDecimal(valor), "Depósito bancario", saldo));
                return new ResultadoOperacion(TipoMovimiento.DEPOSITO, new BigDecimal(valor), anterior, saldo,
                        "22000011111", "USD");
            }

            @Override
            public ResultadoOperacion retirar(AccesoMashup acceso, String idCuenta, String valor) {
                registrar("retirar(" + idCuenta + "," + valor + ")", acceso);
                if (errorEnOperacion != null) {
                    throw errorEnOperacion;
                }
                BigDecimal anterior = saldo;
                saldo = saldo.subtract(new BigDecimal(valor));
                return new ResultadoOperacion(TipoMovimiento.RETIRO, new BigDecimal(valor), anterior, saldo,
                        "22000011111", "USD");
            }
        };
        controlador = new MovimientosMashupControlador(new BancaMashupServicio(cliente, sesion), sesion, Runnable::run);
    }

    private DatosMovimientosMashup datos() {
        return controlador.getEstado().getValue().datos.valor;
    }

    private ControladorBase.Estado<DatosMashup<DatosMovimientosMashup>> estado() {
        return controlador.getEstado().getValue();
    }

    @Test
    public void alAbrirSinCuentaMuestraLaPrimeraConSuSaldoEHistorial() {
        controlador.abrir(null);

        assertFalse(estado().error);
        assertTrue(datos().cargado);
        assertEquals(2, datos().cuentas.size());
        assertEquals(Long.valueOf(7), datos().seleccionada.getId());
        assertEquals(1, datos().movimientos.size());
        assertNull(datos().resultado);
        assertEquals("movimientos(7)", cliente.llamadas.get(1));
        // las credenciales de la sesión viajan en cada llamada
        assertEquals("monster", cliente.ultimoAcceso.getUsuario());
        assertEquals("monster9", cliente.ultimoAcceso.getClave());
    }

    @Test
    public void alAbrirConUnaCuentaPedidaMuestraEsa() {
        controlador.abrir("8");

        assertEquals(Long.valueOf(8), datos().seleccionada.getId());
        assertFalse(datos().seleccionada.isActiva());
    }

    @Test
    public void unaCuentaPedidaQueNoExisteMuestraElErrorConLasCuentas() {
        controlador.abrir("99");

        assertTrue(estado().error);
        assertEquals(TextosMashup.CUENTA_NO_EXISTE, estado().mensaje);
        assertNull(datos().seleccionada);
        assertEquals(2, datos().cuentas.size());
    }

    @Test
    public void abrirDeNuevoAlRotarLaPantallaNoRepiteLaConsulta() {
        controlador.abrir(null);
        int llamadas = cliente.llamadas.size();

        controlador.abrir(null);

        assertEquals(llamadas, cliente.llamadas.size());
    }

    @Test
    public void consultarOtraCuentaCambiaLaSeleccion() {
        controlador.abrir(null);

        controlador.consultar("8");

        assertEquals(Long.valueOf(8), datos().seleccionada.getId());
        assertEquals("movimientos(8)", cliente.llamadas.get(cliente.llamadas.size() - 1));
    }

    @Test
    public void unDepositoActualizaSaldoHistorialYDejaLaTarjeta() {
        controlador.abrir(null);

        controlador.registrar(true, "50.25");

        assertFalse(estado().error);
        assertNull(estado().mensaje);
        assertTrue(cliente.llamadas.contains("depositar(7,50.25)"));
        assertEquals("1,050.25", datos().seleccionada.getSaldoTexto());
        assertEquals(2, datos().movimientos.size());
        assertEquals("Depósito registrado", datos().resultado.getTitulo());
        assertEquals("+USD 50.25", datos().resultado.getMontoTexto());
    }

    @Test
    public void unRetiroUsaLaOperacionDeRetiro() {
        controlador.abrir(null);

        controlador.registrar(false, "10");

        assertTrue(cliente.llamadas.contains("retirar(7,10)"));
        assertEquals("Retiro registrado", datos().resultado.getTitulo());
        assertTrue(datos().resultado.isSalida());
    }

    @Test
    public void unErrorDelServidorSeMuestraConsevaLaConsultaYDescartaLaTarjetaAnterior() {
        controlador.abrir(null);
        controlador.registrar(true, "5");
        assertTrue(datos().resultado != null);
        errorEnOperacion = new ExcepcionServicio("MSH-002", "Saldo insuficiente");

        controlador.registrar(false, "999999");

        assertTrue(estado().error);
        assertEquals("Saldo insuficiente", estado().mensaje);
        assertNull("la tarjeta vieja no debe confundirse con el intento fallido", datos().resultado);
        assertEquals(Long.valueOf(7), datos().seleccionada.getId());
        assertTrue(datos().cargado);
    }

    @Test
    public void sinCuentaSeleccionadaNoSeLlamaAlServidor() {
        // el cliente no tiene cuentas
        cliente = new ClienteMashupFalso() {
            @Override
            public List<CuentaResumen> cuentas(AccesoMashup acceso) {
                return new ArrayList<>();
            }
        };
        controlador = new MovimientosMashupControlador(new BancaMashupServicio(cliente, sesion), sesion, Runnable::run);
        controlador.abrir(null);
        assertTrue(datos().cuentas.isEmpty());

        controlador.registrar(true, "10");

        assertTrue(estado().error);
        assertEquals(TextosMashup.CUENTA_NO_EXISTE, estado().mensaje);
    }

    @Test
    public void auth001DuranteUnaOperacionCierraLaSesionYPideVolverAlAcceso() {
        controlador.abrir(null);
        errorEnOperacion = new ExcepcionServicio("AUTH-001", "Usuario o contraseña incorrectos");

        controlador.registrar(true, "5");

        assertTrue(estado().datos.sesionNoValida);
        assertEquals("Su sesión ya no es válida, inicie sesión nuevamente", estado().mensaje);
        assertFalse(sesion.estaActiva());
        assertFalse(controlador.haySesion());
    }

    @Test
    public void sinRespuestaDelServidorSeMuestraElMensajeDeRedYSeConservaLaPantalla() {
        controlador.abrir(null);
        errorEnOperacion = new ExcepcionServicio(ExcepcionServicio.RED, ExcepcionServicio.MENSAJE_RED);

        controlador.registrar(true, "5");

        assertEquals(ExcepcionServicio.MENSAJE_RED, estado().mensaje);
        assertFalse(estado().datos.sesionNoValida);
        assertTrue(sesion.estaActiva());
    }

    @Test
    public void unErrorAlCargarMuestraElMensajeYNoMarcaLaPantallaComoCargada() {
        errorEnCuentas = new ExcepcionServicio(ExcepcionServicio.RED, ExcepcionServicio.MENSAJE_RED);

        controlador.abrir(null);

        assertTrue(estado().error);
        assertFalse(datos().cargado);
        // al volver a intentarlo, con el servidor de vuelta, carga
        errorEnCuentas = null;
        controlador.abrir(null);
        assertTrue(datos().cargado);
    }
}
