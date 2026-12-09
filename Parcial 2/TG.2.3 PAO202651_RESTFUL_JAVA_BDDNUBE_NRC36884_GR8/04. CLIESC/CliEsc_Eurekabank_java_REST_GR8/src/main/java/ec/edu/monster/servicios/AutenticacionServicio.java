package ec.edu.monster.servicios;

import ec.edu.monster.dto.RespuestaLoginDto;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.api.AutenticacionCliente;

/**
 * Inicio y cierre de sesión del empleado. El servidor no emite token: valida el usuario y la clave en cada operación,
 * por eso, si el login es correcto, la sesión conserva ambos para reenviarlos.
 */
public class AutenticacionServicio extends ServicioConSesion {

    private final AutenticacionCliente cliente;

    public AutenticacionServicio(AutenticacionCliente cliente, Sesion sesion) {
        super(sesion);
        this.cliente = cliente;
    }

    /**
     * Autentica al empleado. Si es correcto, inicia la sesión con sus datos y devuelve la respuesta.
     *
     * @throws ec.edu.monster.excepciones.ExcepcionServicio con el código y el mensaje del servidor si las
     *         credenciales no son válidas, {@code RED} si no hay respuesta o {@code SRV-000} si es ilegible
     */
    public RespuestaLoginDto iniciarSesion(String usuario, String clave) {
        String usuarioLimpio = texto(usuario);
        String claveLimpia = texto(clave);

        RespuestaLoginDto respuesta = verificar(cliente.login(usuarioLimpio, claveLimpia));

        sesion.iniciar(usuarioLimpio, claveLimpia, respuesta.getCodigoEmpleado(), respuesta.getNombre(),
                respuesta.getPaterno(), respuesta.getMaterno());
        return respuesta;
    }

    public void cerrarSesion() {
        sesion.limpiar();
    }
}
