package ec.edu.monster.vista.estilo;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Font;
import java.awt.Window;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

/**
 * Fábrica de componentes y aplicación del tema (FlatLaf + paleta del Grupo 8). Las vistas no colorean ni dimensionan
 * nada por su cuenta: piden aquí sus componentes y su estilo.
 *
 * <p>El modo claro/oscuro se aplica con {@link FlatDarkLaf}/{@link FlatLightLaf} más las claves de {@link UIManager}
 * de la identidad; {@link #alternarTema(Window)} cambia el modo, lo recuerda y refresca la ventana entera.</p>
 */
public final class EstilosUi {

    /** Familia tipográfica preferida (se degrada a la del sistema si no está instalada). */
    private static final String[] FAMILIAS = {"Segoe UI Variable", "Segoe UI", "Inter", "Dialog"};

    private static double factorHtml;

    private EstilosUi() {
    }

    // ---------------------------------------------------------------- tema

    /** Debe llamarse una vez al arrancar, ANTES de crear cualquier componente. */
    public static void instalarLookAndFeel() {
        aplicarTema();
    }

    /** Instala el look and feel del modo activo con la paleta del Grupo 8. */
    public static void aplicarTema() {
        // FlatLaf toma la fuente por defecto de UIManager ANTES de instalarse.
        UIManager.put("defaultFont", fuenteBase());
        if (Tema.esOscuro()) {
            FlatDarkLaf.setup();
        } else {
            FlatLightLaf.setup();
        }

        UIManager.put("Component.arc", Tema.RADIO);
        UIManager.put("Button.arc", Tema.RADIO);
        UIManager.put("TextComponent.arc", Tema.RADIO);
        UIManager.put("CheckBox.arc", 6);
        UIManager.put("ProgressBar.arc", Tema.RADIO);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.focusColor", Tema.acento());
        UIManager.put("Component.accentColor", Tema.primario());
        UIManager.put("Component.borderColor", Tema.borde());
        UIManager.put("Component.disabledBorderColor", Tema.borde());

        UIManager.put("Panel.background", Tema.fondo());
        UIManager.put("Label.foreground", Tema.texto());
        UIManager.put("Label.disabledForeground", Tema.textoSuave());
        UIManager.put("TextField.background", Tema.campoFondo());
        UIManager.put("TextField.foreground", Tema.campoTexto());
        UIManager.put("TextField.caretForeground", Tema.campoTexto());
        UIManager.put("TextField.selectionBackground", Tema.conAlfa(Tema.primario(), 60));
        UIManager.put("TextField.selectionForeground", Tema.campoTexto());
        UIManager.put("PasswordField.background", Tema.campoFondo());
        UIManager.put("PasswordField.foreground", Tema.campoTexto());
        UIManager.put("PasswordField.selectionBackground", Tema.conAlfa(Tema.primario(), 60));
        UIManager.put("PasswordField.selectionForeground", Tema.campoTexto());
        UIManager.put("ToolTip.background", Tema.superficie());
        UIManager.put("ToolTip.foreground", Tema.texto());

        UIManager.put("Table.background", Tema.superficie());
        UIManager.put("Table.foreground", Tema.texto());
        UIManager.put("Table.selectionBackground", Tema.conAlfa(Tema.primario(), 40));
        UIManager.put("Table.selectionForeground", Tema.texto());
        UIManager.put("TableHeader.background", Tema.superficie());
        UIManager.put("TableHeader.foreground", Tema.textoSuave());

        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new java.awt.Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("ScrollBar.track", Tema.fondo());
        UIManager.put("ScrollBar.thumb", Tema.conAlfa(Tema.textoSuave(), 90));
    }

    /**
     * Alterna claro/oscuro, recuerda la elección y refresca la ventana. Devuelve {@code true} si queda en modo oscuro.
     *
     * @param ventana ventana a refrescar (puede ser {@code null} si aún no hay ninguna)
     */
    public static boolean alternarTema(Window ventana) {
        Tema.alternarModo();
        refrescar(ventana);
        return Tema.esOscuro();
    }

