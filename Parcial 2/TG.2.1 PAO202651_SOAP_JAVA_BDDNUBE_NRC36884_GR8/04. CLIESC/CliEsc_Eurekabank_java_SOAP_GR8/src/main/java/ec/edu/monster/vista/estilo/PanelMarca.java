package ec.edu.monster.vista.estilo;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Panel de marca de la pantalla de acceso (S8: pantalla dividida). Fondo con degradado índigo → violeta, el monograma
 * «E», el nombre de la aplicación, el subtítulo del grupo y sus integrantes.
 */
public class PanelMarca extends JPanel {

    public PanelMarca(String nombre, String subtitulo, String miembros) {
        setOpaque(false);
        setLayout(new GridBagLayout());
        setPreferredSize(new Dimension(Tema.ANCHO_PANEL_MARCA, 0));

        JPanel columna = new JPanel();
        columna.setOpaque(false);
        columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));

        MonogramaE monograma = new MonogramaE(76);
        monograma.setAlignmentX(LEFT_ALIGNMENT);
        columna.add(monograma);
        columna.add(Box.createVerticalStrut(22));

        JLabel titulo = new JLabel(nombre);
        titulo.setFont(EstilosUi.fuente(Font.BOLD, Tema.TAM_TITULO_APLICACION));
        titulo.setForeground(Tema.sobreGradiente());
        titulo.setAlignmentX(LEFT_ALIGNMENT);
        columna.add(titulo);

        JLabel linea = new JLabel(subtitulo);
        linea.setFont(EstilosUi.fuente(Font.PLAIN, Tema.TAM_CUERPO));
        linea.setForeground(Tema.conAlfa(Tema.sobreGradiente(), 215));
        linea.setAlignmentX(LEFT_ALIGNMENT);
        columna.add(linea);
        columna.add(Box.createVerticalStrut(28));

        JLabel autores = new JLabel(miembros);
        autores.setFont(EstilosUi.fuente(Font.BOLD, Tema.TAM_MENSAJE));
        autores.setForeground(Tema.conAlfa(Tema.sobreGradiente(), 235));
        autores.setAlignmentX(LEFT_ALIGNMENT);
        columna.add(autores);

        add(columna);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, Tema.GRADIENTE_INICIO, getWidth(), getHeight(), Tema.GRADIENTE_FIN));
        g2.fillRect(0, 0, getWidth(), getHeight());
        // Círculos decorativos translúcidos: profundidad sin imágenes.
        g2.setColor(Tema.conAlfa(Tema.sobreGradiente(), 18));
        int diametro = Math.max(getWidth(), getHeight()) / 2;
        g2.fillOval(-diametro / 3, getHeight() - diametro, diametro, diametro);
        g2.fillOval(getWidth() - diametro / 2, -diametro / 3, diametro, diametro);
        g2.dispose();
        super.paintComponent(g);
    }
}
