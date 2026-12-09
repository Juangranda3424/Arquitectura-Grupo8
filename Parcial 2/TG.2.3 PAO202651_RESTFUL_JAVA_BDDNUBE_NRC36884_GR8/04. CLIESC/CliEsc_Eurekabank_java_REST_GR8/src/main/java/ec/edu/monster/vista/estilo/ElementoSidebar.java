package ec.edu.monster.vista.estilo;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Elemento de navegación de la barra lateral: icono y texto, con fondo redondeado y barra índigo cuando la pantalla
 * está seleccionada. Mantiene el comportamiento de un botón (teclado y lector de pantalla incluidos).
 */
public class ElementoSidebar extends JButton {

    private boolean seleccionado;

    public ElementoSidebar(String texto, Icono.Forma forma) {
        super(texto);
        setIcon(new Icono(forma, 18, this::colorTexto));
        setIconTextGap(12);
        setHorizontalAlignment(LEFT);
        setHorizontalTextPosition(SwingConstants.RIGHT);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setBorder(new EmptyBorder(10, 14, 10, 14));
        aplicar();
    }

    @Override
    public void updateUI() {
        super.updateUI();
        aplicar();
    }

    /** Marca el elemento como la pantalla actual. */
    public void setSeleccionado(boolean seleccionado) {
        this.seleccionado = seleccionado;
        aplicar();
        repaint();
    }

    public boolean isSeleccionado() {
        return seleccionado;
    }

    private void aplicar() {
        setFont(EstilosUi.fuente(seleccionado ? Font.BOLD : Font.PLAIN, Tema.TAM_CUERPO));
        setForeground(colorTexto());
        repaint();
    }

    /** Color del texto y del icono según el estado. */
    private Color colorTexto() {
        if (seleccionado) {
            return Tema.primario();
        }
        return getModel() != null && getModel().isRollover() ? Tema.texto() : Tema.textoSuave();
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean encima = getModel() != null && getModel().isRollover();
        if (seleccionado) {
            g2.setColor(Tema.conAlfa(Tema.primario(), Tema.esOscuro() ? 64 : 26));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), Tema.RADIO * 2, Tema.RADIO * 2);
            g2.setColor(Tema.primario());
            g2.fillRoundRect(0, getHeight() / 4, 3, getHeight() / 2, 3, 3);
        } else if (encima) {
            g2.setColor(Tema.conAlfa(Tema.textoSuave(), Tema.esOscuro() ? 40 : 22));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), Tema.RADIO * 2, Tema.RADIO * 2);
        }
        g2.dispose();
        if (!colorTexto().equals(getForeground())) {
            setForeground(colorTexto());
        }
        super.paintComponent(g);
    }
}
