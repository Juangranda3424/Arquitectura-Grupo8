package ec.edu.monster.vista.estilo;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Fondo decorativo vectorial de la marca (antes era una imagen de fondo del Grupo 10): degradado índigo → violeta con
 * círculos translúcidos y la «E» de Eurekabank como marca de agua. Se usa en la mitad izquierda de la pantalla de
 * acceso y admite contenido encima.
 */
public class PanelImagen extends JPanel {

    public PanelImagen() {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(40, 40, 40, 40));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, Tema.degradadoInicio(), getWidth(), getHeight(), Tema.degradadoFin()));
        g2.fillRect(0, 0, getWidth(), getHeight());

        int ancho = getWidth();
        int alto = getHeight();
        g2.setColor(new Color(255, 255, 255, 26));
        g2.fillOval(Math.round(ancho * 0.55f), -Math.round(alto * 0.15f), Math.round(ancho * 0.75f), Math.round(ancho * 0.75f));
        g2.setColor(new Color(255, 255, 255, 18));
        g2.fillOval(-Math.round(ancho * 0.30f), Math.round(alto * 0.55f), Math.round(ancho * 0.85f), Math.round(ancho * 0.85f));

        // Marca de agua: la «E» del logotipo, muy tenue, abajo a la derecha.
        int lado = Math.round(Math.min(ancho, alto) * 0.55f);
        g2.setFont(EstilosUi.fuente(Font.BOLD, lado));
        FontMetrics medidas = g2.getFontMetrics();
        g2.setColor(new Color(255, 255, 255, 30));
        g2.drawString("E", ancho - medidas.stringWidth("E") - Math.round(lado * 0.18f),
                alto - Math.round(lado * 0.18f));
        g2.dispose();
        super.paintComponent(g);
    }
}
