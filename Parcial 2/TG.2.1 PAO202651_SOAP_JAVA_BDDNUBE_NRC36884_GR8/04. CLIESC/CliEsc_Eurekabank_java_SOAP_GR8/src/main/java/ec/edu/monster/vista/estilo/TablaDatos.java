package ec.edu.monster.vista.estilo;

import ec.edu.monster.vista.Textos;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JComponent;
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
import javax.swing.table.TableCellRenderer;

/**
 * Tabla de datos (S8): tarjeta del tema con encabezado en versalitas, filas alternas (cebra) separadas por una línea,
 * sin cuadrícula vertical ni selección. La columna de estado ({@link #setColumnaEstado(int)}) se muestra como píldora
 * verde o roja. Si hay más filas de {@link Tema#FILAS_VISIBLES_TABLA} se desplaza por dentro con el encabezado fijo.
 */
public class TablaDatos extends PanelRedondeado {

    private static final int PADDING_CELDA = 8;

    private final JTable tabla = new JTable();
    private final JScrollPane desplazamiento = new JScrollPane(tabla);
    private boolean[] derecha = new boolean[0];
    private int[] pesos = new int[0];
    private int columnaEstado = -1;

    public TablaDatos() {
        super(Tema.SUPERFICIE, Tema.RADIO_TARJETA, true);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(Tema.ESPACIO_BLOQUE, Tema.ESPACIO_BLOQUE,
                Tema.ESPACIO_BLOQUE, Tema.ESPACIO_BLOQUE));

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
        tabla.setForeground(Tema.TEXTO);
        tabla.setDefaultRenderer(Object.class, new Celda(false, false));

        JTableHeader encabezado = tabla.getTableHeader();
        encabezado.setReorderingAllowed(false);
        encabezado.setResizingAllowed(false);
        encabezado.setOpaque(false);
        encabezado.setBackground(Tema.SUPERFICIE);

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

    /**
     * Indica qué columna se muestra como píldora de estado (ingreso en verde, salida en rojo).
     *
     * @param indice índice de la columna, o {@code -1} si ninguna
     */
    public void setColumnaEstado(int indice) {
        this.columnaEstado = indice;
    }

    /**
     * Reemplaza el contenido.
     *
     * @param columnas títulos de las columnas
     * @param alDerecha por columna: {@code true} si va alineada a la derecha (numéricas)
     * @param anchos    peso relativo del ancho de cada columna
     * @param filas     una por registro, con un texto por columna
     */
    public void setDatos(String[] columnas, boolean[] alDerecha, int[] anchos, List<String[]> filas) {
        this.pesos = anchos.clone();
        this.derecha = alDerecha.clone();
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        filas.forEach(modelo::addRow);
        tabla.setModel(modelo);
        for (int i = 0; i < columnas.length; i++) {
            boolean aLaDerecha = i < derecha.length && derecha[i];
            tabla.getColumnModel().getColumn(i).setCellRenderer(i == columnaEstado
                    ? new Celda(false, true) : new Celda(false, aLaDerecha));
            tabla.getColumnModel().getColumn(i).setHeaderRenderer(new Celda(true, false));
        }
        int visibles = Math.min(Math.max(filas.size(), 1), Tema.FILAS_VISIBLES_TABLA);
        int alto = visibles * Tema.ALTO_FILA_TABLA + Tema.ALTO_FILA_TABLA;   // filas + encabezado
        desplazamiento.setPreferredSize(new Dimension(0, alto + 2));
        repartirAnchos();
        revalidate();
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

    /**
     * Celda y encabezado: fila cebra, línea inferior de {@code borde}, texto del tema y alineación según la columna.
     * Con {@code estado} el valor se dibuja como píldora de color.
     */
    private final class Celda extends DefaultTableCellRenderer {

        private final boolean encabezado;
        private final boolean estado;

        Celda(boolean encabezado, boolean estado) {
            this.encabezado = encabezado;
            this.estado = estado;
            setOpaque(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccionada, boolean foco,
                int fila, int columna) {
            if (estado) {
                return new Pildora(valor == null ? "" : valor.toString(), fila).componente();
            }
            JLabel etiqueta = (JLabel) super.getTableCellRendererComponent(t, valor, false, false, fila, columna);
            etiqueta.setOpaque(true);
            etiqueta.setBackground(encabezado ? Tema.SUPERFICIE_2 : fila % 2 == 0 ? Tema.SUPERFICIE : Tema.SUPERFICIE_2);
            etiqueta.setForeground(encabezado ? Tema.TEXTO_SECUNDARIO : Tema.TEXTO);
            etiqueta.setFont(EstilosUi.fuente(encabezado ? Font.BOLD : Font.PLAIN,
                    encabezado ? Tema.TAM_MENUDO : Tema.TAM_CUERPO));
            etiqueta.setHorizontalAlignment(columna < derecha.length && derecha[columna]
                    ? SwingConstants.RIGHT : SwingConstants.LEFT);
            etiqueta.setBorder(new CompoundBorder(
                    new MatteBorder(0, 0, 1, 0, encabezado ? Tema.BORDE : Tema.conAlfa(Tema.BORDE, 120)),
                    new EmptyBorder(0, PADDING_CELDA, 0, PADDING_CELDA)));
            return etiqueta;
        }
    }

    /** Celda de estado dibujada como píldora (ingreso en verde, salida en rojo, otro valor en neutro). */
    private final class Pildora extends JComponent implements TableCellRenderer {

        private static final int RADIO = 10;

        private final String texto;
        private final Color color;
        private final Color fondoFila;
        private final Color fondoPildora;

        Pildora(String texto, int fila) {
            this.texto = texto;
            this.fondoFila = fila % 2 == 0 ? Tema.SUPERFICIE : Tema.SUPERFICIE_2;
            boolean ingreso = Textos.ACCION_INGRESO.equalsIgnoreCase(texto);
            boolean salida = Textos.ACCION_SALIDA.equalsIgnoreCase(texto);
            this.color = ingreso ? Tema.EXITO : salida ? Tema.ERROR : Tema.TEXTO;
            this.fondoPildora = ingreso || salida ? Tema.mezclar(color, fondoFila, 0.18) : fondoFila;
        }

        Component componente() {
            return this;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccionada, boolean foco,
                int fila, int columna) {
            return new Pildora(valor == null ? "" : valor.toString(), fila).componente();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(fondoFila);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(Tema.conAlfa(Tema.BORDE, 120));
            g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);

            g2.setFont(EstilosUi.fuente(Font.BOLD, Tema.TAM_MENUDO));
            FontMetrics medidas = g2.getFontMetrics();
            int alto = 20;
            int ancho = medidas.stringWidth(texto) + 20;
            int x = PADDING_CELDA;
            int y = (getHeight() - alto) / 2;
            g2.setColor(fondoPildora);
            g2.fillRoundRect(x, y, ancho, alto, RADIO * 2, RADIO * 2);
            g2.setColor(color);
            g2.drawString(texto, x + 10, y + (alto - medidas.getHeight()) / 2 + medidas.getAscent());
            g2.dispose();
        }
    }
}
