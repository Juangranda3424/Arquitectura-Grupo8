package ec.edu.monster.vista.estilo;

import java.awt.Color;
import java.util.prefs.Preferences;

/**
 * Paleta, medidas y tipografía de la identidad compartida del Grupo 8 (S8): «Fintech moderna: modo claro/oscuro,
 * sidebar, tarjetas, índigo/violeta».
 *
 * <p>Los colores son campos mutables a propósito: el modo claro/oscuro se cambia en caliente, así que
 * {@link #alternar()} sustituye la paleta y la ventana vuelve a construir sus componentes con los colores nuevos. El
 * modo elegido se guarda en {@link Preferences} y se recupera en el siguiente arranque.</p>
 */
public final class Tema {

    /** Modos de presentación. */
    public enum Modo {
        CLARO, OSCURO
    }

    private static final String CLAVE_MODO = "modo";

    // ---------------------------------------------------------------- paleta clara (S8)
    private static final Color CLARO_PRIMARIO = new Color(0x4F46E5);
    private static final Color CLARO_PRIMARIO_PRESIONADO = new Color(0x4338CA);
    private static final Color CLARO_ACENTO = new Color(0x7C3AED);
    private static final Color CLARO_GRADIENTE_INICIO = new Color(0x4F46E5);
    private static final Color CLARO_GRADIENTE_FIN = new Color(0x7C3AED);
    private static final Color CLARO_SOBRE_ACCION = Color.WHITE;
    private static final Color CLARO_FONDO = new Color(0xF5F7FB);
    private static final Color CLARO_SUPERFICIE = new Color(0xFFFFFF);
    private static final Color CLARO_SUPERFICIE_2 = new Color(0xEEF0F7);
    private static final Color CLARO_TEXTO = new Color(0x0F172A);
    private static final Color CLARO_TEXTO_SECUNDARIO = new Color(0x64748B);
    private static final Color CLARO_BORDE = new Color(0xE2E8F0);
    private static final Color CLARO_CAMPO_FONDO = new Color(0xFFFFFF);
    private static final Color CLARO_CAMPO_TEXTO = new Color(0x0F172A);
    private static final Color CLARO_CAMPO_PLACEHOLDER = new Color(0x64748B);
    private static final Color CLARO_SOMBRA = new Color(15, 23, 42, 26);

    // ---------------------------------------------------------------- paleta oscura (S8)
    private static final Color OSCURO_PRIMARIO = new Color(0x818CF8);
    private static final Color OSCURO_PRIMARIO_PRESIONADO = new Color(0x6366F1);
    private static final Color OSCURO_ACENTO = new Color(0xA78BFA);
    private static final Color OSCURO_GRADIENTE_INICIO = new Color(0x6366F1);
    private static final Color OSCURO_GRADIENTE_FIN = new Color(0x8B5CF6);
    private static final Color OSCURO_SOBRE_ACCION = new Color(0x0B1020);
    private static final Color OSCURO_FONDO = new Color(0x0B1020);
    private static final Color OSCURO_SUPERFICIE = new Color(0x121933);
    private static final Color OSCURO_SUPERFICIE_2 = new Color(0x1A2242);
    private static final Color OSCURO_TEXTO = new Color(0xE5E7F0);
    private static final Color OSCURO_TEXTO_SECUNDARIO = new Color(0x94A3B8);
    private static final Color OSCURO_BORDE = new Color(0x263056);
    private static final Color OSCURO_CAMPO_FONDO = new Color(0x1A2242);
    private static final Color OSCURO_CAMPO_TEXTO = new Color(0xE5E7F0);
    private static final Color OSCURO_CAMPO_PLACEHOLDER = new Color(0x94A3B8);
    private static final Color OSCURO_SOMBRA = new Color(0, 0, 0, 90);

    // ---------------------------------------------------------------- colores semánticos (iguales en los dos modos)
    private static final Color EXITO_FIJO = new Color(0x10B981);
    private static final Color ADVERTENCIA_FIJA = new Color(0xF59E0B);
    private static final Color ERROR_FIJO = new Color(0xEF4444);
    private static final Color SOBRE_GRADIENTE = Color.WHITE;

    private static Modo modo = leerModo();

