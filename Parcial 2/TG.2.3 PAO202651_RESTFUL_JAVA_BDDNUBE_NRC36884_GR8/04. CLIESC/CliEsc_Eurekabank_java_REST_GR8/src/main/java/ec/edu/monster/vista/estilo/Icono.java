package ec.edu.monster.vista.estilo;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.util.function.Supplier;
import javax.swing.Icon;

/**
 * Iconos vectoriales de la navegación y de los botones, dibujados en código sobre una rejilla de 24 × 24. Se colorean
 * con el tema activo, así que acompañan al modo claro/oscuro sin recursos externos.
 */
public class Icono implements Icon {

    /** Pictogramas disponibles. */
    public enum Forma { PANEL, DEPOSITO, RETIRO, TRANSFERENCIA, LISTA, SOL, LUNA, SALIR, USUARIO }

    private final Forma forma;
    private final int tamano;
    private final Supplier<Color> color;

    public Icono(Forma forma, int tamano, Supplier<Color> color) {
        this.forma = forma;
        this.tamano = tamano;
        this.color = color;
    }

    @Override
    public int getIconWidth() {
        return tamano;
    }

    @Override
    public int getIconHeight() {
        return tamano;
    }

    @Override
    public void paintIcon(Component componente, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);
        double escala = tamano / 24.0;
        g2.scale(escala, escala);
        g2.setColor(color == null ? Tema.textoSuave() : color.get());
        g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        dibujar(g2);
        g2.dispose();
    }

    private void dibujar(Graphics2D g2) {
        switch (forma) {
            case PANEL -> {
                g2.drawRoundRect(3, 3, 18, 18, 5, 5);
                g2.drawLine(9, 3, 9, 21);
                g2.drawLine(3, 9, 9, 9);
            }
            case DEPOSITO -> {
                g2.drawLine(12, 3, 12, 15);
                g2.drawLine(8, 11, 12, 15);
                g2.drawLine(16, 11, 12, 15);
                g2.drawRoundRect(4, 17, 16, 4, 2, 2);
            }
            case RETIRO -> {
                g2.drawLine(12, 15, 12, 3);
                g2.drawLine(8, 7, 12, 3);
                g2.drawLine(16, 7, 12, 3);
                g2.drawRoundRect(4, 17, 16, 4, 2, 2);
            }
            case TRANSFERENCIA -> {
                g2.drawLine(3, 9, 19, 9);
                g2.drawLine(15, 5, 19, 9);
                g2.drawLine(15, 13, 19, 9);
                g2.drawLine(21, 16, 5, 16);
                g2.drawLine(9, 12, 5, 16);
                g2.drawLine(9, 20, 5, 16);
            }
            case LISTA -> {
                g2.fillOval(3, 5, 3, 3);
                g2.fillOval(3, 11, 3, 3);
                g2.fillOval(3, 17, 3, 3);
                g2.drawLine(9, 6, 21, 6);
                g2.drawLine(9, 12, 21, 12);
                g2.drawLine(9, 18, 21, 18);
            }
            case SOL -> {
                g2.draw(new Ellipse2D.Double(8, 8, 8, 8));
                g2.drawLine(12, 2, 12, 5);
                g2.drawLine(12, 19, 12, 22);
                g2.drawLine(2, 12, 5, 12);
                g2.drawLine(19, 12, 22, 12);
                g2.drawLine(5, 5, 7, 7);
                g2.drawLine(17, 17, 19, 19);
                g2.drawLine(19, 5, 17, 7);
                g2.drawLine(7, 17, 5, 19);
            }
            case LUNA -> {
                Area luna = new Area(new Ellipse2D.Double(5, 2, 15, 20));
                luna.subtract(new Area(new Ellipse2D.Double(11, 0, 15, 20)));
                g2.fill(luna);
            }
            case SALIR -> {
                g2.drawLine(11, 3, 4, 3);
                g2.drawLine(4, 3, 4, 21);
                g2.drawLine(4, 21, 11, 21);
                g2.drawLine(13, 12, 22, 12);
                g2.drawLine(18, 8, 22, 12);
                g2.drawLine(18, 16, 22, 12);
            }
            case USUARIO -> {
                g2.draw(new Ellipse2D.Double(8, 3, 8, 8));
                g2.draw(new java.awt.geom.Arc2D.Double(4, 12, 16, 14, 0, 180, java.awt.geom.Arc2D.OPEN));
            }
        }
    }
}
