package ec.edu.monster.mashup.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.function.Function;
import java.util.function.Supplier;

/** Patrón único de transacción: abrir, ejecutar, confirmar o revertir y cerrar. */
public class Transaccional {

    private final Supplier<EntityManager> proveedor;

    public Transaccional() {
        this(JpaUtil::getEntityManager);
    }

    public Transaccional(Supplier<EntityManager> proveedor) {
        this.proveedor = proveedor;
    }

    public <T> T ejecutar(Function<EntityManager, T> operacion) {
        EntityManager em = proveedor.get();
        try {
            EntityTransaction transaccion = em.getTransaction();
            transaccion.begin();
            try {
                T resultado = operacion.apply(em);
                transaccion.commit();
                return resultado;
            } catch (RuntimeException e) {
                revertir(transaccion, e);
                throw e;
            }
        } finally {
            em.close();
        }
    }

    /** Si la reversión falla, se conserva la excepción original. */
    private void revertir(EntityTransaction transaccion, RuntimeException causa) {
        try {
            if (transaccion.isActive()) {
                transaccion.rollback();
            }
        } catch (RuntimeException e) {
            causa.addSuppressed(e);
        }
    }
}
