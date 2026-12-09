package ec.edu.monster.vista.estilo;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Tarjeta de indicador (KPI/balance) con el degradado de marca: rótulo, valor grande y detalle, todo en blanco. Se usa
 * en el panel principal para resumir la sesión y las operaciones disponibles.
 */
public class TarjetaKpi extends JPanel {

    private static final int ALTO = 118;

    public TarjetaKpi(String rotulo, String valor, String detalle) {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(18, 20, 18, 20));

        EtiquetaTema etiqueta = new EtiquetaTema(rotulo, java.awt.Font.BOLD, Tema.TAM_ETIQUETA,
                () -> new Color(255, 255, 255, 205));
        EtiquetaTema numero = new EtiquetaTema(valor, java.awt.Font.BOLD, Tema.TAM_KPI, () -> Color.WHITE);
        EtiquetaTema pie = new EtiquetaTema(detalle, java.awt.Font.PLAIN, Tema.TAM_ETIQUETA,
                () -> new Color(255, 255, 255, 180));
        etiqueta.setAlignmentX(LEFT_ALIGNMENT);
        numero.setAlignmentX(LEFT_ALIGNMENT);
        pie.setAlignmentX(LEFT_ALIGNMENT);

        add(etiqueta);
        add(javax.swing.Box.createVerticalStrut(6));
        add(numero);
        add(javax.swing.Box.createVerticalStrut(4));
        add(pie);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(220, Math.max(ALTO, d.height));
    }

    @Override
    public Dimension getMaximumSize() {
        Dimension d = super.getMaximumSize();
        return new Dimension(d.width, Math.max(ALTO, getPreferredSize().height));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int arco = Tema.RADIO_TARJETA * 2;
        g2.setPaint(new GradientPaint(0, 0, Tema.degradadoInicio(), getWidth(), getHeight(), Tema.degradadoFin()));
        g2.fillRoundRect(0, 0, getWidth(), getHeight() - 1, arco, arco);
        // Dos círculos translúcidos de adorno.
        g2.setColor(new Color(255, 255, 255, 30));
        g2.fillOval(getWidth() - 78, -34, 120, 120);
        g2.setColor(new Color(255, 255, 255, 18));
        g2.fillOval(getWidth() - 120, 42, 150, 150);
        g2.dispose();
        super.paintComponent(g);
    }
}
