package ec.edu.monster.vista.estilo;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * Insignia redondeada con un texto corto: estado de la sesión, grupo, cuenta. Se pinta en código para conservar el
 * radio y el color del tema.
 */
public class Chip extends JComponent {

    private static final int PADDING_HORIZONTAL = 12;
    private static final int PADDING_VERTICAL = 5;
    private static final int RADIO = 999;

    private final String texto;
    private final Color fondo;
    private final Color color;

    public Chip(String texto, Color fondo, Color color) {
        this.texto = texto == null ? "" : texto;
        this.fondo = fondo;
        this.color = color;
        setOpaque(false);
        setFont(EstilosUi.fuente(Font.BOLD, Tema.TAM_MENUDO));
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics medidas = getFontMetrics(getFont());
        return new Dimension(medidas.stringWidth(texto) + 2 * PADDING_HORIZONTAL,
                medidas.getHeight() + 2 * PADDING_VERTICAL);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(fondo);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), RADIO, RADIO);
        g2.setFont(getFont());
        g2.setColor(color);
        FontMetrics medidas = g2.getFontMetrics();
        int x = (getWidth() - medidas.stringWidth(texto)) / 2;
        int y = (getHeight() - medidas.getHeight()) / 2 + medidas.getAscent();
        g2.drawString(texto, x, y);
        g2.dispose();
    }
}