    // ---------------------------------------------------------------- roles de color de la interfaz
    /** Color principal de la marca y de las acciones primarias. */
    public static Color PRIMARIO;
    /** Principal al pasar el puntero o al pulsar. */
    public static Color PRIMARIO_PRESIONADO;
    /** Acento violeta de la marca. */
    public static Color ACENTO;
    /** Inicio del degradado índigo → violeta. */
    public static Color GRADIENTE_INICIO;
    /** Fin del degradado índigo → violeta. */
    public static Color GRADIENTE_FIN;
    /** Texto e iconos sobre un relleno de {@link #PRIMARIO}. */
    public static Color SOBRE_ACCION;
    /** Fondo de la ventana. */
    public static Color FONDO;
    /** Fondo de tarjetas, barras y campos destacados. */
    public static Color SUPERFICIE;
    /** Segundo nivel de superficie: filas alternas, hover, chips. */
    public static Color SUPERFICIE_2;
    public static Color TEXTO;
    public static Color TEXTO_SECUNDARIO;
    public static Color BORDE;
    public static Color EXITO;
    public static Color ADVERTENCIA;
    public static Color ERROR;
    public static Color CAMPO_FONDO;
    public static Color CAMPO_TEXTO;
    public static Color CAMPO_PLACEHOLDER;
    public static Color SOMBRA;

    static {
        aplicarPaleta();
    }

    private Tema() {
    }

    // ---------------------------------------------------------------- modo

    public static Modo getModo() {
        return modo;
    }

    public static boolean esOscuro() {
        return modo == Modo.OSCURO;
    }

    /** Cambia al otro modo, guarda la preferencia y devuelve el modo vigente. */
    public static Modo alternar() {
        modo = esOscuro() ? Modo.CLARO : Modo.OSCURO;
        aplicarPaleta();
        guardarModo();
        return modo;
    }

    private static void aplicarPaleta() {
        boolean oscuro = modo == Modo.OSCURO;
        PRIMARIO = oscuro ? OSCURO_PRIMARIO : CLARO_PRIMARIO;
        PRIMARIO_PRESIONADO = oscuro ? OSCURO_PRIMARIO_PRESIONADO : CLARO_PRIMARIO_PRESIONADO;
        ACENTO = oscuro ? OSCURO_ACENTO : CLARO_ACENTO;
        GRADIENTE_INICIO = oscuro ? OSCURO_GRADIENTE_INICIO : CLARO_GRADIENTE_INICIO;
        GRADIENTE_FIN = oscuro ? OSCURO_GRADIENTE_FIN : CLARO_GRADIENTE_FIN;
        SOBRE_ACCION = oscuro ? OSCURO_SOBRE_ACCION : CLARO_SOBRE_ACCION;
        FONDO = oscuro ? OSCURO_FONDO : CLARO_FONDO;
        SUPERFICIE = oscuro ? OSCURO_SUPERFICIE : CLARO_SUPERFICIE;
        SUPERFICIE_2 = oscuro ? OSCURO_SUPERFICIE_2 : CLARO_SUPERFICIE_2;
        TEXTO = oscuro ? OSCURO_TEXTO : CLARO_TEXTO;
        TEXTO_SECUNDARIO = oscuro ? OSCURO_TEXTO_SECUNDARIO : CLARO_TEXTO_SECUNDARIO;
        BORDE = oscuro ? OSCURO_BORDE : CLARO_BORDE;
        EXITO = EXITO_FIJO;
        ADVERTENCIA = ADVERTENCIA_FIJA;
        ERROR = ERROR_FIJO;
        CAMPO_FONDO = oscuro ? OSCURO_CAMPO_FONDO : CLARO_CAMPO_FONDO;
        CAMPO_TEXTO = oscuro ? OSCURO_CAMPO_TEXTO : CLARO_CAMPO_TEXTO;
        CAMPO_PLACEHOLDER = oscuro ? OSCURO_CAMPO_PLACEHOLDER : CLARO_CAMPO_PLACEHOLDER;
        SOMBRA = oscuro ? OSCURO_SOMBRA : CLARO_SOMBRA;
    }

