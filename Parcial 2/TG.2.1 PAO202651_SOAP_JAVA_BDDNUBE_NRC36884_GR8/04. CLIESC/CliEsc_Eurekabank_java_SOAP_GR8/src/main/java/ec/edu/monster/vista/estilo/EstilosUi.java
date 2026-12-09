package ec.edu.monster.vista.estilo;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.util.Arrays;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

/**
 * Fábrica de componentes con la identidad del Grupo 8 (S8). Las vistas crean todos sus componentes aquí y no colorean
 * ni dimensionan nada por su cuenta, salvo las tarjetas que se pintan en código ({@link TarjetaKpi},
 * {@link MonogramaE}, {@link PanelMarca}).
 *
 * <p>{@link #instalarLookAndFeel()} se llama al arrancar y otra vez al cambiar de modo: instala FlatLaf claro u oscuro,
 * vuelca la paleta de {@link Tema} en {@link UIManager} y refresca las ventanas abiertas.</p>
 */
public final class EstilosUi {

    private static final String[] FAMILIAS = {"Segoe UI Variable Text", "Segoe UI", "Inter", "Noto Sans", "SansSerif"};
    private static final float TAM_BASE = 13f;

    private static Font base;
    private static double factorHtml;

    private EstilosUi() {
    }

    /** Debe llamarse ANTES de crear cualquier componente y cada vez que cambia el modo. */
    public static void instalarLookAndFeel() {
        if (Tema.esOscuro()) {
            FlatDarkLaf.setup();
        } else {
            FlatLightLaf.setup();
        }
        base = null;
        paleta();
        FlatLaf.updateUI();
    }

    /** Vuelca la paleta vigente en los valores por defecto del look and feel. */
    private static void paleta() {
        UIManager.put("defaultFont", fuente(Font.PLAIN, TAM_BASE));

        UIManager.put("Component.arc", Tema.RADIO);
        UIManager.put("Button.arc", Tema.RADIO_BOTON);
        UIManager.put("TextComponent.arc", Tema.RADIO_CAMPO);
        UIManager.put("ProgressBar.arc", Tema.RADIO_CAMPO);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.focusColor", Tema.PRIMARIO);
        UIManager.put("Component.accentColor", Tema.PRIMARIO);
        UIManager.put("Component.borderColor", Tema.BORDE);
        UIManager.put("Component.focusedBorderColor", Tema.PRIMARIO);
        UIManager.put("Component.disabledBorderColor", Tema.mezclar(Tema.BORDE, Tema.SUPERFICIE, 0.5));
        UIManager.put("Component.selectionBackground", Tema.conAlfa(Tema.PRIMARIO, 60));

        UIManager.put("Panel.background", Tema.FONDO);
        UIManager.put("Label.foreground", Tema.TEXTO);
        UIManager.put("Label.disabledForeground", Tema.TEXTO_SECUNDARIO);

        UIManager.put("Table.background", Tema.SUPERFICIE);
        UIManager.put("Table.foreground", Tema.TEXTO);
        UIManager.put("Table.gridColor", Tema.BORDE);
        UIManager.put("Table.selectionBackground", Tema.conAlfa(Tema.PRIMARIO, 50));
        UIManager.put("TableHeader.background", Tema.SUPERFICIE_2);
        UIManager.put("TableHeader.foreground", Tema.TEXTO_SECUNDARIO);
        UIManager.put("TableHeader.separatorColor", Tema.BORDE);
        UIManager.put("TableHeader.bottomSeparatorColor", Tema.BORDE);

        UIManager.put("ScrollPane.background", Tema.FONDO);
        UIManager.put("ScrollBar.thumbArc", Tema.RADIO_CAMPO);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.track", Tema.FONDO);
        UIManager.put("ScrollBar.thumb", Tema.conAlfa(Tema.TEXTO_SECUNDARIO, 90));
        UIManager.put("ScrollBar.hoverThumbColor", Tema.TEXTO_SECUNDARIO);

        UIManager.put("ToolTip.background", Tema.SUPERFICIE_2);
        UIManager.put("ToolTip.foreground", Tema.TEXTO);
        UIManager.put("OptionPane.background", Tema.SUPERFICIE);
        UIManager.put("OptionPane.messageForeground", Tema.TEXTO);
        UIManager.put("SplitPane.background", Tema.FONDO);
        UIManager.put("Separator.foreground", Tema.BORDE);
    }

