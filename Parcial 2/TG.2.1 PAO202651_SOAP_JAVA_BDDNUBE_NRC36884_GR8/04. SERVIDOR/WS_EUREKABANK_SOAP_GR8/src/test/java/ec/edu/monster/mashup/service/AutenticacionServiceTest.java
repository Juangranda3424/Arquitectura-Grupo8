package ec.edu.monster.mashup.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ec.edu.monster.mashup.model.Cliente;
import ec.edu.monster.mashup.model.Usuario;
import ec.edu.monster.mashup.model.UsuarioSesion;
import ec.edu.monster.mashup.repository.UsuarioRepository;
import java.time.Clock;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mindrot.jbcrypt.BCrypt;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AutenticacionServiceTest {

    private static final String CLAVE = "Cliente123*";
    private static final String HASH = BCrypt.hashpw(CLAVE, BCrypt.gensalt(4));

    @Mock
    private UsuarioRepository repositorio;

    private AutenticacionService servicio;

    @BeforeEach
    void preparar() {
        servicio = new AutenticacionService(repositorio, new ControlIntentos(Clock.systemUTC()));
    }

    private Usuario usuario(boolean activo) {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(1L);
        cliente.setNombre("Juan");
        cliente.setApellido("Pérez");
        Usuario usuario = new Usuario();
        usuario.setCliente(cliente);
        usuario.setUsername("jperez");
        usuario.setPasswordHash(HASH);
        usuario.setRol("CLIENTE");
        usuario.setActivo(activo);
        return usuario;
    }

    private String error(String username, String password) {
        return assertThrows(ExcepcionNegocio.class,
                () -> servicio.autenticar(username, password, "127.0.0.1")).getMessage();
    }

    @Test
    void credencialesCorrectasDevuelvenLosDatosDeSesion() {
        when(repositorio.buscarPorUsername("jperez")).thenReturn(Optional.of(usuario(true)));

        UsuarioSesion sesion = servicio.autenticar(" jperez ", CLAVE, "127.0.0.1");

        assertEquals(new UsuarioSesion(1L, "Juan Pérez", "CLIENTE"), sesion);
    }

    @Test
    void claveErroneaUsuarioInexistenteEInactivoDanElMismoMensaje() {
        when(repositorio.buscarPorUsername("jperez")).thenReturn(Optional.of(usuario(true)));
        assertEquals(AutenticacionService.CREDENCIALES_INVALIDAS, error("jperez", "otra"));

        when(repositorio.buscarPorUsername("nadie")).thenReturn(Optional.empty());
        assertEquals(AutenticacionService.CREDENCIALES_INVALIDAS, error("nadie", CLAVE));

        when(repositorio.buscarPorUsername("inactivo")).thenReturn(Optional.of(usuario(false)));
        assertEquals(AutenticacionService.CREDENCIALES_INVALIDAS, error("inactivo", CLAVE));
    }

    @Test
    void camposVaciosNoConsultanLaBase() {
        assertEquals(AutenticacionService.CAMPOS_VACIOS, error("  ", CLAVE));
        assertEquals(AutenticacionService.CAMPOS_VACIOS, error("jperez", ""));
        verify(repositorio, never()).buscarPorUsername(any());
    }

    @Test
    void trasCincoFallosSeBloqueaAunConLaClaveCorrecta() {
        when(repositorio.buscarPorUsername("jperez")).thenReturn(Optional.of(usuario(true)));
        for (int i = 0; i < ControlIntentos.MAXIMO_FALLOS; i++) {
            error("jperez", "otra");
        }

        assertEquals(AutenticacionService.DEMASIADOS_INTENTOS, error("jperez", CLAVE));
    }
}
