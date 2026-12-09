package ec.edu.monster.vista.estilo;

import java.awt.BasicStroke;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Tarjeta de contenido de la identidad del Grupo 8: superficie redondeada (radio 16) con contorno suave y una sombra
 * discreta. Es el contenedor de los formularios, de la tabla y de los resultados de cada pantalla.
 */
public class Tarjeta extends JPanel {

    private final int radio;

    public Tarjeta() {
        this(new java.awt.BorderLayout(), Tema.RADIO_TARJETA);
    }

    public Tarjeta(LayoutManager disposicion) {
        this(disposicion, Tema.RADIO_TARJETA);
    }

    public Tarjeta(LayoutManager disposicion, int radio) {
        super(disposicion);
        this.radio = radio;
        setOpaque(false);
        setBorder(new EmptyBorder(Tema.PADDING_TARJETA, Tema.PADDING_TARJETA,
                Tema.PADDING_TARJETA, Tema.PADDING_TARJETA));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int arco = radio * 2;
        // Sombra: dos trazos desplazados con poca opacidad (barato de pintar).
        g2.setColor(Tema.sombra());
        g2.fillRoundRect(0, 2, getWidth() - 1, getHeight() - 2, arco, arco);
        g2.setColor(Tema.superficie());
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 3, arco, arco);
        g2.setColor(Tema.borde());
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 3, arco, arco);
        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    public void updateUI() {
        super.updateUI();
        repaint();
    }
}
