package ec.edu.monster.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import ec.edu.monster.dto.Resultado;
import ec.edu.monster.modelo.Empleado;
import ec.edu.monster.api.contrato.RespuestaLogin;
import org.junit.jupiter.api.Test;

class AutenticacionMapeadorTest {

    @Test
    void unLoginExitosoCopiaLaEnvolturaYLosDatosDelEmpleado() {
        Empleado empleado = new Empleado("0001", "Romero", "Castillo", "Carlos Alberto",
                "Trujillo", "Calle 1", "cromero");

        RespuestaLogin respuesta = AutenticacionMapeador.aRespuestaLogin(Resultado.exito(empleado));

        assertEquals("OK", respuesta.getEstado());
        assertEquals("200", respuesta.getCodigo());
        assertEquals(Resultado.MENSAJE_EXITO, respuesta.getMensaje());
        assertEquals("0001", respuesta.getCodigoEmpleado());
        assertEquals("Romero", respuesta.getPaterno());
        assertEquals("Castillo", respuesta.getMaterno());
        assertEquals("Carlos Alberto", respuesta.getNombre());
        assertEquals("Trujillo", respuesta.getCiudad());
        assertEquals("Calle 1", respuesta.getDireccion());
        assertEquals("cromero", respuesta.getUsuario());
    }

    @Test
    void unErrorCopiaSoloLaEnvolturaYDejaLosCamposPropiosSinValor() {
        RespuestaLogin respuesta = AutenticacionMapeador.aRespuestaLogin(
                Resultado.error("AUTH-001", "Usuario o clave incorrectos"));

        assertEquals("ERROR", respuesta.getEstado());
        assertEquals("AUTH-001", respuesta.getCodigo());
        assertEquals("Usuario o clave incorrectos", respuesta.getMensaje());
        assertNull(respuesta.getCodigoEmpleado());
        assertNull(respuesta.getUsuario());
    }
}
