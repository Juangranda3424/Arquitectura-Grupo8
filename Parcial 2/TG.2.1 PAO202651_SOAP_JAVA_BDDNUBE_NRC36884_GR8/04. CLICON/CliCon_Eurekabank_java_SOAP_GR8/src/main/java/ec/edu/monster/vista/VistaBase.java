package ec.edu.monster.vista;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

/**
 * Única capa que lee el teclado y escribe en la consola. Dibuja la interfaz de EurekaBank (identidad S8) a través de
 * {@link Consola} y {@link Marca}; las subclases solo piden datos y deciden qué mostrar.
 *
 * @author: Frederick Tipán
 */
public abstract class VistaBase {

    private static final Scanner TECLADO = new Scanner(System.in, StandardCharsets.UTF_8);

    /**
     * Pide un dato y lo devuelve recortado. Si la entrada se cierra (Ctrl+Z / Ctrl+D o {@code stdin} agotado) lanza
     * {@link java.util.NoSuchElementException}: el bucle principal la trata como fin del programa en lugar de girar
     * indefinidamente en un menú.
     */
    public String pedir(String etiqueta) {
        System.out.print(Consola.prompt(etiqueta));
        return TECLADO.nextLine().trim();
    }

    /** Muestra una lista numerada y devuelve el indice elegido (0 basado), o -1 si cancela. */
    protected int elegir(String titulo, List<String> opciones) {
        return elegir(titulo, opciones, Textos.CANCELAR);
    }

    /**
     * Igual que {@link #elegir(String, List)}, pero la opción «0» lleva el texto indicado (p. ej. «Salir» o
     * «Cerrar sesión»). Devuelve el indice elegido (0 basado) o -1 si elige «0». Un título vacío usa «Opciones».
     */
    protected int elegir(String titulo, List<String> opciones, String textoCero) {
        return elegir(titulo, List.of(), opciones, textoCero);
    }

    /** Igual que {@link #elegir(String, List, String)} con una cabecera de presentación dentro del recuadro. */
    protected int elegir(String titulo, List<Consola.Celda> cabecera, List<String> opciones, String textoCero) {
        Consola.menu(titulo == null || titulo.isBlank() ? Textos.OPCIONES : titulo, cabecera, opciones, textoCero);
        while (true) {
            String entrada = pedir(Textos.OPCION);
            try {
                int n = Integer.parseInt(entrada);
                if (n == 0) {
                    return -1;
                }
                if (n >= 1 && n <= opciones.size()) {
                    return n - 1;
                }
            } catch (NumberFormatException ignorada) {
                // se vuelve a pedir
            }
            mostrarError(Textos.OPCION_INVALIDA);
        }
    }

    /** Detiene la pantalla hasta que el usuario pulse Enter. */
    public void pausar() {
        System.out.print(Consola.pausa(Textos.PULSE_ENTER));
        TECLADO.nextLine();
    }

    /** Recuadro con el título de la pantalla. */
    public void mostrarTitulo(String titulo) {
        Consola.titulo(titulo);
    }

    /** Portada con el monograma y la identidad del Grupo 8. */
    public void mostrarPortada() {
        Marca.portada();
    }

    public void mostrar(String mensaje) {
        Consola.linea(mensaje);
    }

    /** Mensaje de confirmación en verde. */
    public void mostrarExito(String mensaje) {
        Consola.exito(mensaje);
    }

    public void mostrarError(String mensaje) {
        Consola.error(mensaje);
    }
}
