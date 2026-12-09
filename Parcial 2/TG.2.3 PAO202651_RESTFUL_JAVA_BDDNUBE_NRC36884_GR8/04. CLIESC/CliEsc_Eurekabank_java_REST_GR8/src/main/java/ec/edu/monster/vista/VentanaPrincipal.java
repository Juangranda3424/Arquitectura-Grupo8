package ec.edu.monster.vista;

import ec.edu.monster.vista.estilo.BotonModoTema;
import ec.edu.monster.vista.estilo.ElementoSidebar;
import ec.edu.monster.vista.estilo.EstilosUi;
import ec.edu.monster.vista.estilo.EtiquetaTema;
import ec.edu.monster.vista.estilo.Icono;
import ec.edu.monster.vista.estilo.MonogramaE;
import ec.edu.monster.vista.estilo.PanelImagen;
import ec.edu.monster.vista.estilo.PanelRedondeado;
import ec.edu.monster.vista.estilo.PanelTema;
import ec.edu.monster.vista.estilo.Pastilla;
import ec.edu.monster.vista.estilo.Tema;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Ventana única de la aplicación con la identidad del Grupo 8: barra lateral de navegación, barra superior con el
 * usuario y el conmutador de tema claro/oscuro, y el contenido en tarjetas con {@link CardLayout}.
 *
 * <ul>
 *   <li><b>Acceso:</b> mitad izquierda con el formulario y mitad derecha con el panel de marca (degradado + monograma).
 *   </li>
 *   <li><b>Aplicación:</b> barra lateral + barra superior + la pantalla elegida; si no cabe en alto, se desplaza.</li>
 * </ul>
 * No contiene lógica: quien arma las pantallas pide cuál mostrar, y las decisiones (navegar, salir) llegan como
 * callbacks.
 */
public class VentanaPrincipal extends JFrame {

    private static final String MODO_ACCESO = "ACCESO";
    private static final String MODO_APLICACION = "APLICACION";

    private final CardLayout modos = new CardLayout();
    private final JPanel raiz = new JPanel(modos);

    private final CardLayout cartas = new CardLayout();
    private final JPanel contenido = new PanelTema(Tema::fondo, cartas);
    private final JPanel zonaLogin = new PanelTema(Tema::superficie, new GridBagLayout());

    private final Map<Pantalla, JPanel> vistas = new EnumMap<>(Pantalla.class);
    private final Map<Pantalla, ElementoSidebar> navegacion = new EnumMap<>(Pantalla.class);

    private final EtiquetaTema tituloPantalla = new EtiquetaTema(" ", Font.BOLD, Tema.TAM_TITULO_PANTALLA,
            Tema::texto);
    private final EtiquetaTema descripcionPantalla = new EtiquetaTema(" ", Font.PLAIN, Tema.TAM_ETIQUETA,
            Tema::textoSuave);
    private final EtiquetaTema usuarioCabecera = new EtiquetaTema(" ", Font.BOLD, Tema.TAM_ETIQUETA, Tema::texto);
    private final EtiquetaTema usuarioLateral = new EtiquetaTema(" ", Font.BOLD, Tema.TAM_CUERPO, Tema::texto);

    private Consumer<Pantalla> alNavegar = pantalla -> {
    };
    private Runnable alCerrarSesion = () -> {
    };

