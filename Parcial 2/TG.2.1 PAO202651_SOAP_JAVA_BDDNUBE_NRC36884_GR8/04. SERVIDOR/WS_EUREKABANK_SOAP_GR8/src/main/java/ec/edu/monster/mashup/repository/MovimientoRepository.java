package ec.edu.monster.mashup.repository;

import ec.edu.monster.mashup.config.JpaUtil;
import ec.edu.monster.mashup.model.Movimiento;
import jakarta.persistence.EntityManager;
import java.util.List;

public class MovimientoRepository {

    public List<Movimiento> listarPorCuenta(Long idCuenta) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                            "SELECT m FROM Movimiento m WHERE m.cuenta.idCuenta = :id "
                            + "ORDER BY m.fecha DESC, m.idMovimiento DESC",
                            Movimiento.class)
                    .setParameter("id", idCuenta)
                    .getResultList();
        }
    }

    public void guardar(EntityManager em, Movimiento movimiento) {
        em.persist(movimiento);
    }
}
