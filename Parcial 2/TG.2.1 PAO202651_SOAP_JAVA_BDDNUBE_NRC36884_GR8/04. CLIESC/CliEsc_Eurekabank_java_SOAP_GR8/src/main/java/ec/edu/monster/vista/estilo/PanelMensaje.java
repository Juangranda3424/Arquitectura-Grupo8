package ec.edu.monster.vista.estilo;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Panel de mensaje: oculto hasta que haya contenido, con el fondo teñido del color del estado (error o éxito) y una
 * barra de {@link Tema#BARRA_ESTADO} a la izquierda que refuerza el estado. El texto se entiende sin el color.
 */
public class PanelMensaje extends JPanel {

    private static final int ANCHO_TEXTO = Tema.ANCHO_COLUMNA - 2 * Tema.PADDING_PANEL_MENSAJE - Tema.BARRA_ESTADO - 8;

    private final JLabel etiqueta = new JLabel();
    private Color acento = Tema.ERROR;
    private String texto = "";
    private boolean resultado;

    public PanelMensaje() {
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(Tema.PADDING_PANEL_MENSAJE, Tema.PADDING_PANEL_MENSAJE + Tema.BARRA_ESTADO,
                Tema.PADDING_PANEL_MENSAJE, Tema.PADDING_PANEL_MENSAJE));
        etiqueta.setForeground(Tema.TEXTO);
        etiqueta.setFont(EstilosUi.fuente(Font.PLAIN, Tema.TAM_MENSAJE));
        add(etiqueta, BorderLayout.CENTER);
        setVisible(false);
    }

    public void mostrarError(String mensaje) {
        resultado = false;
        mostrar(mensaje, Tema.ERROR);
    }

    public void mostrarExito(String mensaje) {
        resultado = false;
        mostrar(mensaje, Tema.EXITO);
    }

    /** Resultado: tamaño de resultado, centrado, altura mínima 72. */
    public void mostrarResultado(String mensaje) {
        resultado = true;
        mostrar(mensaje, Tema.EXITO);
    }

    public void ocultar() {
        texto = "";
        setVisible(false);
    }

    /** Texto plano que se está mostrando (vacío si el panel está oculto). */
    public String getTexto() {
        return texto;
    }

    private void mostrar(String mensaje, Color color) {
        texto = mensaje == null ? "" : mensaje;
        acento = color;
        etiqueta.setFont(EstilosUi.fuente(resultado ? Font.BOLD : Font.PLAIN,
                resultado ? Tema.TAM_RESULTADO : Tema.TAM_MENSAJE));
        // El resultado es una línea corta: texto plano centrado. Los mensajes pueden ser largos: HTML con ancho fijo.
        etiqueta.setHorizontalAlignment(resultado ? javax.swing.SwingConstants.CENTER : javax.swing.SwingConstants.LEFT);
        etiqueta.setText(resultado ? texto
                : "<html><body style='width:" + EstilosUi.anchoHtml(ANCHO_TEXTO) + "px'>"
                + escaparHtml(texto) + "</body></html>");
        setVisible(true);
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension medida = super.getPreferredSize();
        return resultado ? new Dimension(medida.width, Math.max(medida.height, 72)) : medida;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int diametro = Tema.RADIO_CAMPO * 2;
        g2.setColor(Tema.mezclar(acento, Tema.SUPERFICIE, 0.12));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), diametro, diametro);
        g2.setColor(Tema.mezclar(acento, Tema.SUPERFICIE, 0.35));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, diametro, diametro);
        g2.clip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), diametro, diametro));
        g2.setColor(acento);
        g2.fillRect(0, 0, Tema.BARRA_ESTADO, getHeight());
        g2.dispose();
        super.paintComponent(g);
    }

    /** Los mensajes llegan del servidor: se escapan antes de incrustarlos en HTML. */
    static String escaparHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
