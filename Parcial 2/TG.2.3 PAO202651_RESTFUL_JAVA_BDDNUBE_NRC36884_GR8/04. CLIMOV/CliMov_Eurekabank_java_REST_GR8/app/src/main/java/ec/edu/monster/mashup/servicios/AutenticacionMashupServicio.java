package ec.edu.monster.mashup.servicios;

import ec.edu.monster.mashup.api.ClienteMashup;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.modelo.UsuarioMashup;

/**
 * Inicio y cierre de sesión del usuario del Mashup. El servidor no emite token: valida el usuario y la clave en cada
 * operación, por eso, si el login es correcto, la sesión conserva ambos para reenviarlos.
 */
public class AutenticacionMashupServicio extends ServicioMashup {

    private final ClienteMashup cliente;

    public AutenticacionMashupServicio(ClienteMashup cliente, SesionMashup sesion) {
        super(sesion);
        this.cliente = cliente;
    }

    /**
     * Autentica al usuario. Si es correcto, inicia la sesión con sus datos y los devuelve.
     *
     * @throws ec.edu.monster.excepciones.ExcepcionServicio con el código y el mensaje del servidor si las credenciales
     *         no son válidas o hay demasiados intentos, {@code RED} si no hay respuesta o {@code SRV-000} si es ilegible
     */
    public UsuarioMashup iniciarSesion(String usuario, String clave) {
        String usuarioLimpio = texto(usuario);
        UsuarioMashup datos = cliente.login(usuarioLimpio, clave);
        sesion.iniciar(usuarioLimpio, clave, datos.getNombre(), datos.getRol());
        return datos;
    }

    public void cerrarSesion() {
        sesion.limpiar();
    }
}
