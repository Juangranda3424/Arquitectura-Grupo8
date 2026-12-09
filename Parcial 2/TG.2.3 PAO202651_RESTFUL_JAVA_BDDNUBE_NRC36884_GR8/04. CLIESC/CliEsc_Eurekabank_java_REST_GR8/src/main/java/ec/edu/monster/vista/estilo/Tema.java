package ec.edu.monster.vista.estilo;

import java.awt.Color;
import java.util.prefs.Preferences;

/**
 * Paleta, medidas y tipografía de la identidad compartida del Grupo 8 (S8 «fintech moderna»: modo claro/oscuro,
 * índigo/violeta). Todos los colores se piden por método para que un componente que se pinta en el momento
 * (tarjetas, degradados, tablas) siga el modo activo sin volver a crearse.
 *
 * <p>El modo elegido se guarda con {@link Preferences}, así que el cliente recuerda la última elección del usuario.</p>
 */
public final class Tema {

    /** Modos de presentación. */
    public enum Modo { CLARO, OSCURO }

    private static final String CLAVE_MODO = "modo";
    private static final Preferences PREFERENCIAS = preferencias();
    private static Modo modo = leerModo();

    private Tema() {
    }

    // ---------------------------------------------------------------- modo

    public static Modo getModo() {
        return modo;
    }

    public static boolean esOscuro() {
        return modo == Modo.OSCURO;
    }

    /** Cambia el modo y lo recuerda para la próxima ejecución. */
    public static void setModo(Modo nuevo) {
        modo = nuevo == null ? Modo.CLARO : nuevo;
        try {
            PREFERENCIAS.put(CLAVE_MODO, modo.name());
        } catch (RuntimeException e) {
            // Sin registro disponible: el modo vale para esta ejecución.
        }
    }

    /** Alterna claro/oscuro y devuelve el modo resultante. */
    public static Modo alternarModo() {
        setModo(esOscuro() ? Modo.CLARO : Modo.OSCURO);
        return modo;
    }

