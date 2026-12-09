package ec.edu.monster.vista.estilo;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;

/**
 * Etiqueta en forma de píldora, para estados: sesión activa, ingreso/salida, tipo de resultado. El texto se entiende
 * sin el color; el color solo refuerza el significado.
 */
public class Pastilla extends JLabel {

    /** Significado de la píldora. */
    public enum Tono { MARCA, EXITO, ERROR, ADVERTENCIA, NEUTRA }

    private final Tono tono;

    public Pastilla(String texto, Tono tono) {
        super(texto);
        this.tono = tono == null ? Tono.NEUTRA : tono;
        setOpaque(false);
        setFont(EstilosUi.fuente(Font.BOLD, Tema.TAM_ETIQUETA));
        setBorder(new EmptyBorder(4, 10, 4, 10));
        setForeground(colorTexto(this.tono));
    }

    public Tono getTono() {
        return tono;
    }

    @Override
    public void updateUI() {
        super.updateUI();
        if (tono != null) {
            setFont(EstilosUi.fuente(Font.BOLD, Tema.TAM_ETIQUETA));
            setForeground(colorTexto(tono));
        }
    }

    /** Color de fondo de una píldora del tono indicado. */
    public static Color fondo(Tono tono) {
        return switch (tono) {
            case MARCA -> Tema.conAlfa(Tema.primario(), Tema.esOscuro() ? 70 : 34);
            case EXITO -> Tema.conAlfa(Tema.exito(), Tema.esOscuro() ? 70 : 40);
            case ERROR -> Tema.conAlfa(Tema.error(), Tema.esOscuro() ? 70 : 40);
            case ADVERTENCIA -> Tema.conAlfa(Tema.advertencia(), Tema.esOscuro() ? 80 : 48);
            case NEUTRA -> Tema.superficie2();
        };
    }

    /** Color del texto de una píldora del tono indicado. */
    public static Color colorTexto(Tono tono) {
        return switch (tono) {
            case MARCA -> Tema.primario();
            case EXITO -> Tema.exitoTexto();
            case ERROR -> Tema.errorTexto();
            case ADVERTENCIA -> Tema.advertenciaTexto();
            case NEUTRA -> Tema.textoSuave();
        };
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fondo(tono));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.dispose();
        if (!colorTexto(tono).equals(getForeground())) {
            setForeground(colorTexto(tono));
        }
        super.paintComponent(g);
    }

    @Override
    public java.awt.Dimension getMaximumSize() {
        return getPreferredSize();
    }
}
