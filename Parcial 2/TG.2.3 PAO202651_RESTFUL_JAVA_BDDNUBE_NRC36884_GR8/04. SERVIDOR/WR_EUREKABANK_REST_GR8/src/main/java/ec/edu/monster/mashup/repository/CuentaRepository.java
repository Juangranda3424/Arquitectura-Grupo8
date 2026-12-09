package ec.edu.monster.mashup.repository;

import ec.edu.monster.mashup.config.JpaUtil;
import ec.edu.monster.mashup.model.Cuenta;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public class CuentaRepository {

    public List<Cuenta> listarPorCliente(Long idCliente) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                            "SELECT c FROM Cuenta c WHERE c.cliente.idCliente = :id ORDER BY c.idCuenta",
                            Cuenta.class)
                    .setParameter("id", idCliente)
                    .getResultList();
        }
    }

    /** Lee la cuenta bloqueando la fila hasta el fin de la transacción. */
    public Optional<Cuenta> buscarParaActualizar(EntityManager em, Long idCuenta) {
        return Optional.ofNullable(em.find(Cuenta.class, idCuenta, LockModeType.PESSIMISTIC_WRITE));
    }
}
