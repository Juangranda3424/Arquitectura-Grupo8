package ec.edu.monster.servicios;

import static ec.edu.monster.servicios.ClientesFalsos.error;
import static ec.edu.monster.servicios.ClientesFalsos.movimiento;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.dto.RespuestaMovimientosDto;
import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.ClientesFalsos.ReporteFalso;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MovimientoServicioTest {

    private ReporteFalso cliente;
    private Sesion sesion;
    private MovimientoServicio servicio;

    @BeforeEach
    void preparar() {
        cliente = new ReporteFalso();
        sesion = new Sesion();
        sesion.iniciar("cromero", "chicho", "0001", "Carlos Alberto", "Romero", "Castillo");
        servicio = new MovimientoServicio(cliente, sesion);
    }

    @Test
    void consultarEnviaLaCuentaYLasCredencialesDeLaSesion() {
        servicio.consultar("00200001");

        assertEquals(List.of("obtenerMovimientos(00200001,cromero,chicho)"), cliente.llamadas);
    }

    @Test
    void consultarRecortaLosEspaciosDeLaCuenta() {
        servicio.consultar("  00200001 ");

        assertEquals(List.of("obtenerMovimientos(00200001,cromero,chicho)"), cliente.llamadas);
    }

    @Test
    void losMovimientosLlegaranEnElOrdenDelServidorSinReordenarlos() {
        cliente.respuesta.getMovimientos().add(movimiento("16", "2026-10-26", "Transferencia salida", "SALIDA", "200.00", "00200002"));
        cliente.respuesta.getMovimientos().add(movimiento("15", "2022-03-15", "Deposito", "INGRESO", "1000.00", null));

        RespuestaMovimientosDto respuesta = servicio.consultar("00200001");

        assertEquals(2, respuesta.getMovimientos().size());
        assertEquals("16", respuesta.getMovimientos().get(0).getNumeroMovimiento());
        assertEquals("00200002", respuesta.getMovimientos().get(0).getCuentaReferencia());
        assertEquals("15", respuesta.getMovimientos().get(1).getNumeroMovimiento());
        assertNull(respuesta.getMovimientos().get(1).getCuentaReferencia());
    }

    @Test
    void unaCuentaSinMovimientosDevuelveUnaListaVaciaYNoUnError() {
        RespuestaMovimientosDto respuesta = servicio.consultar("00200001");

        assertTrue(respuesta.esOk());
        assertTrue(respuesta.getMovimientos().isEmpty());
    }

    @Test
    void unaCuentaInexistenteLanzaElMensajeDelServidor() {
        cliente.respuesta = error(new RespuestaMovimientosDto(), "CTA-001", "La cuenta no existe");

        ExcepcionServicio e = assertThrows(ExcepcionServicio.class, () -> servicio.consultar("99999999"));

        assertEquals("CTA-001", e.getCodigo());
        assertEquals("La cuenta no existe", e.getMessage());
    }

    @Test
    void unaRespuestaNulaEsIlegible() {
        cliente.respuesta = null;

        ExcepcionServicio e = assertThrows(ExcepcionServicio.class, () -> servicio.consultar("00200001"));

        assertTrue(e.respuestaIlegible());
    }

    @Test
    void unFalloDeRedSePropagaComoRed() {
        cliente.fallo = new ExcepcionServicio(ExcepcionServicio.RED, ExcepcionServicio.MENSAJE_RED);

        ExcepcionServicio e = assertThrows(ExcepcionServicio.class, () -> servicio.consultar("00200001"));

        assertTrue(e.servidorNoDisponible());
    }

    @Test
    void sinSesionNoSeLlamaAlServidor() {
        sesion.limpiar();

        assertThrows(IllegalStateException.class, () -> servicio.consultar("00200001"));
        assertTrue(cliente.llamadas.isEmpty());
    }
}
