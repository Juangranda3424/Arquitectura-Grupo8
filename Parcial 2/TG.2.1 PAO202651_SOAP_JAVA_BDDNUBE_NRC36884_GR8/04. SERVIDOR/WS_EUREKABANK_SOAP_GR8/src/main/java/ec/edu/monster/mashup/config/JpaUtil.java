package ec.edu.monster.mashup.config;

import ec.edu.monster.config.ConfiguracionBD;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.Map;

/**
 * Punto único de acceso a la persistencia del Mashup (JPA/Hibernate).
 *
 * <p>La conexión sale de {@link ConfiguracionBD} (archivo {@code .env}), la misma que usa la capa JDBC del SOA.
 * La sesión MySQL se fija en {@code America/Guayaquil} para que {@code LocalDateTime} y
 * {@code CURRENT_TIMESTAMP} coincidan.
 */
public final class JpaUtil {

    private static EntityManagerFactory fabrica;

    private JpaUtil() {
    }

    public static EntityManager getEntityManager() {
        return getFabrica().createEntityManager();
    }

    /** Se crea al primer uso: si la base está apagada, se reintenta después. */
    private static synchronized EntityManagerFactory getFabrica() {
        if (fabrica == null || !fabrica.isOpen()) {
            fabrica = Persistence.createEntityManagerFactory("EurekaBankPU", Map.of(
                    "jakarta.persistence.jdbc.url", ConfiguracionBD.conParametros(ConfiguracionBD.url(),
                            "connectionTimeZone=America/Guayaquil", "forceConnectionTimeZoneToSession=true"),
                    "jakarta.persistence.jdbc.user", ConfiguracionBD.usuario(),
                    "jakarta.persistence.jdbc.password", ConfiguracionBD.clave(),
                    // Comprueba que las entidades coincidan con las tablas mash_*; no modifica el esquema
                    "hibernate.hbm2ddl.auto", "validate"));
        }
        return fabrica;
    }

    public static synchronized void close() {
        if (fabrica != null && fabrica.isOpen()) {
            fabrica.close();
        }
        fabrica = null;
    }
}