    /** Vuelve a aplicar el tema activo a la ventana (sin cambiar de modo). */
    public static void refrescar(Window ventana) {
        aplicarTema();
        if (ventana != null) {
            SwingUtilities.updateComponentTreeUI(ventana);
            ventana.repaint();
        }
    }

    // ---------------------------------------------------------------- tipografía

    /** Familia base del sistema, con la preferida primero si está instalada. */
    private static Font fuenteBase() {
        for (String familia : FAMILIAS) {
            Font fuente = new Font(familia, Font.PLAIN, 14);
            if (familia.equals(fuente.getFamily())) {
                return fuente;
            }
        }
        return new Font(Font.DIALOG, Font.PLAIN, 14);
    }

    /** Fuente del tema (familia del look and feel) con el estilo y tamaño del rol. */
    public static Font fuente(int estilo, float tamano) {
        Font base = UIManager.getFont("Label.font");
        if (base == null) {
            base = fuenteBase();
        }
        return base.deriveFont(estilo, tamano);
    }

    /**
     * Valor de {@code width} (en px de HTML) con el que un texto HTML mide {@code ancho} píxeles reales. Swing escala
     * los px de HTML según la resolución de la pantalla (p. ej. 125 %), así que un ancho fijo en el HTML no coincide con
     * el del componente y el texto se corta; se mide una vez con una etiqueta de prueba.
     */
    public static int anchoHtml(int ancho) {
        if (factorHtml == 0) {
            int medida = new JLabel("<html><div style='width:1000px'>x</div></html>").getPreferredSize().width;
            factorHtml = medida > 0 ? medida / 1000.0 : 1.0;
        }
        return (int) Math.floor(ancho / factorHtml);
    }

    // ---------------------------------------------------------------- etiquetas

    /** Etiqueta de campo: encima del campo, en versalitas discretas. */
    public static EtiquetaTema etiqueta(String texto) {
        EtiquetaTema etiqueta = new EtiquetaTema(texto, Font.BOLD, Tema.TAM_ETIQUETA, Tema::textoSuave);
        etiqueta.setBorder(new EmptyBorder(0, 0, Tema.SEPARACION_ETIQUETA, 0));
        return etiqueta;
    }

    /** Título de pantalla o de tarjeta. */
    public static EtiquetaTema titulo(String texto, float tamano) {
        return new EtiquetaTema(texto, Font.BOLD, tamano, Tema::texto);
    }

    /** Texto de apoyo: descripciones y ayudas. */
    public static EtiquetaTema apoyo(String texto) {
        return new EtiquetaTema(texto, Font.PLAIN, Tema.TAM_MENSAJE, Tema::textoSuave);
    }

    /** Texto normal en el color principal. */
    public static EtiquetaTema texto(String texto) {
        return new EtiquetaTema(texto, Font.PLAIN, Tema.TAM_CUERPO, Tema::texto);
    }

    // ---------------------------------------------------------------- campos

    /** Campo de texto con texto de ayuda. */
    public static JTextField campoTexto(String placeholder) {
        return new CampoTema(placeholder);
    }

    /** Campo de contraseña: oculta el contenido. */
    public static JPasswordField campoContrasenia() {
        return new CampoClaveTema();
    }

    /** Estilo FlatLaf de los campos, según el modo activo. */
    public static String estiloCampo() {
        return "arc:" + Tema.RADIO
                + "; background:" + Tema.hex(Tema.campoFondo())
                + "; foreground:" + Tema.hex(Tema.campoTexto())
                + "; caretColor:" + Tema.hex(Tema.campoTexto())
                + "; placeholderForeground:" + Tema.hex(Tema.campoPlaceholder())
                + "; borderWidth:1"
                + "; borderColor:" + Tema.hex(Tema.campoBorde())
                + "; focusedBorderColor:" + Tema.hex(Tema.acento())
                + "; focusWidth:1"
                + "; margin:" + Tema.PADDING_CAMPO + "," + Tema.PADDING_CAMPO + ","
                + Tema.PADDING_CAMPO + "," + Tema.PADDING_CAMPO;
    }

