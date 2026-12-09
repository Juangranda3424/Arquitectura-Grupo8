package ec.edu.monster.servicios;

import ec.edu.monster.db.AccesoDB;
import ec.edu.monster.db.EmpleadoRepositorio;
import ec.edu.monster.excepciones.CodigoError;
import ec.edu.monster.excepciones.ExcepcionMonster;
import ec.edu.monster.modelo.Empleado;
import jakarta.inject.Inject;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Valida las credenciales de los empleados. El servidor no guarda sesión: cada operación
 * vuelve a autenticar al empleado que la ejecuta.
 */
public class AutenticacionServicio {

    private final AccesoDB accesoDB;
    private final EmpleadoRepositorio empleadoRepositorio;

    @Inject
    public AutenticacionServicio(AccesoDB accesoDB, EmpleadoRepositorio empleadoRepositorio) {
        this.accesoDB = accesoDB;
        this.empleadoRepositorio = empleadoRepositorio;
    }

    /**
     * Operación de login: abre su propia conexión.
     */
    public Empleado login(String usuario, String clave) throws SQLException {
        try (Connection conexion = accesoDB.obtenerConexion()) {
            return autenticar(conexion, usuario, clave);
        }
    }

    /**
     * Autentica con una conexión ya abierta (la que usa la operación que lo invoca).
     *
     * @throws ExcepcionMonster AUTH-001 si el usuario o la clave no coinciden
     */
    public Empleado autenticar(Connection conexion, String usuario, String clave)
            throws SQLException {
        return empleadoRepositorio.buscarPorCredenciales(conexion, usuario, clave)
                .orElseThrow(() -> new ExcepcionMonster(CodigoError.AUTH_001));
    }
}
