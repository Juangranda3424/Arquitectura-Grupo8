package ec.edu.monster.mashup.service;

import ec.edu.monster.mashup.model.Usuario;
import ec.edu.monster.mashup.model.UsuarioSesion;
import ec.edu.monster.mashup.repository.UsuarioRepository;
import java.util.Locale;
import org.mindrot.jbcrypt.BCrypt;

public class AutenticacionService {

    static final String CREDENCIALES_INVALIDAS = "Usuario o contraseña incorrectos";
    static final String DEMASIADOS_INTENTOS =
            "Demasiados intentos fallidos. Espere unos minutos e inténtelo de nuevo";
    static final String CAMPOS_VACIOS = "Ingrese el usuario y la contraseña";

    /** Se compara cuando el usuario no existe, para que la respuesta tarde lo mismo. */
    private static final String HASH_SENUELO = BCrypt.hashpw("sin-usuario", BCrypt.gensalt(12));

    private final UsuarioRepository usuarios;
    private final ControlIntentos intentos;

    public AutenticacionService(UsuarioRepository usuarios, ControlIntentos intentos) {
        this.usuarios = usuarios;
        this.intentos = intentos;
    }

    /**
     * @param origen dirección desde la que se intenta entrar
     * @throws ExcepcionNegocio si faltan datos, no coinciden o hay bloqueo
     */
    public UsuarioSesion autenticar(String username, String password, String origen) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.VALIDACION, CAMPOS_VACIOS);
        }
        String nombre = username.trim();
        // Longitudes máximas: columna username y límite de BCrypt
        if (nombre.length() > 50 || password.length() > 72) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.AUTENTICACION, CREDENCIALES_INVALIDAS);
        }
        String clave = nombre.toLowerCase(Locale.ROOT) + "|" + origen;
        if (intentos.estaBloqueado(clave)) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.BLOQUEO, DEMASIADOS_INTENTOS);
        }

        Usuario usuario = usuarios.buscarPorUsername(nombre).orElse(null);
        boolean coincide = BCrypt.checkpw(password,
                usuario == null ? HASH_SENUELO : usuario.getPasswordHash());

        if (usuario == null || !coincide || !usuario.isActivo()) {
            intentos.registrarFallo(clave);
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.AUTENTICACION, CREDENCIALES_INVALIDAS);
        }
        intentos.limpiar(clave);
        return new UsuarioSesion(usuario.getCliente().getIdCliente(),
                usuario.getCliente().getNombreCompleto(), usuario.getRol());
    }
}
