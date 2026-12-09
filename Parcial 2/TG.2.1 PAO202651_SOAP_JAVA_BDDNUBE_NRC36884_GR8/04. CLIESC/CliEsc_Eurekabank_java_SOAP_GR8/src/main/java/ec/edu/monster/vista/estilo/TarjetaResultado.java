package ec.edu.monster.vista.estilo;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Tarjeta de resultado: resume el cambio de un valor. Superficie del tema con sombra suave, monto con signo (verde si
 * suma, rojo si resta), la variación de saldo, un divisor y el pie a la derecha. Recibe los textos ya preparados: no
 * conoce el dominio ni el formato de los importes.
 */
public class TarjetaResultado extends PanelRedondeado {

    private static final int ANCHO_TEXTO = Tema.ANCHO_TARJETA - 2 * Tema.PADDING_TARJETA;

    public TarjetaResultado(String titulo, boolean suma, String monto, String variacion, String pie) {
        super(Tema.SUPERFICIE, Tema.RADIO_TARJETA, true);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(Tema.PADDING_TARJETA, Tema.PADDING_TARJETA,
                Tema.PADDING_TARJETA, Tema.PADDING_TARJETA));

        JPanel cuerpo = new JPanel();
        cuerpo.setOpaque(false);
        cuerpo.setLayout(new BoxLayout(cuerpo, BoxLayout.Y_AXIS));
        if (titulo != null && !titulo.isBlank()) {
            JLabel encabezado = new JLabel(titulo, SwingConstants.CENTER);
            encabezado.setFont(EstilosUi.fuente(Font.BOLD, Tema.TAM_MENUDO));
            encabezado.setForeground(Tema.TEXTO_SECUNDARIO);
            encabezado.setAlignmentX(Component.LEFT_ALIGNMENT);
            Dimension tamano = new Dimension(ANCHO_TEXTO, encabezado.getPreferredSize().height + 4);
            encabezado.setPreferredSize(tamano);   // ocupa todo el ancho útil para centrar el texto
            encabezado.setMaximumSize(tamano);
            cuerpo.add(encabezado);
        }
        JLabel importe = texto(monto, 24f, Font.BOLD, suma ? Tema.EXITO : Tema.ERROR);
        importe.setBorder(new EmptyBorder(6, 0, 6, 0));
        cuerpo.add(importe);
        cuerpo.add(texto(variacion, Tema.TAM_CUERPO, Font.PLAIN, Tema.TEXTO));
        add(cuerpo, BorderLayout.CENTER);

        JPanel piePanel = new JPanel(new BorderLayout());
        piePanel.setOpaque(false);
        piePanel.setBorder(new EmptyBorder(12, 0, 0, 0));
        JPanel divisor = new JPanel();
        divisor.setBackground(Tema.BORDE);
        divisor.setPreferredSize(new Dimension(0, 1));
        piePanel.add(divisor, BorderLayout.NORTH);
        JLabel piePagina = new JLabel(pie, SwingConstants.RIGHT);
        piePagina.setFont(EstilosUi.fuente(Font.PLAIN, Tema.TAM_MENSAJE));
        piePagina.setForeground(Tema.TEXTO_SECUNDARIO);
        piePagina.setBorder(new EmptyBorder(8, 0, 0, 0));
        piePanel.add(piePagina, BorderLayout.CENTER);
        add(piePanel, BorderLayout.SOUTH);
    }

    /** Texto con ajuste de línea al ancho útil de la tarjeta, alineado a la izquierda. */
    private static JLabel texto(String contenido, float tamano, int estilo, Color color) {
        JLabel etiqueta = new JLabel("<html><div style='width:" + EstilosUi.anchoHtml(ANCHO_TEXTO) + "px; text-align:left'>"
                + escapar(contenido) + "</div></html>", SwingConstants.LEFT);
        etiqueta.setFont(EstilosUi.fuente(estilo, tamano));
        etiqueta.setForeground(color);
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);
        return etiqueta;
    }

    private static String escapar(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(Tema.ANCHO_TARJETA, super.getPreferredSize().height);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }
}
