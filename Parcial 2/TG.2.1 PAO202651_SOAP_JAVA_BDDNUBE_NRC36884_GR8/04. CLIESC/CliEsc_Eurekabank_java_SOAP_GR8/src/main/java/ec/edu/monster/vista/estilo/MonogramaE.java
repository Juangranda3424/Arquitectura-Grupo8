package ec.edu.monster.vista.estilo;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * Logotipo vectorial del Grupo 8 (S8): la letra «E» en blanco dentro de un cuadrado redondeado con degradado
 * índigo → violeta. Se dibuja en código, sin imágenes ni archivos.
 */
public class MonogramaE extends JComponent {

    private static final String LETRA = "E";

    private final int tamano;

    public MonogramaE(int tamano) {
        this.tamano = tamano;
        setOpaque(false);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(tamano, tamano);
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
        int lado = Math.min(getWidth(), getHeight());
        int radio = Math.max(6, lado / 4);
        g2.setPaint(new GradientPaint(0, 0, Tema.GRADIENTE_INICIO, lado, lado, Tema.GRADIENTE_FIN));
        g2.fillRoundRect(0, 0, lado, lado, radio, radio);

        g2.setColor(Tema.sobreGradiente());
        g2.setFont(EstilosUi.fuente(Font.BOLD, lado * 0.58f));
        FontMetrics medidas = g2.getFontMetrics();
        int x = (lado - medidas.stringWidth(LETRA)) / 2;
        int y = (lado - medidas.getHeight()) / 2 + medidas.getAscent();
        g2.drawString(LETRA, x, y);
        g2.dispose();
    }
}
