package ec.edu.monster.db;

import ec.edu.monster.config.ConfiguracionBD;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Entrega conexiones abiertas a la base de datos eurekabank.
 * La URL, el usuario y la contraseña salen del archivo {@code .env} (ver {@link ConfiguracionBD}), que es
 * el mismo que usa la capa JPA del Mashup. Cada operación pide su propia conexión y quien la pide la cierra.
 */
@ApplicationScoped
public class AccesoDB {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    /**
     * Abre una conexión nueva. Es un método de instancia para poder sustituirlo en las pruebas.
     */
    public Connection obtenerConexion() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver JDBC de MySQL", e);
        }
        // Parámetros propios de la capa SOA: zona horaria UTC y tiempo máximo de conexión
        String url = ConfiguracionBD.conParametros(ConfiguracionBD.url(),
                "serverTimezone=UTC", "connectTimeout=10000");
        return DriverManager.getConnection(url, ConfiguracionBD.usuario(), ConfiguracionBD.clave());
    }
}
