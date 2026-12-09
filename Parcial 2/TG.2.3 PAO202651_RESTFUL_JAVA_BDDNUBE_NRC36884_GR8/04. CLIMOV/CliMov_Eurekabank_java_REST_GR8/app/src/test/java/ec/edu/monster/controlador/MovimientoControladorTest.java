package ec.edu.monster.controlador;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import ec.edu.monster.dto.MovimientoDetalleDto;
import ec.edu.monster.dto.RespuestaLoginDto;
import ec.edu.monster.dto.RespuestaMovimientosDto;
import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.servicios.MovimientoServicio;
import ec.edu.monster.vista.Textos;
import ec.edu.monster.api.ReporteCliente;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/** Sin emulador ni servidor: cliente doble, ejecutor sincrónico y servicios reales. */
public class MovimientoControladorTest {

    @Rule
    public InstantTaskExecutorRule reglaLiveData = new InstantTaskExecutorRule();

    private final Sesion sesion = new Sesion();
    private final List<String> llamadas = new ArrayList<>();
    private RespuestaMovimientosDto respuesta;
    private MovimientoControlador controlador;

    @Before
    public void preparar() {
        sesion.iniciar("cromero", "chicho", "0001", "Carlos Alberto", "Romero", "Castillo");
        ReporteCliente cliente = (cuenta, usuario, clave) -> {
            llamadas.add(cuenta + "," + usuario + "," + clave);
            return respuesta;
        };
        AutenticacionServicio autenticacion = new AutenticacionServicio((usuario, clave) -> new RespuestaLoginDto(), sesion);
        controlador = new MovimientoControlador(new MovimientoServicio(cliente, sesion), autenticacion, sesion, Runnable::run);
    }

    private static RespuestaMovimientosDto ok(MovimientoDetalleDto... movimientos) {
        RespuestaMovimientosDto r = new RespuestaMovimientosDto();
        r.setEstado("OK");
        r.setCodigo("200");
        r.setMensaje("Operación exitosa");
        for (MovimientoDetalleDto m : movimientos) {
            r.getMovimientos().add(m);
        }
        return r;
    }

    private static MovimientoDetalleDto movimiento(String numero, String referencia) {
        MovimientoDetalleDto m = new MovimientoDetalleDto();
        m.setCodigoCuenta("00100001");
        m.setNumeroMovimiento(numero);
        m.setFecha("2026-10-26");
        m.setTipoMovimiento("Deposito");
        m.setAccion("INGRESO");
        m.setImporte("400.00");
        m.setEmpleadoNombre("Romero Carlos Alberto");
        m.setCuentaReferencia(referencia);
        return m;
    }

    private ControladorBase.Estado<DatosMovimientos> estado() {
        return controlador.getEstado().getValue();
    }

    @Test
    public void unCodigoVacioMuestraElMensajeDeValidacionYNoLlamaAlServidor() {
        controlador.consultar("   ");

        assertTrue(llamadas.isEmpty());
        assertTrue(estado().error);
        assertEquals("El campo código de cuenta es obligatorio", estado().mensaje);
    }

    @Test
    public void laConsultaUsaLaCuentaRecortadaYLasCredencialesDeLaSesion() {
        respuesta = ok(movimiento("16", null));

        controlador.consultar(" 00100001 ");

        assertEquals("00100001,cromero,chicho", llamadas.get(0));
        assertEquals("00100001", estado().datos.cuenta);
    }

    @Test
    public void losMovimientosSePublicanEnElOrdenDelServidorYLaCuentaDeReferenciaEsOpcional() {
        respuesta = ok(movimiento("16", null), movimiento("15", "00200002"));

        controlador.consultar("00100001");

        assertFalse(estado().ocupado);
        assertFalse(estado().error);
        assertNull(estado().mensaje);
        assertEquals(2, estado().datos.filas.size());
        assertEquals("16", estado().datos.filas.get(0).numero);
        assertNull(estado().datos.filas.get(0).cuentaReferencia);
        assertEquals("15", estado().datos.filas.get(1).numero);
        assertEquals("00200002", estado().datos.filas.get(1).cuentaReferencia);
        assertEquals("INGRESO", estado().datos.filas.get(0).accion);
        assertEquals("2026-10-26", estado().datos.filas.get(0).fecha);
    }

    @Test
    public void unaCuentaSinMovimientosMuestraElAvisoYNoEsUnError() {
        respuesta = ok();

        controlador.consultar("00100001");

        assertFalse(estado().error);
        assertEquals("La cuenta no tiene movimientos.", estado().mensaje);
        assertTrue(estado().datos.filas.isEmpty());
    }

    @Test
    public void unErrorDelServidorMuestraSoloSuMensaje() {
        respuesta = new RespuestaMovimientosDto();
        respuesta.setEstado("ERROR");
        respuesta.setCodigo("CTA-001");
        respuesta.setMensaje("La cuenta no existe");

        controlador.consultar("99999999");

        assertTrue(estado().error);
        assertEquals("La cuenta no existe", estado().mensaje);
        assertTrue(estado().datos.filas.isEmpty());
    }

    @Test
    public void unErrorDespuesDeUnaConsultaCorrectaConservaLosDatosAnteriores() {
        respuesta = ok(movimiento("16", null));
        controlador.consultar("00100001");

        ReporteCliente caido = (cuenta, usuario, clave) -> {
            throw new ExcepcionServicio(ExcepcionServicio.RED, ExcepcionServicio.MENSAJE_RED);
        };
        MovimientoControlador otro = new MovimientoControlador(new MovimientoServicio(caido, sesion),
                new AutenticacionServicio((usuario, clave) -> new RespuestaLoginDto(), sesion), sesion, Runnable::run);
        otro.consultar("00100001");

        assertEquals("Servidor no disponible, intente más tarde", otro.getEstado().getValue().mensaje);
        assertEquals(1, estado().datos.filas.size());
    }

    @Test
    public void unAuth001EnLaConsultaBorraLaSesionYPideVolverAlLogin() {
        respuesta = new RespuestaMovimientosDto();
        respuesta.setEstado("ERROR");
        respuesta.setCodigo("AUTH-001");
        respuesta.setMensaje("Usuario o clave incorrectos");

        controlador.consultar("00100001");

        assertTrue(estado().datos.sesionNoValida);
        assertEquals(Textos.SESION_NO_VALIDA, estado().mensaje);
        assertFalse(sesion.estaActiva());
        assertFalse(controlador.haySesion());
    }
}
