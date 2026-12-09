package ec.edu.monster.mashup.repository;

import ec.edu.monster.mashup.config.JpaUtil;
import ec.edu.monster.mashup.model.CodigoQR;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class CodigoQRRepository {

    private static final String VIGENTES =
            "SELECT q FROM CodigoQR q JOIN FETCH q.establecimiento e "
            + "WHERE q.estado = 'ACTIVO' AND (q.fechaExpiracion IS NULL OR q.fechaExpiracion > :ahora)";

    /** Códigos activos y sin expirar, del más antiguo al más reciente. */
    public List<CodigoQR> listarVigentes(LocalDateTime ahora) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(VIGENTES + " ORDER BY q.idQR", CodigoQR.class)
                    .setParameter("ahora", ahora)
                    .getResultList();
        }
    }

    public Optional<CodigoQR> buscarVigentePorComercio(EntityManager em, Long idComercio, LocalDateTime ahora) {
        return em.createQuery(VIGENTES + " AND e.idEstablecimiento = :comercio ORDER BY q.idQR DESC",
                        CodigoQR.class)
                .setParameter("ahora", ahora)
                .setParameter("comercio", idComercio)
                .setMaxResults(1)
                .getResultStream()
                .findFirst();
    }

    public Optional<CodigoQR> buscarVigentePorId(Long idQR, LocalDateTime ahora) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(VIGENTES + " AND q.idQR = :id", CodigoQR.class)
                    .setParameter("ahora", ahora)
                    .setParameter("id", idQR)
                    .getResultStream()
                    .findFirst();
        }
    }

    /**
     * Código en cualquier estado, con su comercio. A propósito NO carga la cuenta
     * receptora: debe leerse por primera vez ya bloqueada, o su saldo quedaría viejo.
     */
    public Optional<CodigoQR> buscarPorToken(EntityManager em, String token) {
        return em.createQuery(
                        "SELECT q FROM CodigoQR q JOIN FETCH q.establecimiento WHERE q.token = :token",
                        CodigoQR.class)
                .setParameter("token", token)
                .getResultStream()
                .findFirst();
    }

    public void guardar(EntityManager em, CodigoQR codigo) {
        em.persist(codigo);
    }
}
