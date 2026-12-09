package ec.edu.monster.vista.estilo;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * Panel plano con esquinas redondeadas (S8: tarjetas de 14 px de radio con sombra suave) y, opcionalmente, un borde de
 * 1 px del color del tema. El relleno se pinta en código, así que no depende del look and feel.
 */
public class PanelRedondeado extends JPanel {

    private final Color relleno;
    private final int radio;
    private final boolean sombra;

    public PanelRedondeado(Color relleno) {
        this(relleno, Tema.RADIO_TARJETA, false);
    }

    /**
     * @param relleno color de la superficie
     * @param radio   radio de las esquinas en píxeles
     * @param sombra  {@code true} para dibujar la sombra suave de las tarjetas
     */
    public PanelRedondeado(Color relleno, int radio, boolean sombra) {
        this.relleno = relleno;
        this.radio = radio;
        this.sombra = sombra;
        setOpaque(false);
    }

    public Color getRelleno() {
        return relleno;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int ancho = getWidth();
        int alto = getHeight();
        int diametro = radio * 2;
        if (sombra) {
            // Dos pasadas de sombra por debajo del borde inferior: suficiente para separar la tarjeta del fondo.
            g2.setColor(Tema.conAlfa(Tema.SOMBRA, Math.max(12, Tema.SOMBRA.getAlpha() / 2)));
            g2.fillRoundRect(2, 3, ancho - 4, alto - 4, diametro, diametro);
            g2.setColor(Tema.SOMBRA);
            g2.fillRoundRect(1, 1, ancho - 2, alto - 4, diametro, diametro);
        }
        g2.setColor(relleno);
        g2.fillRoundRect(0, 0, ancho - (sombra ? 1 : 0), alto - (sombra ? 4 : 0), diametro, diametro);
        g2.setColor(Tema.conAlfa(Tema.BORDE, sombra ? 200 : 255));
        g2.drawRoundRect(0, 0, ancho - (sombra ? 2 : 1), alto - (sombra ? 5 : 1), diametro, diametro);
        g2.dispose();
        super.paintComponent(g);
    }

    /** Ocupa todo el ancho disponible, pero nunca más alto que su contenido. */
    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
