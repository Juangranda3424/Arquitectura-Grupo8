package ec.edu.monster.vista.estilo;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Font;
import javax.swing.JPasswordField;

/** Campo de contraseña con el aspecto de los demás campos y el estilo del tema activo. */
public class CampoClaveTema extends JPasswordField {

    public CampoClaveTema() {
        aplicar();
    }

    @Override
    public void updateUI() {
        super.updateUI();
        aplicar();
    }

    private void aplicar() {
        setFont(EstilosUi.fuente(Font.PLAIN, Tema.TAM_CUERPO));
        putClientProperty(FlatClientProperties.STYLE, EstilosUi.estiloCampo());
    }
}
