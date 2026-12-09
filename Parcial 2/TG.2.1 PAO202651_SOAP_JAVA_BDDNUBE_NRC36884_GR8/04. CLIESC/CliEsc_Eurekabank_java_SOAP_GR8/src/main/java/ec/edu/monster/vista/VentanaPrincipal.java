package ec.edu.monster.vista;

import ec.edu.monster.vista.estilo.BotonNavegacion;
import ec.edu.monster.vista.estilo.Chip;
import ec.edu.monster.vista.estilo.EstilosUi;
import ec.edu.monster.vista.estilo.MonogramaE;
import ec.edu.monster.vista.estilo.PanelMarca;
import ec.edu.monster.vista.estilo.Tema;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/**
 * Ventana única de la aplicación con dos modos (S8):
 * <ul>
 *   <li><b>Acceso:</b> pantalla dividida: panel de marca con degradado y monograma a la izquierda, formulario a la
 *       derecha.</li>
 *   <li><b>Aplicación:</b> chasis con barra lateral (marca, navegación, tema, autoría), cabecera con el título de la
 *       pantalla y el usuario en sesión, y el contenido en tarjetas sobre el fondo del tema.</li>
 * </ul>
 * No contiene lógica de negocio: quien arma las pantallas pide cuál mostrar y recibe los avisos de navegación. El
 * cambio de modo claro/oscuro se delega ({@code alCambiarTema}): la ventana solo reconstruye su chasis.
 */
public class VentanaPrincipal extends JFrame {

    private static final String MODO_ACCESO = "ACCESO";
    private static final String MODO_APLICACION = "APLICACION";
    private static final Pantalla[] NAVEGABLES = {
        Pantalla.MENU, Pantalla.DEPOSITO, Pantalla.RETIRO, Pantalla.TRANSFERENCIA, Pantalla.MOVIMIENTOS};

    private final CardLayout modos = new CardLayout();
    private final JPanel raiz = new JPanel(modos);
    private final JPanel contenedorAcceso = new JPanel(new BorderLayout());
    private final CardLayout cartas = new CardLayout();
    private final JPanel contenido = new JPanel(cartas);
    private final JPanel chasis = new JPanel(new BorderLayout());
    private final Map<Pantalla, JPanel> vistas = new EnumMap<>(Pantalla.class);
    private final Map<Pantalla, JToggleButton> navegacion = new EnumMap<>(Pantalla.class);
    private final Runnable alCambiarTema;

    private Consumer<Pantalla> alNavegar = destino -> { };
    private Pantalla actual = Pantalla.LOGIN;
    private String usuario = Textos.SIN_SESION;
    private JLabel tituloCabecera;
    private JLabel subtituloCabecera;
    private JPanel huecoUsuario;

