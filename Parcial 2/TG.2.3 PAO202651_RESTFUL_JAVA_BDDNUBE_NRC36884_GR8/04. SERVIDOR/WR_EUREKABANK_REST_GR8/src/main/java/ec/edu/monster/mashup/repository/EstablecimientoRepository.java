package ec.edu.monster.mashup.repository;

import ec.edu.monster.mashup.config.JpaUtil;
import ec.edu.monster.mashup.model.Cliente;
import ec.edu.monster.mashup.model.Cuenta;
import ec.edu.monster.mashup.model.Establecimiento;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

public class EstablecimientoRepository {

    public List<Establecimiento> listar() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                            "SELECT e FROM Establecimiento e JOIN FETCH e.cuentaReceptora ORDER BY e.nombre",
                            Establecimiento.class)
                    .getResultList();
        }
    }

    public Optional<Establecimiento> buscarPorId(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(Establecimiento.class, id));
    }

    /** El RUC se usa también como identificación del titular. */
    public boolean existeRuc(EntityManager em, String ruc) {
        return contar(em, "SELECT COUNT(c) FROM Cliente c WHERE c.identificacion = :valor", ruc) > 0
                || contar(em, "SELECT COUNT(e) FROM Establecimiento e WHERE e.ruc = :valor", ruc) > 0;
    }

    public boolean existeCorreo(EntityManager em, String correo) {
        return contar(em, "SELECT COUNT(c) FROM Cliente c WHERE c.correo = :valor", correo) > 0;
    }

    public boolean existeNumeroCuenta(EntityManager em, String numero) {
        return contar(em, "SELECT COUNT(c) FROM Cuenta c WHERE c.numeroCuenta = :valor", numero) > 0;
    }

    /** Guarda el titular, su cuenta receptora y el comercio. */
    public void guardar(EntityManager em, Cliente titular, Cuenta cuenta, Establecimiento comercio) {
        em.persist(titular);
        em.persist(cuenta);
        em.persist(comercio);
    }

    private long contar(EntityManager em, String jpql, String valor) {
        return em.createQuery(jpql, Long.class).setParameter("valor", valor).getSingleResult();
    }
}
