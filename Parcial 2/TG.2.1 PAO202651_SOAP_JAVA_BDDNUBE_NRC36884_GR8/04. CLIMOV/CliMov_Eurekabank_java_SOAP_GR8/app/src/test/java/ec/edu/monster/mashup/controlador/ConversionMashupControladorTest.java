package ec.edu.monster.mashup.controlador;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.mashup.ClienteMashupFalso;
import ec.edu.monster.mashup.modelo.AccesoMashup;
import ec.edu.monster.mashup.modelo.Conversion;
import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.servicios.BancaMashupServicio;
import ec.edu.monster.mashup.vista.TextosMashup;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/** Conversión monetaria: saldo de una cuenta o importe, fallo del servicio externo y sesión no válida. */
public class ConversionMashupControladorTest {

    @Rule
    public InstantTaskExecutorRule reglaLiveData = new InstantTaskExecutorRule();

    private final SesionMashup sesion = new SesionMashup();
    private ExcepcionServicio errorEnConversion;
    private ClienteMashupFalso cliente;
    private ConversionMashupControlador controlador;

    @Before
    public void preparar() {
        sesion.iniciar("monster", "monster9", "Usuario Monster", "CLIENTE");
        cliente = new ClienteMashupFalso() {
            @Override
            public List<CuentaResumen> cuentas(AccesoMashup acceso) {
                registrar("cuentas", acceso);
                List<CuentaResumen> cuentas = new ArrayList<>();
                cuentas.add(new CuentaResumen(7L, "22000011111", "AHORROS", new BigDecimal("1000.00"), "USD", "ACTIVA"));
                return cuentas;
            }

            @Override
            public Conversion convertirCuenta(AccesoMashup acceso, String idCuenta, String destino) {
                registrar("convertirCuenta(" + idCuenta + "," + destino + ")", acceso);
                if (errorEnConversion != null) {
                    throw errorEnConversion;
                }
                return new Conversion(new BigDecimal("1000.00"), "USD", destino, new BigDecimal("0.92"), "2026-12-01",
                        new BigDecimal("920.00"));
            }

            @Override
            public Conversion convertirImporte(AccesoMashup acceso, String importe, String origen, String destino) {
                registrar("convertirImporte(" + importe + "," + origen + "," + destino + ")", acceso);
                if (errorEnConversion != null) {
                    throw errorEnConversion;
                }
                return new Conversion(new BigDecimal(importe), origen, destino, BigDecimal.ONE, null,
                        new BigDecimal(importe).setScale(2));
            }
        };
        controlador = new ConversionMashupControlador(new BancaMashupServicio(cliente, sesion), sesion, Runnable::run);
    }

    private DatosConversionMashup datos() {
        return controlador.getEstado().getValue().datos.valor;
    }

    @Test
    public void alAbrirCargaLasCuentasYNoRepiteAlRotar() {
        controlador.abrir();
        controlador.abrir();

        assertTrue(datos().cargado);
        assertEquals(1, datos().cuentas.size());
        assertEquals(1, cliente.llamadas.size());
        assertNull(datos().conversion);
    }

    @Test
    public void convertirElSaldoDeUnaCuentaMuestraLaCuentaYElResultado() {
        controlador.abrir();

        controlador.convertirCuenta("7", "eur");

        assertFalse(controlador.getEstado().getValue().error);
        assertEquals("convertirCuenta(7,EUR)", cliente.llamadas.get(1));
        assertEquals("22000011111", datos().seleccionada.getNumero());
        assertEquals("EUR 920.00", datos().conversion.getResultadoTexto());
        assertEquals("01/12/2026", datos().conversion.getFechaTexto());
    }

    @Test
    public void siFallaElServicioDeTasasSeMuestraElSaldoIgualQueEnElWeb() {
        controlador.abrir();
        errorEnConversion = new ExcepcionServicio("MSH-004",
                "El servicio de tasas de cambio no está disponible. Inténtelo más tarde");

        controlador.convertirCuenta("7", "EUR");

        assertTrue(controlador.getEstado().getValue().error);
        assertEquals("El servicio de tasas de cambio no está disponible. Inténtelo más tarde",
                controlador.getEstado().getValue().mensaje);
        assertEquals("22000011111", datos().seleccionada.getNumero());
        assertNull(datos().conversion);
    }

    @Test
    public void unaCuentaQueNoEstaEntreLasCargadasNoSeConsultaAlServidor() {
        controlador.abrir();

        controlador.convertirCuenta("99", "EUR");

        assertEquals(TextosMashup.CUENTA_NO_EXISTE, controlador.getEstado().getValue().mensaje);
        assertEquals(1, cliente.llamadas.size());
    }

    @Test
    public void convertirUnImporteMuestraElResultadoSinCuenta() {
        controlador.abrir();

        controlador.convertirImporte(" 100 ", "usd", "usd");

        assertEquals("convertirImporte(100,USD,USD)", cliente.llamadas.get(1));
        assertNull(datos().seleccionada);
        assertEquals("USD 100.00", datos().conversion.getResultadoTexto());
        assertNull("misma moneda: sin fecha de tasa", datos().conversion.getFechaTexto());
    }

    @Test
    public void unErrorAlConvertirUnImporteDescartaElResultadoAnterior() {
        controlador.abrir();
        controlador.convertirImporte("100", "USD", "EUR");
        assertTrue(datos().conversion != null);
        errorEnConversion = new ExcepcionServicio("DATA-001",
                "Ingrese un valor numérico con máximo 2 decimales, usando punto decimal");

        controlador.convertirImporte("abc", "USD", "EUR");

        assertTrue(controlador.getEstado().getValue().error);
        assertNull(datos().conversion);
        assertEquals(1, datos().cuentas.size());
    }

    @Test
    public void auth001AlConvertirPideVolverAlAccesoAunConSaldoDeCuenta() {
        controlador.abrir();
        errorEnConversion = new ExcepcionServicio("AUTH-001", "x");

        controlador.convertirCuenta("7", "EUR");

        assertTrue(controlador.getEstado().getValue().datos.sesionNoValida);
        assertFalse(sesion.estaActiva());
    }

    @Test
    public void lasMonedasSonLasDelWeb() {
        assertEquals(11, ConversionMashupControlador.MONEDAS.size());
        assertTrue(ConversionMashupControlador.MONEDAS.contains("USD"));
        assertTrue(ConversionMashupControlador.MONEDAS.contains("EUR"));
        assertEquals("USD", ConversionMashupControlador.MONEDAS.get(0));
    }
}