    public VentanaPrincipal(Runnable alCambiarTema) {
        super(Textos.NOMBRE_APLICACION);
        this.alCambiarTema = alCambiarTema;

        raiz.setBackground(Tema.FONDO);
        contenedorAcceso.setBackground(Tema.FONDO);
        contenido.setOpaque(false);
        chasis.setBackground(Tema.FONDO);
        raiz.add(contenedorAcceso, MODO_ACCESO);
        raiz.add(chasis, MODO_APLICACION);
        montarChasis();

        setContentPane(raiz);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(Tema.VENTANA_ANCHO, Tema.VENTANA_ALTO));
        setSize(Tema.VENTANA_ANCHO_INICIAL, Tema.VENTANA_ALTO_INICIAL);
        setLocationRelativeTo(null);
    }

    // ---- Composición ----

    public void agregar(Pantalla pantalla, JPanel vista) {
        vistas.put(pantalla, vista);
        if (pantalla.esAcceso()) {
            contenedorAcceso.removeAll();
            contenedorAcceso.add(new PanelMarca(Textos.NOMBRE_APLICACION, Textos.SUBTITULO_MARCA,
                    Textos.MIEMBROS_GRUPO), BorderLayout.WEST);
            contenedorAcceso.add(contenedorCentrado(vista), BorderLayout.CENTER);
            contenedorAcceso.revalidate();
            contenedorAcceso.repaint();
        } else {
            JScrollPane desplazamiento = new JScrollPane(contenedorPantalla(vista, pantalla.esAnchoCompleto()));
            desplazamiento.setOpaque(false);
            desplazamiento.getViewport().setOpaque(false);
            desplazamiento.setBorder(null);
            desplazamiento.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            desplazamiento.getVerticalScrollBar().setUnitIncrement(16);
            contenido.add(desplazamiento, pantalla.name());
        }
    }

    /** Aviso de navegación de la barra lateral: la ventana no decide a dónde ir. */
    public void alNavegar(Consumer<Pantalla> navegacion) {
        this.alNavegar = navegacion;
    }

    /** Nombre del empleado en sesión que muestra la cabecera. */
    public void setUsuario(String texto) {
        this.usuario = texto == null || texto.isBlank() ? Textos.SIN_SESION : texto;
        pintarUsuario();
    }

    /** Descarta todas las pantallas y vuelve a montar el chasis con la paleta vigente (cambio de modo). */
    public void reiniciar() {
        vistas.clear();
        navegacion.clear();
        contenido.removeAll();
        contenedorAcceso.removeAll();
        raiz.setBackground(Tema.FONDO);
        contenedorAcceso.setBackground(Tema.FONDO);
        chasis.setBackground(Tema.FONDO);
        montarChasis();
        raiz.revalidate();
    }

    // ---- Navegación ----

    /** Muestra la pantalla (y su modo) en la tarjeta correspondiente y le pide que se deje limpia. */
    public void mostrar(Pantalla pantalla) {
        actual = pantalla;
        if (pantalla.esAcceso()) {
            modos.show(raiz, MODO_ACCESO);
        } else {
            modos.show(raiz, MODO_APLICACION);
            cartas.show(contenido, pantalla.name());
            if (tituloCabecera != null && subtituloCabecera != null) {
                tituloCabecera.setText(pantalla.getTitulo());
                subtituloCabecera.setText(pantalla.getSubtitulo());
            }
        }
        JToggleButton elegido = navegacion.get(pantalla);
        if (elegido != null) {
            elegido.setSelected(true);
        }
        if (vistas.get(pantalla) instanceof VistaBase vista) {
            vista.alMostrar();
        }
        raiz.revalidate();
        raiz.repaint();
    }

    // ---- Chasis ----

    private void montarChasis() {
        chasis.removeAll();
        chasis.setBackground(Tema.FONDO);
        chasis.add(barraLateral(), BorderLayout.WEST);
        chasis.add(columnaDerecha(), BorderLayout.CENTER);
        chasis.revalidate();
        chasis.repaint();
    }

    private JPanel columnaDerecha() {
        JPanel derecha = new JPanel(new BorderLayout());
        derecha.setOpaque(false);
        derecha.add(cabecera(), BorderLayout.NORTH);
        derecha.add(contenido, BorderLayout.CENTER);
        return derecha;
    }

    /** Barra lateral: marca, navegación de las operaciones, cambio de modo y autoría del grupo. */
    private JPanel barraLateral() {
        JPanel barra = new JPanel();
        barra.setLayout(new BoxLayout(barra, BoxLayout.Y_AXIS));
        barra.setBackground(Tema.SUPERFICIE);
        barra.setBorder(new CompoundBorder(new MatteBorder(0, 0, 0, 1, Tema.BORDE),
                new EmptyBorder(22, 16, 18, 16)));
        barra.setPreferredSize(new Dimension(Tema.ANCHO_BARRA_LATERAL, 0));

        barra.add(izquierda(marca()));
        barra.add(Box.createVerticalStrut(24));
        barra.add(izquierda(EstilosUi.rotulo(Textos.ROTULO_OPERACIONES)));
        barra.add(Box.createVerticalStrut(8));

        JPanel items = new JPanel(new GridLayout(0, 1, 0, 6));
        items.setOpaque(false);
        ButtonGroup grupo = new ButtonGroup();
        for (Pantalla pantalla : NAVEGABLES) {
            BotonNavegacion boton = new BotonNavegacion(pantalla.getNavegacion());
            boton.addActionListener(e -> alNavegar.accept(pantalla));
            grupo.add(boton);
            navegacion.put(pantalla, boton);
            items.add(boton);
        }
        JToggleButton elegido = navegacion.get(actual);
        if (elegido != null) {
            elegido.setSelected(true);
        }
        barra.add(izquierda(items));

        barra.add(Box.createVerticalGlue());

        JButton tema = EstilosUi.botonLateral(Tema.esOscuro()
                ? "☀  " + Textos.TEMA_CLARO : "☾  " + Textos.TEMA_OSCURO);
        tema.setToolTipText(Textos.TEMA_CLARO + " / " + Textos.TEMA_OSCURO);
        tema.addActionListener(e -> alCambiarTema.run());
        barra.add(izquierda(anchoCompleto(tema)));
        barra.add(Box.createVerticalStrut(8));

        JButton acerca = EstilosUi.botonLateral(Textos.ACERCA_DE);
        acerca.addActionListener(e -> mostrarAcercaDe());
        barra.add(izquierda(anchoCompleto(acerca)));
        barra.add(Box.createVerticalStrut(14));

        JLabel pie = new JLabel("<html>" + Textos.SUBTITULO_MARCA + "<br>" + Textos.MIEMBROS_GRUPO + "</html>");
        pie.setFont(EstilosUi.fuente(Font.PLAIN, Tema.TAM_MENUDO));
        pie.setForeground(Tema.TEXTO_SECUNDARIO);
        barra.add(izquierda(pie));
        return barra;
    }

    /** Monograma y nombre de la aplicación con el subtítulo del grupo. */
    private static JPanel marca() {
        JPanel marca = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        marca.setOpaque(false);
        marca.add(new MonogramaE(34));

        JPanel rotulos = new JPanel();
        rotulos.setOpaque(false);
        rotulos.setLayout(new BoxLayout(rotulos, BoxLayout.Y_AXIS));
        JLabel nombre = new JLabel(Textos.NOMBRE_APLICACION);
        nombre.setFont(EstilosUi.fuente(Font.BOLD, 16f));
        nombre.setForeground(Tema.TEXTO);
        nombre.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subtitulo = EstilosUi.menudo(Textos.SUBTITULO_MARCA);
        subtitulo.setAlignmentX(LEFT_ALIGNMENT);
        rotulos.add(nombre);
        rotulos.add(subtitulo);
        marca.add(rotulos);
        return marca;
    }

    /** Cabecera: título y apoyo de la pantalla a la izquierda, usuario en sesión a la derecha. */
    private JPanel cabecera() {
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(Tema.FONDO);
        cabecera.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, Tema.BORDE),
                new EmptyBorder(16, 28, 16, 28)));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        tituloCabecera = new JLabel(actual.getTitulo());
        tituloCabecera.setFont(EstilosUi.fuente(Font.BOLD, 20f));
        tituloCabecera.setForeground(Tema.TEXTO);
        tituloCabecera.setAlignmentX(LEFT_ALIGNMENT);
        subtituloCabecera = new JLabel(actual.getSubtitulo());
        subtituloCabecera.setFont(EstilosUi.fuente(Font.PLAIN, 12f));
        subtituloCabecera.setForeground(Tema.TEXTO_SECUNDARIO);
        subtituloCabecera.setAlignmentX(LEFT_ALIGNMENT);
        textos.add(tituloCabecera);
        textos.add(subtituloCabecera);

        huecoUsuario = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        huecoUsuario.setOpaque(false);
        pintarUsuario();

        cabecera.add(textos, BorderLayout.WEST);
        cabecera.add(huecoUsuario, BorderLayout.EAST);
        return cabecera;
    }

    private void pintarUsuario() {
        if (huecoUsuario == null) {
            return;
        }
        huecoUsuario.removeAll();
        huecoUsuario.add(new Chip(usuario, Tema.SUPERFICIE_2, Tema.TEXTO_SECUNDARIO));
        huecoUsuario.revalidate();
        huecoUsuario.repaint();
    }

    /** Diálogo «Acerca de»: identidad del grupo y del cliente. */
    private void mostrarAcercaDe() {
        String mensaje = "<html><div style='width:330px'>"
                + "<b>" + Textos.NOMBRE_APLICACION + "</b><br>"
                + Textos.SUBTITULO_MARCA + "<br>"
                + Textos.MIEMBROS_GRUPO + "<br>"
                + Textos.NRC + "<br><br>"
                + "Cliente de escritorio · Java Swing · SOAP</div></html>";
        JOptionPane.showMessageDialog(this, mensaje, Textos.ACERCA_DE, JOptionPane.INFORMATION_MESSAGE);
    }

    // ---- Disposición del contenido ----

    private static JPanel contenedorCentrado(JPanel vista) {
        JPanel envoltura = new JPanel(new GridBagLayout());
        envoltura.setBackground(Tema.FONDO);
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.CENTER;
        c.weightx = 1;
        c.weighty = 1;
        c.insets = margen();
        envoltura.add(vista, c);
        return envoltura;
    }

    private static ContenedorPantalla contenedorPantalla(JPanel vista, boolean anchoCompleto) {
        ContenedorPantalla envoltura = new ContenedorPantalla();
        GridBagConstraints c = new GridBagConstraints();
        c.weightx = 1;
        c.weighty = 1;
        c.insets = margen();
        if (anchoCompleto) {
            c.anchor = GridBagConstraints.NORTH;
            c.fill = GridBagConstraints.HORIZONTAL;
        } else {
            c.anchor = GridBagConstraints.CENTER;
        }
        envoltura.add(vista, c);
        return envoltura;
    }

    private static Insets margen() {
        return new Insets(Tema.MARGEN_PANTALLA, Tema.MARGEN_PANTALLA, Tema.MARGEN_PANTALLA, Tema.MARGEN_PANTALLA);
    }

    private static <T extends JComponent> T izquierda(T componente) {
        componente.setAlignmentX(LEFT_ALIGNMENT);
        return componente;
    }

    private static JPanel anchoCompleto(JComponent componente) {
        JPanel fila = new JPanel(new BorderLayout());
        fila.setOpaque(false);
        fila.add(componente, BorderLayout.CENTER);
        return fila;
    }

    /**
     * Contenedor transparente de una pantalla: sigue el ancho de la ventana y, en alto, se estira para centrar el
     * contenido mientras cabe; si no cabe, deja de seguir el alto y aparece el desplazamiento.
     */
    private static final class ContenedorPantalla extends JPanel implements Scrollable {

        ContenedorPantalla() {
            super(new GridBagLayout());
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientacion, int direccion) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientacion, int direccion) {
            return orientacion == SwingConstants.VERTICAL ? visible.height : visible.width;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport vp && vp.getHeight() >= getPreferredSize().height;
        }
    }
}
