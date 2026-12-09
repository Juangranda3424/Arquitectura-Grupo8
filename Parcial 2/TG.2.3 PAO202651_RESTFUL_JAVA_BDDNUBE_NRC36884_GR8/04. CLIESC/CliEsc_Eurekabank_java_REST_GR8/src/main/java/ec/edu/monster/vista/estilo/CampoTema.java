package ec.edu.monster.vista.estilo;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Font;
import javax.swing.JTextField;

/**
 * Campo de texto con el aspecto de la identidad del Grupo 8 (radio 10, anillo de foco índigo). El estilo se vuelve a
 * aplicar cuando cambia el modo claro/oscuro.
 */
public class CampoTema extends JTextField {

    private String placeholder;

    public CampoTema(String placeholder) {
        this.placeholder = placeholder;
        aplicar();
    }

    @Override
    public void updateUI() {
        super.updateUI();
        aplicar();
    }

    private void aplicar() {
        setFont(EstilosUi.fuente(Font.PLAIN, Tema.TAM_CUERPO));
        if (placeholder != null) {
            putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        }
        putClientProperty(FlatClientProperties.STYLE, EstilosUi.estiloCampo());
    }
}
