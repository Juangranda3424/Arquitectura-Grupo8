package ec.edu.monster.vista.estilo;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;
import javax.swing.Timer;

/** Indicador de progreso circular e indeterminado, en color índigo. Oculto salvo que esté activo. */
public class IndicadorProgreso extends JComponent {

    private static final int DIAMETRO = 20;
    private static final int GROSOR = 3;

    private int angulo;
    private final Timer reloj = new Timer(40, e -> {
        angulo = (angulo + 14) % 360;
        repaint();
    });

    public IndicadorProgreso() {
        setVisible(false);
        setOpaque(false);
    }

    public void setActivo(boolean activo) {
        setVisible(activo);
        if (activo) {
            reloj.start();
        } else {
            reloj.stop();
        }
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(DIAMETRO, DIAMETRO);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Tema.conAlfa(Tema.primario(), 60));
        g2.setStroke(new BasicStroke(GROSOR, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawOval(GROSOR / 2, GROSOR / 2, DIAMETRO - GROSOR, DIAMETRO - GROSOR);
        g2.setColor(Tema.primario());
        g2.drawArc(GROSOR / 2, GROSOR / 2, DIAMETRO - GROSOR, DIAMETRO - GROSOR, -angulo, 110);
        g2.dispose();
    }
}
