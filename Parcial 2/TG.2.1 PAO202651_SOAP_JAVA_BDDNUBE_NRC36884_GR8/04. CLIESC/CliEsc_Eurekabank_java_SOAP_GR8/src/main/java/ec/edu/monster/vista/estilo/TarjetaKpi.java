package ec.edu.monster.vista.estilo;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Tarjeta KPI del panel (S8): fondo con degradado índigo → violeta, título pequeño en versalitas, cifra grande y una
 * línea de detalle. Todo el contenido va en blanco porque el degradado es el mismo en los dos modos.
 */
public class TarjetaKpi extends JPanel {

    private final String titulo;
    private final String valor;
    private final String detalle;

    public TarjetaKpi(String titulo, String valor, String detalle) {
        this.titulo = titulo == null ? "" : titulo;
        this.valor = valor == null ? "" : valor;
        this.detalle = detalle == null ? "" : detalle;

        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel rotulo = new JLabel(this.titulo.toUpperCase(java.util.Locale.ROOT));
        rotulo.setFont(EstilosUi.fuente(Font.BOLD, Tema.TAM_MENUDO));
        rotulo.setForeground(Tema.conAlfa(Tema.sobreGradiente(), 210));
        rotulo.setAlignmentX(LEFT_ALIGNMENT);

        JLabel cifra = new JLabel(this.valor);
        cifra.setFont(EstilosUi.fuente(Font.BOLD, 24f));
        cifra.setForeground(Tema.sobreGradiente());
        cifra.setAlignmentX(LEFT_ALIGNMENT);

        JLabel pie = new JLabel(this.detalle);
        pie.setFont(EstilosUi.fuente(Font.PLAIN, Tema.TAM_MENUDO));
        pie.setForeground(Tema.conAlfa(Tema.sobreGradiente(), 215));
        pie.setAlignmentX(LEFT_ALIGNMENT);

        add(rotulo);
        add(javax.swing.Box.createVerticalStrut(4));
        add(cifra);
        add(javax.swing.Box.createVerticalStrut(2));
        add(pie);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension medida = super.getPreferredSize();
        return new Dimension(Math.max(medida.width, 180), Math.max(medida.height, 108));
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, Tema.GRADIENTE_INICIO,
                Math.max(1, getWidth()), Math.max(1, getHeight()), Tema.GRADIENTE_FIN));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), Tema.RADIO_KPI * 2, Tema.RADIO_KPI * 2);
        g2.dispose();
        super.paintComponent(g);
    }
}
