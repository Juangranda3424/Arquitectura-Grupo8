package ec.edu.monster.vista.estilo;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** Panel relleno con el degradado de marca (índigo → violeta); sirve de cabecera o de panel lateral de bienvenida. */
public class PanelDegradado extends JPanel {

    private final int radio;
    private final boolean diagonal;

    public PanelDegradado() {
        this(0, true);
    }

    public PanelDegradado(int radio, boolean diagonal) {
        this.radio = radio;
        this.diagonal = diagonal;
        setOpaque(false);
    }

    public PanelDegradado(LayoutManager disposicion, int radio, boolean diagonal) {
        super(disposicion);
        this.radio = radio;
        this.diagonal = diagonal;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color inicio = Tema.degradadoInicio();
        Color fin = Tema.degradadoFin();
        g2.setPaint(new GradientPaint(0, 0, inicio, diagonal ? getWidth() : 0, diagonal ? getHeight() : getHeight(), fin));
        if (radio > 0) {
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radio * 2, radio * 2);
        } else {
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
