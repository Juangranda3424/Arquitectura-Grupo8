package ec.edu.monster.vista.estilo;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Tarjeta de resultado: resume el cambio de un valor (depósito, retiro o cada lado de una transferencia). Superficie
 * redondeada del tema, monto con signo (verde si suma, rojo si resta), variación, un divisor y el pie a la derecha.
 * Recibe los textos ya preparados: no conoce el dominio ni el formato de los importes.
 */
public class TarjetaResultado extends JPanel {

    private static final int ANCHO_TEXTO = Tema.ANCHO_TARJETA - 2 * Tema.PADDING_TARJETA;

    public TarjetaResultado(String titulo, boolean suma, String monto, String variacion, String pie) {
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(Tema.PADDING_TARJETA, Tema.PADDING_TARJETA,
                Tema.PADDING_TARJETA, Tema.PADDING_TARJETA));

        JPanel cuerpo = new JPanel();
        cuerpo.setOpaque(false);
        cuerpo.setLayout(new BoxLayout(cuerpo, BoxLayout.Y_AXIS));
        if (titulo != null && !titulo.isBlank()) {
            Pastilla.Tono tono = suma ? Pastilla.Tono.EXITO : Pastilla.Tono.ADVERTENCIA;
            JPanel filaTitulo = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
            filaTitulo.setOpaque(false);
            filaTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
            filaTitulo.add(new Pastilla(titulo, tono));
            cuerpo.add(filaTitulo);
            cuerpo.add(javax.swing.Box.createVerticalStrut(10));
        }
        JLabel importe = texto(monto, Tema.TAM_TITULO_PANTALLA, Font.BOLD,
                suma ? Tema.exitoTexto() : Tema.errorTexto(), false);
        importe.setBorder(new EmptyBorder(0, 0, 8, 0));
        cuerpo.add(importe);
        cuerpo.add(texto(variacion, Tema.TAM_CUERPO, Font.PLAIN, Tema.textoSuave(), false));
        add(cuerpo, BorderLayout.CENTER);

        JPanel piePanel = new JPanel(new BorderLayout());
        piePanel.setOpaque(false);
        piePanel.setBorder(new EmptyBorder(14, 0, 0, 0));
        JPanel divisor = new JPanel();
        divisor.setBackground(Tema.borde());
        divisor.setPreferredSize(new Dimension(0, 1));
        piePanel.add(divisor, BorderLayout.NORTH);
        JLabel piePagina = new JLabel(pie, SwingConstants.RIGHT);
        piePagina.setFont(EstilosUi.fuente(Font.PLAIN, Tema.TAM_MENSAJE));
        piePagina.setForeground(Tema.textoSuave());
        piePagina.setBorder(new EmptyBorder(8, 0, 0, 0));
        piePanel.add(piePagina, BorderLayout.CENTER);
        add(piePanel, BorderLayout.SOUTH);
    }

    /** Texto con ajuste de línea al ancho útil de la tarjeta. */
    private static JLabel texto(String contenido, float tamano, int estilo, Color color, boolean centrado) {
        String alineacion = centrado ? "center" : "left";
        JLabel etiqueta = new JLabel("<html><div style='width:" + EstilosUi.anchoHtml(ANCHO_TEXTO)
                + "px; text-align:" + alineacion + "'>" + escapar(contenido) + "</div></html>",
                centrado ? SwingConstants.CENTER : SwingConstants.LEFT);
        etiqueta.setFont(EstilosUi.fuente(estilo, tamano));
        etiqueta.setForeground(color);
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);
        return etiqueta;
    }

    private static String escapar(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int arco = Tema.RADIO_TARJETA * 2;
        g2.setColor(Tema.superficie2());
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arco, arco);
        g2.setColor(Tema.borde());
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 2, arco, arco);
        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(Tema.ANCHO_TARJETA, super.getPreferredSize().height);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }
}