    // ---- Tipografía ----

    /** Familia de sistema para la interfaz: Segoe UI Variable / Segoe UI y, si no está, la primera disponible. */
    private static String familia() {
        List<String> disponibles = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String candidata : FAMILIAS) {
            if (disponibles.contains(candidata)) {
                return candidata;
            }
        }
        return Font.SANS_SERIF;
    }

    /** Fuente de la interfaz con el estilo y tamaño del rol. */
    public static Font fuente(int estilo, float tamano) {
        if (base == null) {
            base = new Font(familia(), Font.PLAIN, (int) TAM_BASE);
        }
        return base.deriveFont(estilo, tamano);
    }

    /**
     * Valor de {@code width} (en px de HTML) con el que un texto HTML mide {@code ancho} píxeles reales. Swing escala los
     * px de HTML según la resolución de la pantalla (p. ej. 125 %), así que un ancho fijo en el HTML no coincide con el
     * del componente y el texto se corta; se mide una vez con una etiqueta de prueba.
     */
    public static int anchoHtml(int ancho) {
        if (factorHtml == 0) {
            int medida = new JLabel("<html><div style='width:1000px'>x</div></html>").getPreferredSize().width;
            factorHtml = medida > 0 ? medida / 1000.0 : 1.0;
        }
        return (int) Math.floor(ancho / factorHtml);
    }

    // ---- Encabezados y etiquetas ----

    /** Título de sección dentro de una tarjeta. */
    public static JLabel titulo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente(Font.BOLD, 19f));
        etiqueta.setForeground(Tema.TEXTO);
        return etiqueta;
    }

    /** Texto de apoyo bajo un título. */
    public static JLabel subtitulo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente(Font.PLAIN, Tema.TAM_MENSAJE));
        etiqueta.setForeground(Tema.TEXTO_SECUNDARIO);
        return etiqueta;
    }

    /** Etiqueta de campo: encima del campo, separada 6 de él. */
    public static JLabel etiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente(Font.BOLD, Tema.TAM_ETIQUETA));
        etiqueta.setForeground(Tema.TEXTO);
        etiqueta.setBorder(new EmptyBorder(0, 0, Tema.SEPARACION_ETIQUETA, 0));
        return etiqueta;
    }

    /** Rótulo en versalitas de una sección de la barra lateral. */
    public static JLabel rotulo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente(Font.BOLD, Tema.TAM_MENUDO));
        etiqueta.setForeground(Tema.TEXTO_SECUNDARIO);
        return etiqueta;
    }

    /** Texto menudo (pie de tarjeta, ayudas, autoría). */
    public static JLabel menudo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente(Font.PLAIN, Tema.TAM_MENUDO));
        etiqueta.setForeground(Tema.TEXTO_SECUNDARIO);
        return etiqueta;
    }

    // ---- Contenedores ----

    /** Tarjeta: superficie redondeada con sombra suave y relleno interno, con sus hijos en vertical. */
    public static PanelRedondeado tarjeta() {
        PanelRedondeado tarjeta = new PanelRedondeado(Tema.SUPERFICIE, Tema.RADIO_TARJETA, true);
        tarjeta.setLayout(new javax.swing.BoxLayout(tarjeta, javax.swing.BoxLayout.Y_AXIS));
        tarjeta.setBorder(new EmptyBorder(Tema.PADDING_TARJETA, Tema.PADDING_TARJETA,
                Tema.PADDING_TARJETA, Tema.PADDING_TARJETA));
        return tarjeta;
    }

    /** Insignia redondeada con un texto corto (estado, grupo, cuenta). */
    public static Chip chip(String texto) {
        return new Chip(texto, Tema.SUPERFICIE_2, Tema.TEXTO_SECUNDARIO);
    }

    // ---- Campos ----

    /** Campo de texto: con estilo y placeholder. */
    public static JTextField campoTexto(String placeholder) {
        JTextField campo = new JTextField();
        estilizarCampo(campo, placeholder);
        return campo;
    }

    /** Campo de contraseña: oculta el contenido. */
    public static JPasswordField campoContrasenia() {
        JPasswordField campo = new JPasswordField();
        estilizarCampo(campo, null);
        return campo;
    }

    private static void estilizarCampo(JTextField campo, String placeholder) {
        campo.setFont(fuente(Font.PLAIN, Tema.TAM_CUERPO));
        if (placeholder != null) {
            campo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        }
        // En reposo solo se ve el relleno; al enfocar, borde de 2 en el color principal (anillo de foco índigo).
        campo.putClientProperty(FlatClientProperties.STYLE,
                "arc:" + Tema.RADIO_CAMPO
                + "; background:" + Tema.hex(Tema.CAMPO_FONDO)
                + "; foreground:" + Tema.hex(Tema.CAMPO_TEXTO)
                + "; caretColor:" + Tema.hex(Tema.CAMPO_TEXTO)
                + "; placeholderForeground:" + Tema.hex(Tema.CAMPO_PLACEHOLDER)
                + "; borderWidth:2"
                + "; borderColor:" + Tema.hex(Tema.CAMPO_FONDO)
                + "; focusedBorderColor:" + Tema.hex(Tema.PRIMARIO)
                + "; focusWidth:0"
                + "; margin:" + Tema.PADDING_CAMPO + "," + Tema.PADDING_CAMPO + ","
                + Tema.PADDING_CAMPO + "," + Tema.PADDING_CAMPO);
        // La altura mínima de control la garantiza el padding: FlatLaf no admite minimumHeight en campos.
    }

    /** Selector: lista desplegable con el aspecto de un campo de texto. */
    public static JComboBox<String> selector() {
        JComboBox<String> selector = new JComboBox<>();
        selector.setFont(fuente(Font.PLAIN, Tema.TAM_CUERPO));
        selector.putClientProperty(FlatClientProperties.STYLE,
                "arc:" + Tema.RADIO_CAMPO
                + "; background:" + Tema.hex(Tema.CAMPO_FONDO)
                + "; foreground:" + Tema.hex(Tema.CAMPO_TEXTO)
                + "; borderWidth:2"
                + "; borderColor:" + Tema.hex(Tema.CAMPO_FONDO)
                + "; focusedBorderColor:" + Tema.hex(Tema.PRIMARIO)
                + "; focusWidth:0"
                + "; buttonBackground:" + Tema.hex(Tema.CAMPO_FONDO)
                + "; buttonArrowColor:" + Tema.hex(Tema.TEXTO_SECUNDARIO)
                + "; padding:" + Tema.PADDING_CAMPO + "," + Tema.PADDING_CAMPO + ","
                + Tema.PADDING_CAMPO + "," + Tema.PADDING_CAMPO);
        return selector;
    }

    /** Marca (o desmarca) un campo con el borde de error. */
    public static void marcarError(JComponent campo, boolean conError) {
        campo.putClientProperty(FlatClientProperties.OUTLINE, conError ? Tema.ERROR : null);
    }

    // ---- Botones ----

    /** Botón primario: relleno índigo, la acción principal de la pantalla. */
    public static JButton botonPrimario(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(fuente(Font.BOLD, Tema.TAM_BOTON));
        boton.setFocusPainted(false);
        boton.putClientProperty(FlatClientProperties.STYLE,
                "arc:" + Tema.RADIO_BOTON
                + "; background:" + Tema.hex(Tema.PRIMARIO)
                + "; foreground:" + Tema.hex(Tema.SOBRE_ACCION)
                + "; hoverBackground:" + Tema.hex(Tema.PRIMARIO_PRESIONADO)
                + "; pressedBackground:" + Tema.hex(Tema.PRIMARIO_PRESIONADO)
                + "; disabledBackground:" + Tema.hex(Tema.mezclar(Tema.PRIMARIO, Tema.SUPERFICIE, 0.55))
                + "; disabledText:" + Tema.hex(Tema.TEXTO_SECUNDARIO)
                + "; borderWidth:0"
                + "; margin:8,22,8,22"
                + "; minimumHeight:" + Tema.ALTURA_CONTROL);
        return boton;
    }

    /** Botón secundario: contorno y superficie, para volver, cancelar o acciones de apoyo. */
    public static JButton botonSecundario(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(fuente(Font.BOLD, Tema.TAM_BOTON));
        boton.setFocusPainted(false);
        boton.putClientProperty(FlatClientProperties.STYLE,
                "arc:" + Tema.RADIO_BOTON
                + "; background:" + Tema.hex(Tema.SUPERFICIE)
                + "; foreground:" + Tema.hex(Tema.TEXTO)
                + "; hoverBackground:" + Tema.hex(Tema.SUPERFICIE_2)
                + "; pressedBackground:" + Tema.hex(Tema.SUPERFICIE_2)
                + "; disabledBackground:" + Tema.hex(Tema.SUPERFICIE)
                + "; disabledText:" + Tema.hex(Tema.TEXTO_SECUNDARIO)
                + "; borderWidth:1"
                + "; borderColor:" + Tema.hex(Tema.BORDE)
                + "; margin:8,20,8,20"
                + "; minimumHeight:" + Tema.ALTURA_CONTROL);
        return boton;
    }

    /** Tarjeta-acción del panel: título en negrita y una línea de descripción, toda la tarjeta es el botón. */
    public static JButton botonTarjeta(String titulo, String descripcion) {
        JButton boton = new JButton("<html><div style='text-align:left'><b>" + escapar(titulo) + "</b><br>"
                + "<font color='" + Tema.hex(Tema.TEXTO_SECUNDARIO) + "'><small>" + escapar(descripcion)
                + "</small></font></div></html>");
        boton.setFont(fuente(Font.PLAIN, Tema.TAM_CUERPO));
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setFocusPainted(false);
        boton.putClientProperty(FlatClientProperties.STYLE,
                "arc:" + Tema.RADIO_TARJETA
                + "; background:" + Tema.hex(Tema.SUPERFICIE)
                + "; foreground:" + Tema.hex(Tema.TEXTO)
                + "; hoverBackground:" + Tema.hex(Tema.SUPERFICIE_2)
                + "; pressedBackground:" + Tema.hex(Tema.SUPERFICIE_2)
                + "; borderWidth:1"
                + "; borderColor:" + Tema.hex(Tema.BORDE)
                + "; margin:16,18,16,18"
                + "; minimumHeight:" + Tema.ALTO_BOTON_CUADRICULA);
        return boton;
    }

    /** Botón de la barra lateral (tema y acerca de): alineado a la izquierda. */
    public static JButton botonLateral(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(fuente(Font.PLAIN, Tema.TAM_CUERPO));
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setFocusPainted(false);
        boton.putClientProperty(FlatClientProperties.STYLE,
                "arc:" + Tema.RADIO_BOTON
                + "; background:" + Tema.hex(Tema.SUPERFICIE)
                + "; foreground:" + Tema.hex(Tema.TEXTO)
                + "; hoverBackground:" + Tema.hex(Tema.SUPERFICIE_2)
                + "; pressedBackground:" + Tema.hex(Tema.SUPERFICIE_2)
                + "; borderWidth:1"
                + "; borderColor:" + Tema.hex(Tema.BORDE)
                + "; margin:8,14,8,14"
                + "; minimumHeight:" + Tema.ALTURA_CONTROL);
        return boton;
    }

    private static String escapar(String texto) {
        return texto == null ? "" : texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
