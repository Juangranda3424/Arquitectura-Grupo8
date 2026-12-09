package ec.edu.monster.mashup.repository;

import ec.edu.monster.mashup.config.JpaUtil;
import ec.edu.monster.mashup.model.Pago;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

public class PagoRepository {

    private static final String CON_DETALLE =
            "SELECT p FROM Pago p JOIN FETCH p.cliente JOIN FETCH p.establecimiento "
            + "JOIN FETCH p.cuentaOrigen WHERE p.cliente.idCliente = :cliente";

    public Optional<Pago> buscarPorClave(EntityManager em, String clave) {
        return em.createQuery("SELECT p FROM Pago p WHERE p.claveIdempotencia = :clave", Pago.class)
                .setParameter("clave", clave)
                .getResultStream()
                .findFirst();
    }

    public void guardar(EntityManager em, Pago pago) {
        em.persist(pago);
    }

    /** Solo devuelve el pago si pertenece al cliente. */
    public Optional<Pago> buscarPorReferencia(Long idCliente, String referencia) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(CON_DETALLE + " AND p.referencia = :referencia", Pago.class)
                    .setParameter("cliente", idCliente)
                    .setParameter("referencia", referencia)
                    .getResultStream()
                    .findFirst();
        }
    }

    public List<Pago> listarPorCliente(Long idCliente) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(CON_DETALLE + " ORDER BY p.fechaPago DESC, p.idPago DESC", Pago.class)
                    .setParameter("cliente", idCliente)
                    .getResultList();
        }
    }
}