    private static Preferences preferencias() {
        try {
            return Preferences.userNodeForPackage(Tema.class);
        } catch (RuntimeException e) {
            return null;   // sin almacén de preferencias: el modo vale solo para esta ejecución
        }
    }

    private static Modo leerModo() {
        try {
            Preferences preferencias = preferencias();
            if (preferencias != null && Modo.OSCURO.name().equals(preferencias.get(CLAVE_MODO, Modo.CLARO.name()))) {
                return Modo.OSCURO;
            }
        } catch (RuntimeException e) {
            // Preferencia ilegible: se arranca en modo claro.
        }
        return Modo.CLARO;
    }

    private static void guardarModo() {
        try {
            Preferences preferencias = preferencias();
            if (preferencias != null) {
                preferencias.put(CLAVE_MODO, modo.name());
            }
        } catch (RuntimeException e) {
            // Sin preferencias: el modo vale solo para esta ejecución.
        }
    }

    // ---------------------------------------------------------------- medidas (unidad base 4)

    public static final int RADIO = 14;
    public static final int RADIO_TARJETA = 14;
    public static final int RADIO_KPI = 16;
    public static final int RADIO_BOTON = 12;
    public static final int RADIO_CAMPO = 10;
    public static final int ALTURA_CONTROL = 38;
    public static final int MARGEN_PANTALLA = 24;
    public static final int ESPACIO_BLOQUE = 16;
    public static final int ESPACIO_SECCION = 24;
    public static final int ESPACIO_ACCIONES_SALIDA = 28;
    public static final int PADDING_TARJETA = 22;
    public static final int PADDING_PANEL_MENSAJE = 12;
    public static final int PADDING_CAMPO = 10;
    public static final int SEPARACION_ETIQUETA = 6;
    public static final int BARRA_ESTADO = 4;
    public static final int ALTO_BOTON_CUADRICULA = 92;
    public static final int ALTO_FILA_TABLA = 38;
    public static final int ALTO_CABECERA = 74;
    public static final int ANCHO_BARRA_LATERAL = 252;
    public static final int ANCHO_PANEL_MARCA = 460;
    public static final int ANCHO_TARJETA = 280;
    public static final int FILAS_VISIBLES_TABLA = 10;
    public static final int ANCHO_CONTENIDO_FORMULARIO = 520;
    public static final int ANCHO_CONTENIDO_AMPLIO = 680;
    public static final int ANCHO_COLUMNA = 400;

    // ---------------------------------------------------------------- ventana

    public static final int VENTANA_ANCHO = 940;
    public static final int VENTANA_ALTO = 640;
    public static final int VENTANA_ANCHO_INICIAL = 1180;
    public static final int VENTANA_ALTO_INICIAL = 760;

    // ---------------------------------------------------------------- tipografía (escritorio)

    public static final float TAM_TITULO_APLICACION = 30f;
    public static final float TAM_TITULO_PANTALLA = 22f;
    public static final float TAM_RESULTADO = 18f;
    public static final float TAM_CUERPO = 14f;
    public static final float TAM_ETIQUETA = 13f;
    public static final float TAM_MENSAJE = 13f;
    public static final float TAM_BOTON = 14f;
    public static final float TAM_MENUDO = 11f;

    /** Texto de las tarjetas KPI: siempre sobre el degradado, así que no depende del modo. */
    public static Color sobreGradiente() {
        return SOBRE_GRADIENTE;
    }

    /** Color resultante de dibujar {@code color} con opacidad {@code alfa} sobre {@code fondo}. */
    public static Color mezclar(Color color, Color fondo, double alfa) {
        int r = (int) Math.round(color.getRed() * alfa + fondo.getRed() * (1 - alfa));
        int g = (int) Math.round(color.getGreen() * alfa + fondo.getGreen() * (1 - alfa));
        int b = (int) Math.round(color.getBlue() * alfa + fondo.getBlue() * (1 - alfa));
        return new Color(r, g, b);
    }

    /** El mismo color con la opacidad indicada (0-255), para velos y sombras. */
    public static Color conAlfa(Color color, int alfa) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alfa);
    }

    /** Formato #RRGGBB para las cadenas de estilo de FlatLaf. */
    public static String hex(Color color) {
        return String.format("#%06X", color.getRGB() & 0xFFFFFF);
    }
}
