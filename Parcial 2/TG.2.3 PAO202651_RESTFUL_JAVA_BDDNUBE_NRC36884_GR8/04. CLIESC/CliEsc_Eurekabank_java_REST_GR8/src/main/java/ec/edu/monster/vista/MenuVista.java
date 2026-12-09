package ec.edu.monster.vista;

import ec.edu.monster.vista.estilo.EstilosUi;
import ec.edu.monster.vista.estilo.EtiquetaTema;
import ec.edu.monster.vista.estilo.Icono;
import ec.edu.monster.vista.estilo.PanelRedondeado;
import ec.edu.monster.vista.estilo.Pastilla;
import ec.edu.monster.vista.estilo.Tarjeta;
import ec.edu.monster.vista.estilo.TarjetaKpi;
import ec.edu.monster.vista.estilo.Tema;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Panel principal: saludo al empleado, tres tarjetas de indicadores con degradado y la cuadrícula de operaciones como
 * tarjetas, más «Cerrar sesión». Cada tarjeta de operación abre su pantalla; el menú no sabe qué sigue.
 */
public class MenuVista extends VistaBase {

    /** Operaciones del menú, en el orden de la cuadrícula. */
    public enum Opcion {
        DEPOSITO(Textos.OPCION_DEPOSITO, Textos.DESCRIPCION_DEPOSITO, Icono.Forma.DEPOSITO),
        RETIRO(Textos.OPCION_RETIRO, Textos.DESCRIPCION_RETIRO, Icono.Forma.RETIRO),
        TRANSFERENCIA(Textos.OPCION_TRANSFERENCIA, Textos.DESCRIPCION_TRANSFERENCIA, Icono.Forma.TRANSFERENCIA),
        MOVIMIENTOS(Textos.OPCION_MOVIMIENTOS, Textos.DESCRIPCION_MOVIMIENTOS, Icono.Forma.LISTA);

        private final String texto;
        private final String descripcion;
        private final Icono.Forma icono;

        Opcion(String texto, String descripcion, Icono.Forma icono) {
            this.texto = texto;
            this.descripcion = descripcion;
            this.icono = icono;
        }

        public String getTexto() {
            return texto;
        }

        public String getDescripcion() {
            return descripcion;
        }

        public Icono.Forma getIcono() {
            return icono;
        }
    }

    private final EtiquetaTema saludo = new EtiquetaTema(" ", Font.BOLD, Tema.TAM_TITULO_APLICACION, Tema::texto);
    private final Map<Opcion, JButton> botones = new EnumMap<>(Opcion.class);
    private final JButton cerrarSesion = EstilosUi.botonSecundario(Textos.CERRAR_SESION);

    public MenuVista() {
        super(Tema.ANCHO_CONTENIDO_AMPLIO);

        add(izquierda(encabezado()));
        add(separacion(Tema.ESPACIO_SECCION));
        add(izquierda(indicadores()));
        add(separacion(Tema.ESPACIO_SECCION));
        add(izquierda(tarjetaOperaciones()));
        add(separacion(Tema.ESPACIO_SECCION));
        cerrarSesion.setIcon(new Icono(Icono.Forma.SALIR, 16, Tema::primario));
        cerrarSesion.setIconTextGap(8);
        registrar(cerrarSesion);
        add(izquierda(cerrarSesion));
    }

    /** Saludo permanente al empleado en sesión y su estado. */
    private JPanel encabezado() {
        JPanel columna = new JPanel();
        columna.setOpaque(false);
        columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        fila.setOpaque(false);
        fila.add(saludo);
        fila.add(pastillaSesion());
        columna.add(izquierda(fila));
        columna.add(separacion(4));
        columna.add(izquierda(new EtiquetaTema(Textos.DESCRIPCION_MENU, Font.PLAIN, Tema.TAM_CUERPO,
                Tema::textoSuave)));
        return columna;
    }

    private JPanel pastillaSesion() {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        fila.setOpaque(false);
        fila.add(new Pastilla(Textos.SESION_ACTIVA, Pastilla.Tono.EXITO));
        return fila;
    }

    /** Tres indicadores con degradado: sesión, operaciones disponibles y grupo. */
    private static JPanel indicadores() {
        JPanel fila = new JPanel(new GridLayout(1, 3, Tema.ESPACIO_BLOQUE, 0));
        fila.setOpaque(false);
        fila.add(new TarjetaKpi(Textos.KPI_SESION, Textos.KPI_SESION_VALOR, Textos.KPI_SESION_DETALLE));
        fila.add(new TarjetaKpi(Textos.KPI_OPERACIONES, Textos.KPI_OPERACIONES_VALOR,
                Textos.KPI_OPERACIONES_DETALLE));
        fila.add(new TarjetaKpi(Textos.KPI_GRUPO, Textos.KPI_GRUPO_VALOR, Textos.KPI_GRUPO_DETALLE));
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 132));
        return fila;
    }

    /** Tarjeta con la cuadrícula 2 × 2 de operaciones. */
    private JPanel tarjetaOperaciones() {
        Tarjeta tarjeta = new Tarjeta();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.add(izquierda(EstilosUi.titulo(Textos.TITULO_OPERACIONES, Tema.TAM_CUERPO)));
        tarjeta.add(separacion(Tema.ESPACIO_BLOQUE));

        JPanel cuadricula = new JPanel(new GridLayout(2, 2, Tema.ESPACIO_BLOQUE, Tema.ESPACIO_BLOQUE));
        cuadricula.setOpaque(false);
        for (Opcion opcion : Opcion.values()) {
            JButton boton = EstilosUi.botonPrimario(opcion.getTexto());
            botones.put(opcion, boton);
            cuadricula.add(tarjetaOpcion(opcion, boton));
        }
        registrar(botones.values().toArray(new JButton[0]));
        tarjeta.add(izquierda(cuadricula));
        return tarjeta;
    }

    /** Tarjeta de una operación: icono, título, descripción y el botón que la abre. */
    private static JPanel tarjetaOpcion(Opcion opcion, JButton boton) {
        PanelRedondeado panel = new PanelRedondeado(Tema::superficie2, Tema.RADIO_TARJETA, true);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        fila.setOpaque(false);
        javax.swing.JLabel icono = new javax.swing.JLabel(new Icono(opcion.getIcono(), 20, Tema::primario));
        fila.add(icono);
        fila.add(EstilosUi.titulo(opcion.getTexto(), Tema.TAM_CUERPO));
        panel.add(izquierda(fila));
        panel.add(separacion(6));
        panel.add(izquierda(EstilosUi.apoyo(opcion.getDescripcion())));
        panel.add(Box.createVerticalGlue());
        panel.add(separacion(Tema.ESPACIO_BLOQUE));
        panel.add(izquierda(boton));
        return panel;
    }

    /** Saludo permanente al empleado en sesión. */
    public void mostrarSaludo(String nombre, String paterno) {
        saludo.setText(Textos.saludo(nombre, paterno));
        revalidate();
        repaint();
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
