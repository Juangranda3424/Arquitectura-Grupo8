package ec.edu.monster.vista.estilo;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.util.function.Supplier;
import javax.swing.JPanel;

/**
 * Panel plano con esquinas redondeadas. El relleno se pide al tema en cada repintado, así que sigue el modo
 * claro/oscuro; lo usan la tabla, los mensajes de estado y los encabezados.
 */
public class PanelRedondeado extends JPanel {

    private Supplier<Color> relleno;
    private boolean conBorde;
    private int radio;

    public PanelRedondeado(Supplier<Color> relleno) {
        this(relleno, Tema.RADIO_TARJETA, false);
    }

    public PanelRedondeado(Supplier<Color> relleno, int radio, boolean conBorde) {
        this.relleno = relleno;
        this.radio = radio;
        this.conBorde = conBorde;
        setOpaque(false);
    }

    public PanelRedondeado(Supplier<Color> relleno, LayoutManager disposicion) {
        super(disposicion);
        this.relleno = relleno;
        this.radio = Tema.RADIO_TARJETA;
        setOpaque(false);
    }

    /** Activa el contorno de 1 px del tema. */
    public void setConBorde(boolean conBorde) {
        this.conBorde = conBorde;
        repaint();
    }

    @Override
    public void updateUI() {
        super.updateUI();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(relleno == null ? Tema.superficie() : relleno.get());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radio * 2, radio * 2);
        if (conBorde) {
            g2.setColor(Tema.borde());
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radio * 2, radio * 2);
        }
        g2.dispose();
        super.paintComponent(g);
    }

    /** Ocupa todo el ancho disponible, pero nunca más alto que su contenido. */
    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
