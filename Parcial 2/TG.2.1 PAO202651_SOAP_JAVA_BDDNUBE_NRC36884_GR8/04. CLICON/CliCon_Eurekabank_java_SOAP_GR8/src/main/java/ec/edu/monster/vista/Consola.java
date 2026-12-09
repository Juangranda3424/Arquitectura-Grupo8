package ec.edu.monster.vista;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Dibujo de la interfaz de consola de EurekaBank (identidad compartida S8): recuadros con título, paneles, menús
 * numerados, tablas alineadas, fichas de resultado y mensajes de color, sobre la paleta indigo/violeta del
 * {@link Tema} en uso.
 *
 * <p>Los colores y los recuadros Unicode se apagan solos cuando la terminal no los admite: con {@code NO_COLOR}
 * definida (cualquier valor) o sin consola interactiva ({@code System.console() == null}, por ejemplo al ejecutar
 * desde el IDE o al redirigir la salida) la interfaz se dibuja en texto plano ASCII. {@code EUREKA_COLOR=1} fuerza
 * los colores cuando se sabe que la terminal los soporta.</p>
 *
 * <p>Las cajas se miden con {@link #limite()}, que respeta {@code COLUMNS} para que la tabla de movimientos no se
 * parta en terminales angostas: las columnas más anchas se recortan con puntos suspensivos.</p>
 */
public final class Consola {

    /** Una fila o celda ya preparada: su texto fija el ancho y el color con el que se pinta. */
    public record Celda(String texto, String codigo) {

        /** Texto con el color de contenido del tema. */
        public static Celda de(String texto) {
            return new Celda(texto, null);
        }

        /** Texto pintado con un código ANSI de {@link #codigo(Tema.Rol)}. */
        public static Celda con(String texto, String codigo) {
            return new Celda(texto, codigo);
        }
    }

    private static final String ESC = "\u001B[";
    private static final String RESET = ESC + "0m";
    private static final boolean COLOR = detectarColor();

    private static Tema tema = Tema.inicial();

    private Consola() {
    }

    /** La terminal admite secuencias ANSI (colores, recuadros y símbolos). */
    public static boolean color() {
        return COLOR;
    }

    /** Los signos de recuadro Unicode solo se usan cuando la salida es ANSI (terminal moderna en UTF-8). */
    public static boolean unicode() {
        return COLOR;
    }

    public static Tema tema() {
        return tema;
    }

    /** Cambia al otro tema y lo recuerda para la próxima ejecución. */
    public static void cambiarTema() {
        tema = tema.opuesto();
        tema.guardar();
    }

    /** Código ANSI del papel pedido, o cadena vacía si la terminal no admite color. */
    public static String codigo(Tema.Rol rol) {
        return COLOR ? tema.codigo(rol) : "";
    }

    /** Igual que {@link #codigo(Tema.Rol)} pero en negrita (títulos y encabezados de tabla). */
    public static String codigoNegrita(Tema.Rol rol) {
        return COLOR ? "1;" + tema.codigo(rol) : "";
    }

    public static String pintar(String texto, String codigo) {
        if (!COLOR || codigo == null || codigo.isBlank() || texto == null || texto.isEmpty()) {
            return texto == null ? "" : texto;
        }
        return ESC + codigo + "m" + texto + RESET;
    }

    /** Símbolo Unicode cuando la terminal lo admite; el alterno de texto plano en caso contrario. */
    public static String simbolo(String unicode, String alterno) {
        return unicode() ? unicode : alterno;
    }

    /** Ancho útil para recuadros y tablas: el de la terminal ({@code COLUMNS}) dentro de límites razonables. */
    public static int limite() {
        int columnas = 100;
        String valor = System.getenv("COLUMNS");
        if (valor != null && !valor.isBlank()) {
            try {
                columnas = Integer.parseInt(valor.strip());
            } catch (NumberFormatException ignorada) {
                // se usa el ancho por omisión
            }
        }
        return Math.max(40, Math.min(120, columnas - 2));
    }

    /** Recorta con puntos suspensivos o rellena con espacios hasta el ancho exacto. */
    public static String ajustar(String entrada, int ancho) {
        return ajustar(entrada, ancho, false);
    }

    /** Igual que {@link #ajustar(String, int)} pero alineando a la derecha (importes). */
    public static String ajustar(String entrada, int ancho, boolean derecha) {
        String valor = texto(entrada);
        if (ancho <= 0) {
            return "";
        }
        if (valor.length() > ancho) {
            String puntos = unicode() ? "…" : "...";
            if (ancho <= puntos.length()) {
                return valor.substring(0, ancho);
            }
            valor = valor.substring(0, ancho - puntos.length()) + puntos;
        }
        int relleno = ancho - valor.length();
        return derecha ? " ".repeat(relleno) + valor : valor + " ".repeat(relleno);
    }

    /** Encabezado de pantalla: el título en indigo sobre una regla del ancho útil. */
    public static void titulo(String titulo) {
        String rotulo = ajustar(texto(titulo).strip(), limite() - 4).strip();
        int relleno = Math.max(0, limite() - rotulo.length() - 4);
        System.out.println();
        System.out.println(pintar(horizontal() + horizontal() + " ", codigo(Tema.Rol.BORDE))
                + pintar(rotulo, codigoNegrita(Tema.Rol.PRIMARIO))
                + pintar(" " + horizontal().repeat(relleno), codigo(Tema.Rol.BORDE)));
    }

    /** Recuadro con título en el borde superior y una fila por línea. */
    public static void panel(String titulo, List<Celda> lineas) {
        panel(titulo, lineas, codigo(Tema.Rol.PRIMARIO));
    }

    /** Recuadro con el color del título indicado (verde en los resultados con éxito). */
    public static void panel(String titulo, List<Celda> lineas, String codigoTitulo) {
        List<Celda> filas = lineas == null ? List.of() : lineas;
        int maximo = Math.max(24, limite() - 4);
        String rotulo = ajustar(texto(titulo).strip(), maximo).strip();

        int ancho = 0;
        for (Celda celda : filas) {
            ancho = Math.max(ancho, texto(celda).length());
        }
        ancho = Math.min(Math.max(ancho, rotulo.length()), maximo);

        String borde = pintar(vertical(), codigo(Tema.Rol.BORDE));
        System.out.println(rotulo.isEmpty()
                ? pintar(supIzq(), codigo(Tema.Rol.BORDE)) + pintar(horizontal().repeat(ancho + 2), codigo(Tema.Rol.BORDE))
                        + pintar(supDer(), codigo(Tema.Rol.BORDE))
                : pintar(supIzq() + " ", codigo(Tema.Rol.BORDE)) + pintar(rotulo, codigoTitulo)
                        + pintar(" " + horizontal().repeat(ancho - rotulo.length()), codigo(Tema.Rol.BORDE))
                        + pintar(supDer(), codigo(Tema.Rol.BORDE)));
        for (Celda celda : filas) {
            System.out.println(borde + " " + pintar(ajustar(texto(celda), ancho), colorDe(celda)) + " " + borde);
        }
        System.out.println(pintar(infIzq() + horizontal().repeat(ancho + 2) + infDer(), codigo(Tema.Rol.BORDE)));
    }

    /**
     * Menú numerado dentro de un recuadro, con la marca del grupo arriba y la opción 0 al final.
     *
     * @param titulo     rótulo del recuadro
     * @param cabecera   líneas de presentación (marca, integrantes, empleado en sesión)
     * @param opciones   opciones numeradas desde 1
     * @param textoCero  texto de la opción 0 (cancelar, salir o cerrar sesión)
     */
    public static void menu(String titulo, List<Celda> cabecera, List<String> opciones, String textoCero) {
        List<Celda> filas = new ArrayList<>();
        if (cabecera != null) {
            filas.addAll(cabecera);
        }
        for (int i = 0; i < opciones.size(); i++) {
            filas.add(Celda.de((i + 1) + ". " + opciones.get(i)));
        }
        filas.add(Celda.con("0. " + textoCero, codigo(Tema.Rol.APAGADO)));
        filas.add(Celda.de(""));
        filas.add(Celda.con(Textos.AYUDA_MENU, codigo(Tema.Rol.APAGADO)));
        panel(titulo, filas);
    }

    /** Menú sin cabecera de presentación. */
    public static void menu(String titulo, List<String> opciones, String textoCero) {
        menu(titulo, List.of(), opciones, textoCero);
    }

    /**
     * Tabla con encabezado, filas alineadas y recuadro completo. La columna indicada se alinea a la derecha (los
     * importes) y las columnas se recortan si no caben en el ancho de la terminal.
     */
    public static void tabla(String[] columnas, List<Celda[]> filas, int columnaDerecha) {
        int n = columnas.length;
        if (n == 0) {
            return;
        }
        int[] anchos = new int[n];
        for (int c = 0; c < n; c++) {
            anchos[c] = texto(columnas[c]).length();
        }
        for (Celda[] fila : filas) {
            for (int c = 0; c < n; c++) {
                anchos[c] = Math.max(anchos[c], texto(fila, c).length());
            }
        }
        int total = 1;
        for (int ancho : anchos) {
            total += ancho + 3;
        }
        int maximo = limite();
        while (total > maximo) {
            int mayor = 0;
            for (int c = 1; c < n; c++) {
                if (anchos[c] > anchos[mayor]) {
                    mayor = c;
                }
            }
            if (anchos[mayor] <= 4) {
                break;
            }
            anchos[mayor]--;
            total--;
        }

        Celda[] encabezado = new Celda[n];
        for (int c = 0; c < n; c++) {
            encabezado[c] = Celda.de(texto(columnas[c]));
        }
        System.out.println(bordeTabla(anchos, supIzq(), cruzSup(), supDer()));
        System.out.println(filaTabla(encabezado, anchos, columnaDerecha, codigoNegrita(Tema.Rol.PRIMARIO)));
        System.out.println(bordeTabla(anchos, cruzIzq(), cruz(), cruzDer()));
        for (Celda[] fila : filas) {
            System.out.println(filaTabla(fila, anchos, columnaDerecha, null));
        }
        System.out.println(bordeTabla(anchos, infIzq(), cruzInf(), infDer()));
        System.out.println();
    }

    /**
     * Ficha de resultado: recuadro verde con las líneas {@code etiqueta: valor} alineadas. Una línea vacía separa
     * bloques y una línea sin dos puntos se muestra tal cual.
     */
    public static void ficha(String titulo, List<String> lineas) {
        List<String[]> pares = new ArrayList<>();
        int corte = 0;
        for (String linea : lineas == null ? List.<String>of() : lineas) {
            String valor = texto(linea);
            if (valor.isBlank()) {
                pares.add(null);
                continue;
            }
            int indice = valor.indexOf(':');
            if (indice <= 0) {
                pares.add(new String[] {null, valor.strip()});
                continue;
            }
            String etiqueta = valor.substring(0, indice).stripTrailing();
            pares.add(new String[] {etiqueta, valor.substring(indice + 1).strip()});
            corte = Math.max(corte, etiqueta.length());
        }
        List<Celda> filas = new ArrayList<>();
        for (String[] par : pares) {
            if (par == null) {
                filas.add(Celda.de(""));
            } else if (par[0] == null) {
                filas.add(Celda.de(par[1]));
            } else {
                filas.add(Celda.de(ajustar(par[0], corte) + "   " + par[1]));
            }
        }
        System.out.println();
        panel(titulo, filas, codigoNegrita(Tema.Rol.EXITO));
    }

    /** Línea de contenido con la sangría de la interfaz. */
    public static void linea(String mensaje) {
        if (mensaje == null || mensaje.isBlank()) {
            System.out.println();
            return;
        }
        System.out.println("  " + pintar(mensaje, codigo(Tema.Rol.TEXTO)));
    }

    /** Mensaje de éxito en verde. */
    public static void exito(String mensaje) {
        System.out.println("  " + pintar(simbolo("✔", "[OK]") + " " + texto(mensaje), codigo(Tema.Rol.EXITO)));
    }

    /** Mensaje de error en rojo. */
    public static void error(String mensaje) {
        System.out.println("  " + pintar(simbolo("✖", "[!]") + " " + texto(mensaje), codigo(Tema.Rol.ERROR)));
    }

    /** Aviso en ámbar. */
    public static void aviso(String mensaje) {
        System.out.println("  " + pintar(simbolo("▲", "[!]") + " " + texto(mensaje), codigo(Tema.Rol.AVISO)));
    }

    /** Indicador de entrada de datos, sin salto de línea: la respuesta del usuario va en la misma línea. */
    public static String prompt(String etiqueta) {
        return "  " + pintar(simbolo("❯", ">"), codigo(Tema.Rol.ACENTO)) + " "
                + pintar(texto(etiqueta) + ": ", codigoNegrita(Tema.Rol.PRIMARIO));
    }

    /** Indicador de pausa (Enter para continuar), sin salto de línea. */
    public static String pausa(String mensaje) {
        return "  " + pintar(simbolo("⏎", ">"), codigo(Tema.Rol.ACENTO)) + " "
                + pintar(texto(mensaje) + " ", codigo(Tema.Rol.APAGADO));
    }

    // ------------------------------------------------------------------ recuadros y colores de apoyo

    private static String filaTabla(Celda[] fila, int[] anchos, int columnaDerecha, String codigoForzado) {
        StringBuilder linea = new StringBuilder(pintar(vertical(), codigo(Tema.Rol.BORDE)));
        for (int c = 0; c < anchos.length; c++) {
            Celda celda = fila != null && c < fila.length && fila[c] != null ? fila[c] : Celda.de("");
            String valor = ajustar(texto(celda), anchos[c], c == columnaDerecha);
            String color = codigoForzado != null ? codigoForzado : colorDe(celda);
            linea.append(' ').append(pintar(valor, color)).append(' ').append(pintar(vertical(), codigo(Tema.Rol.BORDE)));
        }
        return linea.toString();
    }

    private static String bordeTabla(int[] anchos, String izquierda, String medio, String derecha) {
        StringBuilder linea = new StringBuilder(pintar(izquierda, codigo(Tema.Rol.BORDE)));
        for (int c = 0; c < anchos.length; c++) {
            linea.append(pintar(horizontal().repeat(anchos[c] + 2), codigo(Tema.Rol.BORDE)));
            linea.append(pintar(c == anchos.length - 1 ? derecha : medio, codigo(Tema.Rol.BORDE)));
        }
        return linea.toString();
    }

    private static String colorDe(Celda celda) {
        return celda.codigo() == null ? codigo(Tema.Rol.TEXTO) : celda.codigo();
    }

    private static String texto(Celda celda) {
        return texto(celda.texto());
    }

    private static String texto(Celda[] fila, int columna) {
        if (fila == null || columna < 0 || columna >= fila.length || fila[columna] == null) {
            return "";
        }
        return texto(fila[columna]);
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }

    private static String supIzq() {
        return unicode() ? "╭" : "+";
    }

    private static String supDer() {
        return unicode() ? "╮" : "+";
    }

    private static String infIzq() {
        return unicode() ? "╰" : "+";
    }

    private static String infDer() {
        return unicode() ? "╯" : "+";
    }

    private static String vertical() {
        return unicode() ? "│" : "|";
    }

    private static String horizontal() {
        return unicode() ? "─" : "-";
    }

    private static String cruzSup() {
        return unicode() ? "┬" : "+";
    }

    private static String cruzInf() {
        return unicode() ? "┴" : "+";
    }

    private static String cruzIzq() {
        return unicode() ? "├" : "+";
    }

    private static String cruzDer() {
        return unicode() ? "┤" : "+";
    }

    private static String cruz() {
        return unicode() ? "┼" : "+";
    }

    /** {@code NO_COLOR} desactiva los colores; {@code EUREKA_COLOR} los fuerza; sin consola interactiva no hay. */
    private static boolean detectarColor() {
        if (System.getenv("NO_COLOR") != null) {
            return false;
        }
        String forzado = System.getenv("EUREKA_COLOR");
        if (forzado != null && !forzado.isBlank()) {
            String valor = forzado.strip().toLowerCase(Locale.ROOT);
            return valor.equals("1") || valor.equals("si") || valor.equals("sí") || valor.equals("true")
                    || valor.equals("yes") || valor.equals("on");
        }
        if (System.console() == null) {
            return false;
        }
        String term = System.getenv("TERM");
        if (term != null && term.strip().equalsIgnoreCase("dumb")) {
            return false;
        }
        String sistema = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (sistema.contains("win")) {
            return System.getenv("WT_SESSION") != null || System.getenv("ANSICON") != null
                    || System.getenv("TERM_PROGRAM") != null || System.getenv("COLORTERM") != null
                    || System.getenv("CONEMUANSI") != null || term != null;
        }
        return true;
    }
}