    public VentanaPrincipal() {
        super(Textos.NOMBRE_APLICACION);

        raiz.add(panelAcceso(), MODO_ACCESO);
        raiz.add(panelAplicacion(), MODO_APLICACION);
        setContentPane(raiz);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(Tema.VENTANA_ANCHO, Tema.VENTANA_ALTO));
        setSize(Tema.VENTANA_ANCHO_INICIAL, Tema.VENTANA_ALTO_INICIAL);
        setLocationRelativeTo(null);
    }

    // ---------------------------------------------------------------- composición

    /** Modo acceso: formulario sobre una superficie a la izquierda y el panel de marca a la derecha. */
    private JPanel panelAcceso() {
        JPanel acceso = new JPanel(new BorderLayout());
        zonaLogin.setPreferredSize(new Dimension(Tema.ANCHO_COLUMNA + 2 * Tema.MARGEN_PANTALLA, 0));
        acceso.add(zonaLogin, BorderLayout.WEST);
        acceso.add(panelMarca(), BorderLayout.CENTER);
        return acceso;
    }

    /** Panel de marca del acceso: degradado índigo → violeta con el monograma y los datos del grupo. */
    private static JPanel panelMarca() {
        PanelImagen fondo = new PanelImagen();
        JPanel columna = new JPanel();
        columna.setOpaque(false);
        columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));

        JPanel superior = new JPanel(new BorderLayout());
        superior.setOpaque(false);
        JPanel pastilla = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pastilla.setOpaque(false);
        pastilla.add(new Pastilla(Textos.GRUPO + " · " + Textos.NRC, Pastilla.Tono.MARCA));
        superior.add(pastilla, BorderLayout.WEST);
        superior.add(new BotonModoTema(), BorderLayout.EAST);
        columna.add(superior);
        columna.add(Box.createVerticalGlue());

        JPanel filaMarca = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        filaMarca.setOpaque(false);
        filaMarca.add(new MonogramaE(64));
        columna.add(izquierda(filaMarca));
        columna.add(separacion(18));
        columna.add(izquierda(blanco(Textos.NOMBRE_APLICACION, Font.BOLD, 32)));
        columna.add(izquierda(blanco(Textos.SUBTITULO_GRUPO, Font.PLAIN, 15)));
        columna.add(separacion(16));
        columna.add(izquierda(blancoParrafo(Textos.LOGIN_DESCRIPCION, Font.PLAIN, 13, 380)));
        columna.add(separacion(22));
        columna.add(izquierda(blanco("• " + Textos.LOGIN_PUNTO_1, Font.PLAIN, 13)));
        columna.add(izquierda(blanco("• " + Textos.LOGIN_PUNTO_2, Font.PLAIN, 13)));
        columna.add(izquierda(blanco("• " + Textos.LOGIN_PUNTO_3, Font.PLAIN, 13)));
        columna.add(Box.createVerticalGlue());
        columna.add(izquierda(blancoParrafo(Textos.INTEGRANTES, Font.BOLD, 12, 380)));
        columna.add(izquierda(blanco(Textos.PIE_CLIENTE, Font.PLAIN, 12)));

        fondo.add(columna, BorderLayout.CENTER);
        return fondo;
    }

    /** Modo aplicación: barra lateral, barra superior y el contenido. */
    private JPanel panelAplicacion() {
        JPanel aplicacion = new JPanel(new BorderLayout());
        aplicacion.add(barraLateral(), BorderLayout.WEST);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.add(barraSuperior(), BorderLayout.NORTH);
        centro.add(contenido, BorderLayout.CENTER);
        aplicacion.add(centro, BorderLayout.CENTER);
        return aplicacion;
    }

    /** Barra lateral: marca, navegación, usuario, cierre de sesión e integrantes del grupo. */
    private JPanel barraLateral() {
        JPanel lateral = new PanelTema(Tema::superficie);
        lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
        lateral.setBorder(new EmptyBorder(22, 16, 18, 16));
        lateral.setPreferredSize(new Dimension(Tema.ANCHO_LATERAL, 0));

        lateral.add(izquierda(marcaLateral()));
        lateral.add(separacion(22));
        lateral.add(izquierda(caption(Textos.NAVEGACION)));
        lateral.add(separacion(8));
        for (Pantalla pantalla : Pantalla.values()) {
            if (pantalla.esAcceso()) {
                continue;
            }
            ElementoSidebar elemento = new ElementoSidebar(pantalla.titulo(), pantalla.icono());
            elemento.addActionListener(e -> alNavegar.accept(pantalla));
            navegacion.put(pantalla, elemento);
            lateral.add(elemento);
            lateral.add(separacion(4));
        }
        lateral.add(Box.createVerticalGlue());
        lateral.add(izquierda(tarjetaUsuario()));
        lateral.add(separacion(12));

        JButton salir = EstilosUi.botonSecundario(Textos.CERRAR_SESION);
        salir.setIcon(new Icono(Icono.Forma.SALIR, 16, Tema::primario));
        salir.setIconTextGap(8);
        salir.addActionListener(e -> alCerrarSesion.run());
        lateral.add(izquierda(salir));
        lateral.add(separacion(16));
        lateral.add(izquierda(caption(Textos.INTEGRANTES)));
        lateral.add(separacion(4));
        lateral.add(izquierda(caption(Textos.PIE_CLIENTE)));
        return lateral;
    }

    /** Monograma y nombre de la marca en la barra lateral. */
    private static JPanel marcaLateral() {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        fila.setOpaque(false);
        fila.add(new MonogramaE(34));
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        EtiquetaTema nombre = new EtiquetaTema(Textos.NOMBRE_APLICACION, Font.BOLD, Tema.TAM_MARCA, Tema::texto);
        EtiquetaTema subtitulo = new EtiquetaTema(Textos.GRUPO + " · " + Textos.NRC, Font.PLAIN, 10,
                Tema::textoSuave);
        nombre.setAlignmentX(LEFT_ALIGNMENT);
        subtitulo.setAlignmentX(LEFT_ALIGNMENT);
        textos.add(nombre);
        textos.add(subtitulo);
        fila.add(textos);
        return fila;
    }

    /** Tarjeta del empleado en sesión. */
    private JPanel tarjetaUsuario() {
        PanelRedondeado tarjeta = new PanelRedondeado(Tema::superficie2, Tema.RADIO, true);
        tarjeta.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 6));
        tarjeta.add(new JLabel(new Icono(Icono.Forma.USUARIO, 18, Tema::primario)));
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        usuarioLateral.setAlignmentX(LEFT_ALIGNMENT);
        EtiquetaTema rol = new EtiquetaTema(Textos.EMPLEADO_ETIQUETA, Font.PLAIN, 10, Tema::textoSuave);
        rol.setAlignmentX(LEFT_ALIGNMENT);
        textos.add(usuarioLateral);
        textos.add(rol);
        tarjeta.add(textos);
        return tarjeta;
    }

    /** Barra superior: título de la pantalla a la izquierda; grupo, usuario y tema a la derecha. */
    private JPanel barraSuperior() {
        JPanel barra = new PanelTema(Tema::superficie);
        barra.setLayout(new BorderLayout());
        barra.setBorder(new EmptyBorder(12, Tema.MARGEN_PANTALLA, 12, Tema.MARGEN_PANTALLA));

        JPanel titulos = new JPanel();
        titulos.setOpaque(false);
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));
        titulos.add(izquierda(tituloPantalla));
        descripcionPantalla.setAlignmentX(LEFT_ALIGNMENT);
        titulos.add(descripcionPantalla);
        barra.add(titulos, BorderLayout.WEST);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        acciones.setOpaque(false);
        JPanel pastilla = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pastilla.setOpaque(false);
        pastilla.add(new Pastilla(Textos.GRUPO + " · " + Textos.NRC, Pastilla.Tono.MARCA));
        acciones.add(pastilla);
        acciones.add(usuarioCabecera);
        acciones.add(new BotonModoTema());
        barra.add(acciones, BorderLayout.EAST);

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setOpaque(false);
        contenedor.add(barra, BorderLayout.CENTER);
        JPanel linea = new PanelTema(Tema::borde);
        linea.setPreferredSize(new Dimension(0, 1));
        contenedor.add(linea, BorderLayout.SOUTH);
        return contenedor;
    }

    // ---------------------------------------------------------------- pantallas

    /** Añade una pantalla: el acceso va con el panel de marca; las demás, al contenido con barra lateral. */
    public void agregar(Pantalla pantalla, JPanel vista) {
        vistas.put(pantalla, vista);
        if (pantalla.esAcceso()) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.gridy = 0;
            c.weightx = 1;
            c.weighty = 1;
            c.anchor = GridBagConstraints.CENTER;
            c.insets = new Insets(Tema.MARGEN_PANTALLA, Tema.MARGEN_PANTALLA, Tema.MARGEN_PANTALLA,
                    Tema.MARGEN_PANTALLA);
            zonaLogin.add(vista, c);
        } else {
            JScrollPane desplazamiento = new JScrollPane(contenedorPantalla(vista, pantalla.esAnchoCompleto()));
            desplazamiento.setOpaque(false);
            desplazamiento.getViewport().setOpaque(false);
            desplazamiento.setBorder(null);
            desplazamiento.getVerticalScrollBar().setUnitIncrement(16);
            contenido.add(desplazamiento, pantalla.name());
        }
    }

    /** Muestra la pantalla (y su modo) y le pide que se deje limpia. */
    public void mostrar(Pantalla pantalla) {
        if (pantalla.esAcceso()) {
            modos.show(raiz, MODO_ACCESO);
        } else {
            modos.show(raiz, MODO_APLICACION);
            cartas.show(contenido, pantalla.name());
            tituloPantalla.setText(pantalla.titulo());
            descripcionPantalla.setText(pantalla.descripcion());
            navegacion.forEach((cual, elemento) -> elemento.setSeleccionado(cual == pantalla));
        }
        if (vistas.get(pantalla) instanceof VistaBase vista) {
            vista.alMostrar();
        }
    }

    /** Nombre del empleado en sesión (barra superior y tarjeta de la barra lateral). */
    public void setUsuario(String nombre, String paterno) {
        String completo = ((nombre == null ? "" : nombre) + " " + (paterno == null ? "" : paterno)).trim();
        if (completo.isEmpty()) {
            completo = Textos.USUARIO;
        }
        usuarioCabecera.setText(completo);
        usuarioLateral.setText(completo);
        revalidate();
        repaint();
    }

    /** Qué hacer cuando se elige una pantalla en la barra lateral. */
    public void alNavegar(Consumer<Pantalla> accion) {
        this.alNavegar = accion == null ? pantalla -> {
        } : accion;
    }

    /** Qué hacer al pulsar «Cerrar sesión» en la barra lateral. */
    public void alCerrarSesion(Runnable accion) {
        this.alCerrarSesion = accion == null ? () -> {
        } : accion;
    }

    // ---------------------------------------------------------------- disposición

    private static ContenedorPantalla contenedorPantalla(JPanel vista, boolean anchoCompleto) {
        ContenedorPantalla envoltura = new ContenedorPantalla();
        GridBagConstraints c = new GridBagConstraints();
        c.weightx = 1;
        c.weighty = 1;
        c.insets = new Insets(Tema.MARGEN_PANTALLA, Tema.MARGEN_PANTALLA, Tema.MARGEN_PANTALLA,
                Tema.MARGEN_PANTALLA);
        if (anchoCompleto) {
            c.anchor = GridBagConstraints.NORTH;
            c.fill = GridBagConstraints.HORIZONTAL;
        } else {
            c.anchor = GridBagConstraints.CENTER;
        }
        envoltura.add(vista, c);
        return envoltura;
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

    // ---------------------------------------------------------------- auxiliares

    private static <T extends JComponent> T izquierda(T componente) {
        componente.setAlignmentX(Component.LEFT_ALIGNMENT);
        return componente;
    }

    private static Component separacion(int alto) {
        return Box.createVerticalStrut(alto);
    }

    private static EtiquetaTema caption(String texto) {
        return new EtiquetaTema(texto.toUpperCase(Locale.ROOT), Font.BOLD, 10, Tema::textoSuave);
    }

    private static EtiquetaTema blanco(String texto, int estilo, float tamano) {
        return new EtiquetaTema(texto, estilo, tamano, () -> Color.WHITE);
    }

    private static EtiquetaTema blancoParrafo(String texto, int estilo, float tamano, int ancho) {
        return new EtiquetaTema("<html><div style='width:" + EstilosUi.anchoHtml(ancho) + "px'>" + texto
                + "</div></html>", estilo, tamano, () -> new Color(255, 255, 255, 220));
    }
}
