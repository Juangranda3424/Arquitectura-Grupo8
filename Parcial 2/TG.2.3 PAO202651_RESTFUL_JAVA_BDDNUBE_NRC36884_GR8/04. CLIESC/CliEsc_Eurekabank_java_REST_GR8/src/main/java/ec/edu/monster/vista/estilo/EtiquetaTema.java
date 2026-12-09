package ec.edu.monster.vista.estilo;

import java.awt.Color;
import java.awt.Font;
import java.util.function.Supplier;
import javax.swing.JLabel;

/**
 * Etiqueta de texto cuyo color se vuelve a pedir al tema cada vez que cambia el modo claro/oscuro, así que no hace
 * falta recrear la pantalla al alternar el tema.
 */
public class EtiquetaTema extends JLabel {

    private Supplier<Color> color;

    public EtiquetaTema(String texto) {
        super(texto);
    }

    /**
     * @param estiloFuente estilo de la fuente ({@code Font.BOLD}, {@code Font.PLAIN}…)
     * @param tamano       tamaño en puntos
     * @param color        color del tema que se aplica ahora y en cada cambio de modo
     */
    public EtiquetaTema(String texto, int estiloFuente, float tamano, Supplier<Color> color) {
        super(texto);
        this.color = color;
        setFont(EstilosUi.fuente(estiloFuente, tamano));
        setOpaque(false);
        setForeground(color.get());
    }

    @Override
    public void updateUI() {
        super.updateUI();
        if (color != null) {
            setForeground(color.get());
        }
    }
}