    private static Preferences preferencias() {
        try {
            return Preferences.userNodeForPackage(Tema.class);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static Modo leerModo() {
        try {
            return Modo.valueOf(PREFERENCIAS.get(CLAVE_MODO, Modo.CLARO.name()));
        } catch (RuntimeException e) {
            return Modo.CLARO;
        }
    }

    // ---------------------------------------------------------------- marca y acción

    /** Índigo de marca: botones y elementos primarios. */
    public static Color primario() {
        return esOscuro() ? new Color(0x818CF8) : new Color(0x4F46E5);
    }

    /** Índigo de marca al pasar el ratón. */
    public static Color primarioHover() {
        return esOscuro() ? new Color(0xA5B4FC) : new Color(0x4338CA);
    }

    /** Violeta de acento: focos, selección y detalles. */
    public static Color acento() {
        return esOscuro() ? new Color(0xA78BFA) : new Color(0x7C3AED);
    }

    /** Texto sobre un relleno primario. */
    public static Color sobrePrimario() {
        return esOscuro() ? new Color(0x0B1020) : Color.WHITE;
    }

    /** Inicio del degradado de marca (índigo). */
    public static Color degradadoInicio() {
        return esOscuro() ? new Color(0x6366F1) : new Color(0x4F46E5);
    }

    /** Fin del degradado de marca (violeta). */
    public static Color degradadoFin() {
        return esOscuro() ? new Color(0xA78BFA) : new Color(0x7C3AED);
    }

    // ---------------------------------------------------------------- superficies

    /** Fondo de la ventana. */
    public static Color fondo() {
        return esOscuro() ? new Color(0x0B1020) : new Color(0xF5F7FB);
    }

    /** Superficie de tarjetas, barras y barras laterales. */
    public static Color superficie() {
        return esOscuro() ? new Color(0x121933) : Color.WHITE;
    }

    /** Segunda superficie: filas alternas, campos, paneles internos. */
    public static Color superficie2() {
        return esOscuro() ? new Color(0x1A2242) : new Color(0xEEF0F7);
    }

    /** Color del texto principal. */
    public static Color texto() {
        return esOscuro() ? new Color(0xE5E7F0) : new Color(0x0F172A);
    }

    /** Color del texto secundario. */
    public static Color textoSuave() {
        return esOscuro() ? new Color(0x94A3B8) : new Color(0x64748B);
    }

    /** Líneas y contornos. */
    public static Color borde() {
        return esOscuro() ? new Color(0x263056) : new Color(0xE2E8F0);
    }

    /** Sombra suave de las tarjetas. */
    public static Color sombra() {
        return esOscuro() ? new Color(0, 0, 0, 90) : new Color(0x0F, 0x17, 0x2A, 26);
    }

    // ---------------------------------------------------------------- semánticos

    public static Color exito() {
        return new Color(0x10B981);
    }

    public static Color advertencia() {
        return new Color(0xF59E0B);
    }

    public static Color error() {
        return new Color(0xEF4444);
    }

    /** Verde legible como texto sobre la superficie activa. */
    public static Color exitoTexto() {
        return esOscuro() ? new Color(0x34D399) : new Color(0x047857);
    }

    /** Ámbar legible como texto sobre la superficie activa. */
    public static Color advertenciaTexto() {
        return esOscuro() ? new Color(0xFBBF24) : new Color(0xB45309);
    }

    /** Rojo legible como texto sobre la superficie activa. */
    public static Color errorTexto() {
        return esOscuro() ? new Color(0xF87171) : new Color(0xB91C1C);
    }

    // ---------------------------------------------------------------- campos

    public static Color campoFondo() {
        return esOscuro() ? new Color(0x1A2242) : Color.WHITE;
    }

    public static Color campoTexto() {
        return esOscuro() ? new Color(0xE5E7F0) : new Color(0x0F172A);
    }

    public static Color campoBorde() {
        return esOscuro() ? new Color(0x263056) : new Color(0xD8DEEA);
    }

    public static Color campoPlaceholder() {
        return esOscuro() ? new Color(0x94A3B8) : new Color(0x94A3B8);
    }

    // ---------------------------------------------------------------- medidas

    public static final int RADIO = 10;
    public static final int RADIO_TARJETA = 16;
    public static final int ALTURA_CONTROL = 40;
    public static final int MARGEN_PANTALLA = 28;
    public static final int ESPACIO_BLOQUE = 16;
    public static final int ESPACIO_SECCION = 24;
    public static final int ESPACIO_ACCIONES_SALIDA = 24;
    public static final int PADDING_TARJETA = 24;
    public static final int PADDING_PANEL_MENSAJE = 14;
    public static final int PADDING_CAMPO = 12;
    public static final int SEPARACION_ETIQUETA = 6;
    public static final int BARRA_ESTADO = 4;
    public static final int ALTO_FILA_TABLA = 38;
    public static final int FILAS_VISIBLES_TABLA = 10;
    public static final int ALTO_BOTON_CUADRICULA = 44;
    public static final int ANCHO_TARJETA = 260;
    public static final int ANCHO_CONTENIDO_FORMULARIO = 520;
    public static final int ANCHO_CONTENIDO_AMPLIO = 780;
    public static final int ANCHO_COLUMNA = 380;

    // Ventana, barra lateral y barra superior
    public static final int VENTANA_ANCHO = 980;
    public static final int VENTANA_ALTO = 640;
    public static final int VENTANA_ANCHO_INICIAL = 1240;
    public static final int VENTANA_ALTO_INICIAL = 800;
    public static final int ANCHO_LATERAL = 248;
    public static final int ALTO_BARRA_SUPERIOR = 68;
    public static final int ALTO_BARRA_LATERAL = 40;

    // Tamaños de fuente por rol
    public static final float TAM_MARCA = 17f;
    public static final float TAM_TITULO_APLICACION = 22f;
    public static final float TAM_TITULO_PANTALLA = 21f;
    public static final float TAM_KPI = 26f;
    public static final float TAM_RESULTADO = 18f;
    public static final float TAM_CUERPO = 14f;
    public static final float TAM_ETIQUETA = 12f;
    public static final float TAM_MENSAJE = 13f;
    public static final float TAM_BOTON = 14f;

    // ---------------------------------------------------------------- utilidades

    /** Color resultante de dibujar {@code color} con opacidad {@code alfa} sobre {@code fondo}. */
    public static Color mezclar(Color color, Color fondo, double alfa) {
        int r = (int) Math.round(color.getRed() * alfa + fondo.getRed() * (1 - alfa));
        int g = (int) Math.round(color.getGreen() * alfa + fondo.getGreen() * (1 - alfa));
        int b = (int) Math.round(color.getBlue() * alfa + fondo.getBlue() * (1 - alfa));
        return new Color(r, g, b);
    }

    /** Mismo color con otra transparencia (0 = invisible, 255 = opaco). */
    public static Color conAlfa(Color color, int alfa) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, alfa)));
    }

    /** Formato #RRGGBB para las cadenas de estilo de FlatLaf. */
    public static String hex(Color color) {
        return String.format("#%06X", color.getRGB() & 0xFFFFFF);
    }
}
