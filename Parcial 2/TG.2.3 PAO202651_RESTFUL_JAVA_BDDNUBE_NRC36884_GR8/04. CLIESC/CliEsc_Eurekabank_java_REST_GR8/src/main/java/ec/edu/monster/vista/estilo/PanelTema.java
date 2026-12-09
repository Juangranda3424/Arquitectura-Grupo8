package ec.edu.monster.vista.estilo;

import java.awt.Color;
import java.awt.LayoutManager;
import java.util.function.Supplier;
import javax.swing.JPanel;

/** Panel opaco cuyo fondo se vuelve a pedir al tema cuando cambia el modo claro/oscuro. */
public class PanelTema extends JPanel {

    private Supplier<Color> color;

    public PanelTema(Supplier<Color> color) {
        this.color = color;
        aplicar();
    }

    public PanelTema(Supplier<Color> color, LayoutManager disposicion) {
        super(disposicion);
        this.color = color;
        aplicar();
    }

    @Override
    public void updateUI() {
        super.updateUI();
        aplicar();
    }

    private void aplicar() {
        if (color != null) {
            setOpaque(true);
            setBackground(color.get());
            repaint();
        }
    }
}
