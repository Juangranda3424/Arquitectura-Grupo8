package ec.edu.monster.mashup.repository;

import ec.edu.monster.mashup.config.JpaUtil;
import ec.edu.monster.mashup.model.Usuario;
import jakarta.persistence.EntityManager;
import java.util.Optional;

public class UsuarioRepository {

    /** Devuelve el usuario con su cliente ya cargado. */
    public Optional<Usuario> buscarPorUsername(String username) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                            "SELECT u FROM Usuario u JOIN FETCH u.cliente WHERE u.username = :username",
                            Usuario.class)
                    .setParameter("username", username)
                    .getResultStream()
                    .findFirst();
        }
    }
}
