package ec.edu.monster.mashup.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TransaccionalTest {

    private final EntityManager em = mock(EntityManager.class);
    private final EntityTransaction transaccion = mock(EntityTransaction.class);
    private final Transaccional transaccional = new Transaccional(() -> em);

    @BeforeEach
    void preparar() {
        when(em.getTransaction()).thenReturn(transaccion);
        when(transaccion.isActive()).thenReturn(true);
    }

    @Test
    void confirmaYCierraCuandoTodoTerminaBien() {
        assertEquals("ok", transaccional.ejecutar(e -> "ok"));

        var orden = inOrder(transaccion, em);
        orden.verify(transaccion).begin();
        orden.verify(transaccion).commit();
        orden.verify(em).close();
        verify(transaccion, never()).rollback();
    }

    @Test
    void revierteYCierraSiLaOperacionFalla() {
        assertThrows(IllegalStateException.class, () -> transaccional.ejecutar(e -> {
            throw new IllegalStateException("fallo");
        }));

        verify(transaccion).rollback();
        verify(transaccion, never()).commit();
        verify(em).close();
    }
}
