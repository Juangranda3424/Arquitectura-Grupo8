package ec.edu.monster.servicios;

import static ec.edu.monster.servicios.ClientesFalsos.error;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.dto.RespuestaLoginDto;
import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.ClientesFalsos.AutenticacionFalsa;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AutenticacionServicioTest {

    private AutenticacionFalsa cliente;
    private Sesion sesion;
    private AutenticacionServicio servicio;

    @BeforeEach
    void preparar() {
        cliente = new AutenticacionFalsa();
        sesion = new Sesion();
        servicio = new AutenticacionServicio(cliente, sesion);
    }

    @Test
    void unLoginCorrectoIniciaLaSesionConUsuarioClaveYDatosDelEmpleado() {
        RespuestaLoginDto respuesta = servicio.iniciarSesion("cromero", "chicho");

        assertSame(cliente.respuesta, respuesta);
        assertTrue(sesion.estaActiva());
        assertEquals("cromero", sesion.getUsuario());
        assertEquals("chicho", sesion.getClave());
        assertEquals("0001", sesion.getCodigoEmpleado());
        assertEquals("Carlos Alberto", sesion.getNombre());
        assertEquals("Romero", sesion.getPaterno());
        assertEquals("Castillo", sesion.getMaterno());
    }

    @Test
    void elLoginRecortaElUsuarioYLaClaveAntesDeEnviarlos() {
        servicio.iniciarSesion("  cromero ", " chicho  ");

        assertEquals(List.of("login(cromero,chicho)"), cliente.llamadas);
        assertEquals("cromero", sesion.getUsuario());
        assertEquals("chicho", sesion.getClave());
    }

    @Test
    void unValorNuloSeEnviaComoVacioSinFallar() {
        cliente.respuesta = error(new RespuestaLoginDto(), "DATA-001", "El campo usuario es obligatorio");

        assertThrows(ExcepcionServicio.class, () -> servicio.iniciarSesion(null, null));

        assertEquals(List.of("login(,)"), cliente.llamadas);
    }

    @Test
    void credencialesInvalidasLanzanElCodigoYElMensajeDelServidorYNoIniciaSesion() {
        cliente.respuesta = error(new RespuestaLoginDto(), "AUTH-001", "Usuario o clave incorrectos");

        ExcepcionServicio e = assertThrows(ExcepcionServicio.class,
                () -> servicio.iniciarSesion("cromero", "mal"));

        assertEquals("AUTH-001", e.getCodigo());
        assertEquals("Usuario o clave incorrectos", e.getMessage());
        assertFalse(sesion.estaActiva());
        assertNull(sesion.getClave());
    }

    @Test
    void unaRespuestaNulaEsIlegibleYNoIniciaSesion() {
        cliente.respuesta = null;

        ExcepcionServicio e = assertThrows(ExcepcionServicio.class,
                () -> servicio.iniciarSesion("cromero", "chicho"));

        assertEquals(ExcepcionServicio.SRV_000, e.getCodigo());
        assertTrue(e.respuestaIlegible());
        assertFalse(sesion.estaActiva());
    }

    @Test
    void unFalloDeRedSePropagaTalCualYNoIniciaSesion() {
        cliente.fallo = new ExcepcionServicio(ExcepcionServicio.RED, ExcepcionServicio.MENSAJE_RED);

        ExcepcionServicio e = assertThrows(ExcepcionServicio.class,
                () -> servicio.iniciarSesion("cromero", "chicho"));

        assertTrue(e.servidorNoDisponible());
        assertEquals(ExcepcionServicio.MENSAJE_RED, e.getMessage());
        assertFalse(sesion.estaActiva());
    }

    @Test
    void cerrarSesionBorraTodosLosDatos() {
        servicio.iniciarSesion("cromero", "chicho");

        servicio.cerrarSesion();

        assertFalse(sesion.estaActiva());
        assertNull(sesion.getUsuario());
        assertNull(sesion.getClave());
        assertNull(sesion.getCodigoEmpleado());
        assertNull(sesion.getNombre());
    }

    @Test
    void unLoginFallidoNoBorraLaSesionYaIniciada() {
        servicio.iniciarSesion("cromero", "chicho");
        cliente.respuesta = error(new RespuestaLoginDto(), "AUTH-001", "Usuario o clave incorrectos");

        assertThrows(ExcepcionServicio.class, () -> servicio.iniciarSesion("otro", "mal"));

        assertEquals("cromero", sesion.getUsuario());
    }
}
