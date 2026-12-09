package ec.edu.monster.vista;

import java.util.ArrayList;
import java.util.List;

/**
 * Marca de EurekaBank en la consola: monograma "E" de vectores en un recuadro con degradado indigo→violeta,
 * identidad del Grupo 8 y el tema en uso. Sustituye al arte ASCII de la portada anterior (identidad compartida S8).
 */
public final class Marca {

    private Marca() {
    }

    /** Portada (about): monograma, marca, subtítulo, integrantes, cliente y ayuda del tema. */
    public static void portada() {
        List<Consola.Celda> lineas = new ArrayList<>();
        List<String> monograma = monograma();
        for (int i = 0; i < monograma.size(); i++) {
            lineas.add(Consola.Celda.con(monograma.get(i),
                    Consola.codigo(i == 1 ? Tema.Rol.ACENTO : Tema.Rol.PRIMARIO)));
        }
        lineas.add(Consola.Celda.de(""));
        lineas.add(Consola.Celda.con(Textos.MARCA, Consola.codigoNegrita(Tema.Rol.PRIMARIO)));
        lineas.add(Consola.Celda.con(Textos.SUBTITULO, Consola.codigo(Tema.Rol.ACENTO)));
        lineas.add(Consola.Celda.con(Textos.INTEGRANTES, Consola.codigo(Tema.Rol.TEXTO)));
        lineas.add(Consola.Celda.con(Textos.CLIENTE, Consola.codigo(Tema.Rol.APAGADO)));
        lineas.add(Consola.Celda.de(""));
        lineas.add(Consola.Celda.con(temaActual(), Consola.codigo(Tema.Rol.APAGADO)));
        lineas.add(Consola.Celda.con(Textos.AYUDA_COLOR, Consola.codigo(Tema.Rol.APAGADO)));
        Consola.panel("", lineas);
    }

    /** Tarjeta del empleado en sesión que encabeza el menú principal. */
    public static void sesion(String empleado) {
        Consola.panel(Textos.SESION_ACTIVA, List.of(
                Consola.Celda.con(empleado, Consola.codigoNegrita(Tema.Rol.TEXTO)),
                Consola.Celda.con(Textos.MARCA + " · " + temaActual(), Consola.codigo(Tema.Rol.APAGADO))));
    }

    /** Tema en uso tal como lo ve el usuario: {@code Tema: oscuro}. */
    public static String temaActual() {
        return Textos.TEMA + ": " + Consola.tema().nombre();
    }

    /** Monograma "E" dentro de una tarjeta cuadrada; en texto plano se dibuja con ASCII. */
    private static List<String> monograma() {
        if (!Consola.unicode()) {
            return List.of("+------+", "|  E   |", "+------+");
        }
        return List.of("▟▀▀▀▀▀▀▙", "█   E  █", "▙▄▄▄▄▄▄▟");
    }
}
