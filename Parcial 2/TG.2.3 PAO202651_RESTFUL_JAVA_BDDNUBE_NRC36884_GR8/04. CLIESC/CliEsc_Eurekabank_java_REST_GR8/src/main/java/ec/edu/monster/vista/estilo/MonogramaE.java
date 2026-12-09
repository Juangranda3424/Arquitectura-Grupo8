package ec.edu.monster.vista.estilo;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * Logotipo vectorial del Grupo 8: la letra «E» de EurekaBank en blanco dentro de un cuadrado redondeado con degradado
 * índigo → violeta. Se dibuja en código (sin imágenes), así que escala a cualquier tamaño y sigue el modo activo.
 */
public class MonogramaE extends JComponent {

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
    public Dimension getMinimumSize() {
        return getPreferredSize();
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

        int lado = Math.min(Math.min(getWidth(), getHeight()), tamano);
        int x = (getWidth() - lado) / 2;
        int y = (getHeight() - lado) / 2;
        int arco = Math.round(lado * 0.30f);

        g2.setPaint(new GradientPaint(x, y, Tema.degradadoInicio(), x + lado, y + lado, Tema.degradadoFin()));
        g2.fillRoundRect(x, y, lado, lado, arco, arco);

        // Brillo superior sutil, para que el cuadrado no se vea plano.
        g2.setColor(new Color(255, 255, 255, 36));
        g2.fillRoundRect(x, y, lado, Math.round(lado * 0.45f), arco, arco);

        Font fuente = EstilosUi.fuente(Font.BOLD, Math.round(lado * 0.58f));
        g2.setFont(fuente);
        FontMetrics medidas = g2.getFontMetrics();
        String letra = "E";
        int textoX = x + (lado - medidas.stringWidth(letra)) / 2;
        int textoY = y + (lado - medidas.getHeight()) / 2 + medidas.getAscent();
        g2.setColor(Color.WHITE);
        g2.drawString(letra, textoX, textoY);
        g2.dispose();
    }
}
