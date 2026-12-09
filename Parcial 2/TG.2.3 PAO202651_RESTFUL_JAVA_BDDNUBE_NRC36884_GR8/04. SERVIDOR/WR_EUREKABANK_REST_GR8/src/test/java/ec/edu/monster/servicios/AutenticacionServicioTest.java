package ec.edu.monster.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ec.edu.monster.db.AccesoDB;
import ec.edu.monster.db.EmpleadoRepositorio;
import ec.edu.monster.excepciones.CodigoError;
import ec.edu.monster.excepciones.ExcepcionMonster;
import ec.edu.monster.modelo.Empleado;
import java.sql.Connection;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AutenticacionServicioTest {

    private static final Empleado EMPLEADO = new Empleado("0001", "Romero", "Castillo",
            "Carlos Alberto", "Trujillo", "Calle 1", "cromero");

    @Mock
    private AccesoDB accesoDB;
    @Mock
    private Connection conexion;
    @Mock
    private EmpleadoRepositorio empleadoRepositorio;

    private AutenticacionServicio servicio;

    @BeforeEach
    void preparar() {
        servicio = new AutenticacionServicio(accesoDB, empleadoRepositorio);
    }

    @Test
    void loginConCredencialesValidasDevuelveElEmpleadoYCierraLaConexion() throws Exception {
        when(accesoDB.obtenerConexion()).thenReturn(conexion);
        when(empleadoRepositorio.buscarPorCredenciales(conexion, "cromero", "chicho"))
                .thenReturn(Optional.of(EMPLEADO));

        Empleado empleado = servicio.login("cromero", "chicho");

        assertEquals(EMPLEADO, empleado);
        verify(conexion).close();
    }

    @Test
    void loginConCredencialesInvalidasLanzaAuth001YCierraLaConexion() throws Exception {
        when(accesoDB.obtenerConexion()).thenReturn(conexion);
        when(empleadoRepositorio.buscarPorCredenciales(conexion, "cromero", "mal"))
                .thenReturn(Optional.empty());

        ExcepcionMonster e = assertThrows(ExcepcionMonster.class, () -> servicio.login("cromero", "mal"));

        assertEquals(CodigoError.AUTH_001, e.getError());
        verify(conexion).close();
    }

    @Test
    void autenticarUsaLaConexionRecibidaSinAbrirOtra() throws Exception {
        when(empleadoRepositorio.buscarPorCredenciales(conexion, "cromero", "chicho"))
                .thenReturn(Optional.of(EMPLEADO));

        Empleado empleado = servicio.autenticar(conexion, "cromero", "chicho");

        assertEquals(EMPLEADO, empleado);
        verifyNoInteractions(accesoDB);
    }

    @Test
    void autenticarConCredencialesInvalidasLanzaAuth001() throws Exception {
        when(empleadoRepositorio.buscarPorCredenciales(conexion, "x", "y")).thenReturn(Optional.empty());

        ExcepcionMonster e = assertThrows(ExcepcionMonster.class,
                () -> servicio.autenticar(conexion, "x", "y"));

        assertEquals(CodigoError.AUTH_001, e.getError());
    }
}