    /** Marca (o desmarca) un campo con el contorno de error. */
    public static void marcarError(JComponent campo, boolean conError) {
        campo.putClientProperty(FlatClientProperties.OUTLINE, conError ? Tema.error() : null);
    }

    /** Marca (o desmarca) un campo con el contorno de éxito. */
    public static void marcarExito(JComponent campo, boolean conExito) {
        campo.putClientProperty(FlatClientProperties.OUTLINE, conExito ? Tema.exito() : null);
    }

    // ---------------------------------------------------------------- botones

    /** Botón primario: la acción principal de la pantalla (índigo relleno). */
    public static JButton botonPrimario(String texto) {
        return new BotonAccion(texto, BotonAccion.Tipo.PRIMARIO);
    }

    /** Botón secundario: acciones de salida o de regreso (contorno índigo). */
    public static JButton botonSecundario(String texto) {
        return new BotonAccion(texto, BotonAccion.Tipo.SECUNDARIO);
    }

    /** Botón terciario: enlaces y acciones discretas. */
    public static JButton botonTerciario(String texto) {
        return new BotonAccion(texto, BotonAccion.Tipo.TERCIARIO);
    }

    /** Botón de acción de la cuadrícula del panel: alto cómodo y ancho completo. */
    public static JButton botonPrimarioGrande(String texto) {
        JButton boton = botonPrimario(texto);
        boton.setPreferredSize(new java.awt.Dimension(0, Tema.ALTO_BOTON_CUADRICULA));
        return boton;
    }

    /** Estilo FlatLaf de los botones, según su jerarquía y el modo activo. */
    public static String estiloBoton(BotonAccion.Tipo tipo) {
        String comun = "arc:" + Tema.RADIO
                + "; margin:10,18,10,18"
                + "; minimumHeight:" + Tema.ALTURA_CONTROL;
        return switch (tipo) {
            case PRIMARIO -> comun
                    + "; borderWidth:0"
                    + "; background:" + Tema.hex(Tema.primario())
                    + "; foreground:" + Tema.hex(Tema.sobrePrimario())
                    + "; hoverBackground:" + Tema.hex(Tema.primarioHover())
                    + "; pressedBackground:" + Tema.hex(Tema.primarioHover())
                    + "; disabledBackground:" + Tema.hex(Tema.mezclar(Tema.primario(), Tema.fondo(), 0.45))
                    + "; disabledText:" + Tema.hex(Tema.mezclar(Tema.sobrePrimario(), Tema.fondo(), 0.45));
            case SECUNDARIO -> comun
                    + "; borderWidth:1"
                    + "; borderColor:" + Tema.hex(Tema.borde())
                    + "; background:" + Tema.hex(Tema.superficie())
                    + "; foreground:" + Tema.hex(Tema.primario())
                    + "; hoverBackground:" + Tema.hex(Tema.superficie2())
                    + "; pressedBackground:" + Tema.hex(Tema.superficie2())
                    + "; disabledText:" + Tema.hex(Tema.textoSuave());
            case TERCIARIO -> comun
                    + "; borderWidth:0"
                    + "; background:" + Tema.hex(Tema.superficie())
                    + "; foreground:" + Tema.hex(Tema.textoSuave())
                    + "; hoverBackground:" + Tema.hex(Tema.superficie2())
                    + "; pressedBackground:" + Tema.hex(Tema.superficie2());
        };
    }

    /** Formato #RRGGBB de un color del tema (atajo usado por los componentes con estilo propio). */
    public static String hex(Color color) {
        return Tema.hex(color);
    }
}
