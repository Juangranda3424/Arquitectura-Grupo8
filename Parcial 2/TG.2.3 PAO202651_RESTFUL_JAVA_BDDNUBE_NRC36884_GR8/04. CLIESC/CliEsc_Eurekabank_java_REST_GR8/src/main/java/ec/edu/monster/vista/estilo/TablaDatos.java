package ec.edu.monster.vista.estilo;

import ec.edu.monster.vista.Textos;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Tabla de la identidad del Grupo 8: dentro de una superficie redondeada, encabezado en versalitas con una línea
 * debajo, filas alternas (cebra) de {@link Tema#ALTO_FILA_TABLA} y, opcionalmente, columnas de estado como píldoras
 * (ingreso en verde, salida en rojo). Las columnas numéricas van a la derecha.
 */
public class TablaDatos extends PanelRedondeado {

    private static final int ALTO_PASTILLA = 22;
    private static final int MARGEN_CELDA = 8;
    private static final int MARGEN_PASTILLA = 18;

    private final JTable tabla = new JTable();
    private final JScrollPane desplazamiento = new JScrollPane(tabla);
    private boolean[] derecha = new boolean[0];
    private boolean[] pastillas = new boolean[0];
    private int[] pesos = new int[0];

    public TablaDatos() {
        super(Tema::superficie, Tema.RADIO_TARJETA, true);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(Tema.PADDING_PANEL_MENSAJE, Tema.PADDING_PANEL_MENSAJE,
                Tema.PADDING_PANEL_MENSAJE, Tema.PADDING_PANEL_MENSAJE));

        tabla.setOpaque(false);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setRowHeight(Tema.ALTO_FILA_TABLA);
        tabla.setRowSelectionAllowed(false);
        tabla.setCellSelectionEnabled(false);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setFocusable(false);
        tabla.setFillsViewportHeight(false);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        tabla.setFont(EstilosUi.fuente(Font.PLAIN, Tema.TAM_CUERPO));
        tabla.setForeground(Tema.texto());
        tabla.setDefaultRenderer(Object.class, new Celda(false, false));

        JTableHeader encabezado = tabla.getTableHeader();
        encabezado.setReorderingAllowed(false);
        encabezado.setResizingAllowed(false);
        encabezado.setOpaque(false);
        encabezado.setPreferredSize(new Dimension(0, Tema.ALTO_FILA_TABLA));
        encabezado.setDefaultRenderer(new Celda(true, false));

        desplazamiento.setOpaque(false);
        desplazamiento.getViewport().setOpaque(false);
        desplazamiento.setBorder(null);
        desplazamiento.getVerticalScrollBar().setUnitIncrement(Tema.ALTO_FILA_TABLA);
        add(desplazamiento, BorderLayout.CENTER);
        desplazamiento.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                repartirAnchos();
            }
        });
    }

    /** Reemplaza el contenido, sin píldoras. */
    public void setDatos(String[] columnas, boolean[] alDerecha, int[] anchos, List<String[]> filas) {
        setDatos(columnas, alDerecha, anchos, null, filas);
    }

    /**
     * Reemplaza el contenido.
     *
     * @param columnas    títulos de las columnas
     * @param alDerecha   por columna: {@code true} si va alineada a la derecha (numéricas)
     * @param anchos      peso relativo del ancho de cada columna
     * @param conPastilla por columna: {@code true} si sus valores se muestran como píldora de estado (puede ser
     *                    {@code null})
     * @param filas       una por registro, con un texto por columna
     */
    public void setDatos(String[] columnas, boolean[] alDerecha, int[] anchos, boolean[] conPastilla,
            List<String[]> filas) {
        this.pesos = anchos.clone();
        this.derecha = alDerecha.clone();
        this.pastillas = conPastilla == null ? new boolean[columnas.length] : conPastilla.clone();
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        filas.forEach(modelo::addRow);
        tabla.setModel(modelo);
        for (int i = 0; i < columnas.length; i++) {
            boolean esPastilla = i < pastillas.length && pastillas[i];
            tabla.getColumnModel().getColumn(i).setCellRenderer(new Celda(false, esPastilla));
            tabla.getColumnModel().getColumn(i).setHeaderRenderer(new Celda(true, false));
        }
        int visibles = Math.min(Math.max(filas.size(), 1), Tema.FILAS_VISIBLES_TABLA);
        int alto = visibles * Tema.ALTO_FILA_TABLA + Tema.ALTO_FILA_TABLA;   // filas + encabezado
        desplazamiento.setPreferredSize(new Dimension(0, alto + 2));
        repartirAnchos();
        revalidate();
        repaint();
    }

    @Override
    public void updateUI() {
        super.updateUI();
        if (tabla == null) {
            return;   // se llama desde el constructor de JPanel, antes de crear la tabla
        }
        tabla.setFont(EstilosUi.fuente(Font.PLAIN, Tema.TAM_CUERPO));
        tabla.setForeground(Tema.texto());
        tabla.getTableHeader().setDefaultRenderer(new Celda(true, false));
        repaint();
    }

    /** Reparte el ancho disponible entre las columnas según sus pesos. */
    private void repartirAnchos() {
        int columnas = tabla.getColumnCount();
        int total = desplazamiento.getViewport().getWidth();
        int suma = 0;
        for (int i = 0; i < columnas && i < pesos.length; i++) {
            suma += pesos[i];
        }
        if (total <= 0 || suma == 0) {
            return;
        }
        for (int i = 0; i < columnas && i < pesos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(total * pesos[i] / suma);
        }
    }

    private boolean esDerecha(int columna) {
        return columna >= 0 && columna < derecha.length && derecha[columna];
    }

    /** Tono de la píldora a partir del texto del estado. */
    private static Pastilla.Tono tono(String texto) {
        if (texto == null) {
            return Pastilla.Tono.NEUTRA;
        }
        if (Textos.ACCION_INGRESO.equalsIgnoreCase(texto)) {
            return Pastilla.Tono.EXITO;
        }
        if (Textos.ACCION_SALIDA.equalsIgnoreCase(texto)) {
            return Pastilla.Tono.ERROR;
        }
        return Pastilla.Tono.NEUTRA;
    }

    /** Celda y encabezado: cebra, texto del tema, alineación por columna y píldora opcional. */
    private final class Celda extends DefaultTableCellRenderer {

        private final boolean encabezado;
        private final boolean pastilla;

        Celda(boolean encabezado, boolean pastilla) {
            this.encabezado = encabezado;
            this.pastilla = pastilla;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccionada, boolean foco,
                int fila, int columna) {
            JLabel etiqueta = (JLabel) super.getTableCellRendererComponent(t, valor, false, false, fila, columna);
            String contenido = etiqueta.getText();
            int margen = pastilla ? MARGEN_PASTILLA : MARGEN_CELDA;
            etiqueta.setOpaque(!encabezado && fila % 2 == 0);
            etiqueta.setBackground(Tema.superficie2());
            etiqueta.setForeground(pastilla ? Pastilla.colorTexto(tono(contenido))
                    : encabezado ? Tema.textoSuave() : Tema.texto());
            etiqueta.setFont(EstilosUi.fuente(encabezado ? Font.BOLD : Font.PLAIN,
                    encabezado ? Tema.TAM_ETIQUETA : Tema.TAM_CUERPO));
            etiqueta.setHorizontalAlignment(esDerecha(columna) && !pastilla
                    ? SwingConstants.RIGHT : SwingConstants.LEFT);
            etiqueta.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, Tema.borde()),
                    new EmptyBorder(0, margen, 0, margen)));
            return etiqueta;
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (pastilla && getText() != null && !getText().isBlank()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                FontMetrics medidas = g2.getFontMetrics(getFont());
                int ancho = medidas.stringWidth(getText()) + 20;
                int y = (getHeight() - ALTO_PASTILLA) / 2;
                g2.setColor(Pastilla.fondo(tono(getText())));
                g2.fillRoundRect(MARGEN_CELDA + 1, y, ancho, ALTO_PASTILLA, ALTO_PASTILLA, ALTO_PASTILLA);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
