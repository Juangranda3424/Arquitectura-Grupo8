package ec.edu.monster.mashup.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class ControlIntentosTest {

    @Test
    void elBloqueoVenceYSePuedeLimpiar() {
        Instant inicio = Instant.parse("2026-12-01T10:00:00Z");
        Clock reloj = mock(Clock.class);
        when(reloj.instant()).thenReturn(inicio);
        ControlIntentos control = new ControlIntentos(reloj);

        for (int i = 1; i < ControlIntentos.MAXIMO_FALLOS; i++) {
            control.registrarFallo("a");
        }
        assertFalse(control.estaBloqueado("a"));
        control.registrarFallo("a");
        assertTrue(control.estaBloqueado("a"));
        assertFalse(control.estaBloqueado("b"));

        when(reloj.instant()).thenReturn(inicio.plus(ControlIntentos.BLOQUEO));
        assertFalse(control.estaBloqueado("a"));

        when(reloj.instant()).thenReturn(inicio);
        control.limpiar("a");
        assertFalse(control.estaBloqueado("a"));
    }
}
