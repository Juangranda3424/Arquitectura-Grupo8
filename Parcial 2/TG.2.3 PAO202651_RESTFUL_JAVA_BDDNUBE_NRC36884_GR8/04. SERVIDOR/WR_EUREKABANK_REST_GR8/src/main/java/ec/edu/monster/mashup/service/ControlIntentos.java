package ec.edu.monster.mashup.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Frena la fuerza bruta: tras varios fallos seguidos bloquea la clave
 * (usuario y origen) durante un tiempo. Se guarda en memoria.
 */
public class ControlIntentos {

    static final int MAXIMO_FALLOS = 5;
    static final Duration BLOQUEO = Duration.ofMinutes(5);

    private record Registro(int fallos, Instant ultimo) {
    }

    private final Map<String, Registro> registros = new ConcurrentHashMap<>();
    private final Clock reloj;

    public ControlIntentos(Clock reloj) {
        this.reloj = reloj;
    }

    public boolean estaBloqueado(String clave) {
        Registro registro = registros.get(clave);
        return registro != null && !vencido(registro) && registro.fallos() >= MAXIMO_FALLOS;
    }

    public void registrarFallo(String clave) {
        registros.values().removeIf(this::vencido);
        registros.merge(clave, new Registro(1, reloj.instant()),
                (anterior, nuevo) -> new Registro(anterior.fallos() + 1, nuevo.ultimo()));
    }

    public void limpiar(String clave) {
        registros.remove(clave);
    }

    private boolean vencido(Registro registro) {
        return !reloj.instant().isBefore(registro.ultimo().plus(BLOQUEO));
    }
}
