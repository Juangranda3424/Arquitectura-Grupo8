package ec.edu.monster.vista.estilo;

import ec.edu.monster.vista.Textos;
import java.awt.Window;
import javax.swing.SwingUtilities;

/**
 * Botón que alterna el modo claro/oscuro. Al pulsarlo cambia el look and feel, guarda la preferencia con
 * {@link java.util.prefs.Preferences} (lo hace {@link Tema}) y refresca la ventana, así que la pantalla se repinta
 * entera sin reiniciar el cliente.
 */
public class BotonModoTema extends BotonAccion {

    public BotonModoTema() {
        super(Textos.MODO_OSCURO, BotonAccion.Tipo.SECUNDARIO);
        setToolTipText(Textos.CAMBIAR_TEMA);
        addActionListener(e -> alternar());
        actualizar();
    }

    private void alternar() {
        Window ventana = SwingUtilities.getWindowAncestor(this);
        EstilosUi.alternarTema(ventana);
        actualizar();
    }

    @Override
    public void updateUI() {
        super.updateUI();
        if (getText() != null) {
            actualizar();
        }
    }

    /** Texto e icono describen el modo al que se cambia. */
    private void actualizar() {
        boolean oscuro = Tema.esOscuro();
        setText(oscuro ? Textos.MODO_CLARO : Textos.MODO_OSCURO);
        setIcon(new Icono(oscuro ? Icono.Forma.SOL : Icono.Forma.LUNA, 16, Tema::primario));
        setIconTextGap(8);
        repaint();
    }
}
