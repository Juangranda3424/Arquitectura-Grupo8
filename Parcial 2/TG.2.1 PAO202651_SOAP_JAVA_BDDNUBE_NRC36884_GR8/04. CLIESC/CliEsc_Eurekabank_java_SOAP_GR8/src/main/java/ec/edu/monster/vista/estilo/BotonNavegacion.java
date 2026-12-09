package ec.edu.monster.vista.estilo;

import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Elemento de navegación de la barra lateral: se pinta en código para que el estado elegido (índigo relleno) y el
 * hover no dependan de cadenas de estilo del look and feel.
 */
public class BotonNavegacion extends JToggleButton {

    public BotonNavegacion(String texto) {
        super(texto);
        setFont(EstilosUi.fuente(java.awt.Font.BOLD, Tema.TAM_CUERPO));
        setHorizontalAlignment(SwingConstants.LEFT);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(10, 14, 10, 14));
        setForeground(Tema.TEXTO_SECUNDARIO);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (isSelected()) {
            g2.setColor(Tema.PRIMARIO);
        } else if (getModel().isRollover()) {
            g2.setColor(Tema.SUPERFICIE_2);
        } else {
            g2.setColor(Tema.SUPERFICIE);
        }
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), Tema.RADIO_BOTON * 2, Tema.RADIO_BOTON * 2);
        g2.dispose();
        setForeground(isSelected() ? Tema.SOBRE_ACCION : Tema.TEXTO_SECUNDARIO);
        super.paintComponent(g);
    }
}
