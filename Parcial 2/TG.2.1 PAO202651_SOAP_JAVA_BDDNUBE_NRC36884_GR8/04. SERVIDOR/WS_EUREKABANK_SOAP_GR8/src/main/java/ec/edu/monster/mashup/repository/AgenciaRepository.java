package ec.edu.monster.mashup.repository;

import ec.edu.monster.mashup.config.JpaUtil;
import ec.edu.monster.mashup.model.Agencia;
import jakarta.persistence.EntityManager;
import java.util.List;

public class AgenciaRepository {

    public List<Agencia> listarActivas() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                            "SELECT a FROM Agencia a WHERE a.estado = 'ACTIVA' ORDER BY a.nombre",
                            Agencia.class)
                    .getResultList();
        }
    }
}
