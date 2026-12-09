package ec.edu.monster.mashup.repository;

import ec.edu.monster.mashup.config.JpaUtil;
import ec.edu.monster.mashup.model.Cliente;
import jakarta.persistence.EntityManager;
import java.util.Optional;

public class ClienteRepository {

    public Optional<Cliente> buscarPorId(Long idCliente) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return Optional.ofNullable(em.find(Cliente.class, idCliente));
        }
    }
}
