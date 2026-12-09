package ec.edu.monster.vista;

import ec.edu.monster.vista.estilo.EstilosUi;
import ec.edu.monster.vista.estilo.Tema;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Menú principal (docs/PANTALLAS.md §5.2): saludo · cuadrícula 2 × 2 de operaciones · Cerrar sesión.
 * El saludo es texto grande en negrita, sin contenedor.
 */
public class MenuVista extends VistaBase {

    /** Operaciones del menú, en el orden de la cuadrícula. */
    public enum Opcion {
        DEPOSITO(Textos.OPCION_DEPOSITO),
        RETIRO(Textos.OPCION_RETIRO),
        TRANSFERENCIA(Textos.OPCION_TRANSFERENCIA),
        MOVIMIENTOS(Textos.OPCION_MOVIMIENTOS);

        private final String texto;

        Opcion(String texto) {
            this.texto = texto;
        }
    }

    private final JLabel saludo = new JLabel(" ");
    private final Map<Opcion, JButton> botones = new EnumMap<>(Opcion.class);
    private final JButton cerrarSesion = EstilosUi.botonSecundario(Textos.CERRAR_SESION);

    public MenuVista() {
        super(Tema.ANCHO_CONTENIDO_AMPLIO, Tema.PANEL_SOBRE_IMAGEN);

        saludo.setFont(EstilosUi.fuente(Font.BOLD, Tema.TAM_TITULO_APLICACION));
        saludo.setForeground(Tema.TEXTO);

        JPanel cuadricula = new JPanel(new GridLayout(2, 2, Tema.ESPACIO_BLOQUE, Tema.ESPACIO_BLOQUE));
        cuadricula.setOpaque(false);
        for (Opcion opcion : Opcion.values()) {
            JButton boton = EstilosUi.botonPrimarioGrande(opcion.texto);
            botones.put(opcion, boton);
            cuadricula.add(boton);
        }
        registrar(botones.values().toArray(new JButton[0]));
        registrar(cerrarSesion);

        add(izquierda(saludo));
        add(separacion(Tema.ESPACIO_SECCION));
        add(izquierda(cuadricula));
        add(separacion(Tema.ESPACIO_ACCIONES_SALIDA));
        add(anchoCompleto(cerrarSesion));
    }

    /** Saludo permanente al empleado en sesión. */
    public void mostrarSaludo(String nombre, String paterno) {
        saludo.setText(Textos.saludo(nombre, paterno));
        revalidate();
    }

    public void alElegir(Consumer<Opcion> accion) {
        botones.forEach((opcion, boton) -> boton.addActionListener(e -> accion.accept(opcion)));
    }

    public void alCerrarSesion(Runnable accion) {
        cerrarSesion.addActionListener(e -> accion.run());
    }

    @Override
    public void alMostrar() {
        botones.get(Opcion.DEPOSITO).requestFocusInWindow();
    }
}
