package ec.edu.monster.vista.estilo;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.JButton;

/** Botón con el aspecto de la identidad del Grupo 8: primario relleno, secundario con contorno, terciario discreto. */
public class BotonAccion extends JButton {

    /** Jerarquía visual del botón. */
    public enum Tipo { PRIMARIO, SECUNDARIO, TERCIARIO }

    private Tipo tipo;

    public BotonAccion(String texto, Tipo tipo) {
        super(texto);
        this.tipo = tipo == null ? Tipo.PRIMARIO : tipo;
        aplicar();
    }

    @Override
    public void updateUI() {
        super.updateUI();
        aplicar();
    }

    private void aplicar() {
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(EstilosUi.fuente(Font.BOLD, Tema.TAM_BOTON));
        putClientProperty(FlatClientProperties.STYLE, EstilosUi.estiloBoton(tipo == null ? Tipo.PRIMARIO : tipo));
    }
}
