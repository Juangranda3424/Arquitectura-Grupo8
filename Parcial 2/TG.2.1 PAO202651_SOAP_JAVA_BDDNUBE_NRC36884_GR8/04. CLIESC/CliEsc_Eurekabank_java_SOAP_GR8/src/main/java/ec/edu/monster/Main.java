package ec.edu.monster;

import ec.edu.monster.vista.Textos;
import ec.edu.monster.vista.estilo.EstilosUi;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Punto de arranque: instala el look and feel con la identidad del Grupo 8 (el modo claro/oscuro guardado) y compone
 * la aplicación. La composición y la navegación viven en {@link Aplicacion}.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::iniciar);
    }

    private static void iniciar() {
        EstilosUi.instalarLookAndFeel();   // antes de crear cualquier componente
        try {
            new Aplicacion().iniciar();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(null, Textos.ERROR_INESPERADO, Textos.NOMBRE_APLICACION,
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}
