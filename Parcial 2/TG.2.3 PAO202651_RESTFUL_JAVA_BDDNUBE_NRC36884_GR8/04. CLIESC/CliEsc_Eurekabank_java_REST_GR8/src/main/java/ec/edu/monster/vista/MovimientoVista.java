package ec.edu.monster.vista;

import ec.edu.monster.vista.estilo.EstilosUi;
import ec.edu.monster.vista.estilo.Pastilla;
import ec.edu.monster.vista.estilo.TablaDatos;
import ec.edu.monster.vista.estilo.Tarjeta;
import ec.edu.monster.vista.estilo.Tema;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Consultar movimientos, a todo el ancho: tarjeta con el encabezado, Código de cuenta con sus botones, zona de estado,
 * el rótulo «Movimientos de la cuenta…» con su cantidad y la tabla con las filas alternas y las píldoras de ingreso y
 * salida.
 */
public class MovimientoVista extends VistaBase {

    private static final int ANCHO_CAMPO = 360;

    private final JTextField cuenta = EstilosUi.campoTexto(null);
    private final JButton consultar = EstilosUi.botonPrimario(Textos.CONSULTAR);
    private final JLabel titulo = new JLabel();
    private final JPanel pastillaCantidad = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private final TablaDatos tabla = new TablaDatos();
    private final JPanel resultado = new JPanel();

    public MovimientoVista() {
        super(0);
        registrar(cuenta, consultar, cancelar);

        titulo.setFont(EstilosUi.fuente(Font.BOLD, Tema.TAM_CUERPO));
        titulo.setForeground(Tema.texto());
        pastillaCantidad.setOpaque(false);

        JPanel cabeceraResultado = new JPanel(new BorderLayout());
        cabeceraResultado.setOpaque(false);
        cabeceraResultado.add(titulo, BorderLayout.WEST);
        cabeceraResultado.add(pastillaCantidad, BorderLayout.EAST);

        resultado.setOpaque(false);
        resultado.setLayout(new BoxLayout(resultado, BoxLayout.Y_AXIS));
        resultado.add(izquierda(cabeceraResultado));
        resultado.add(separacion(Tema.ESPACIO_BLOQUE));
        resultado.add(izquierda(tabla));
        resultado.setVisible(false);

        Tarjeta contenedor = new Tarjeta();
        contenedor.setLayout(new BoxLayout(contenedor, BoxLayout.Y_AXIS));
        contenedor.add(izquierda(cabecera(Textos.TITULO_MOVIMIENTOS, Textos.AYUDA_MOVIMIENTOS)));
        contenedor.add(separacion(Tema.ESPACIO_SECCION));
        contenedor.add(izquierda(filaConsulta()));
        contenedor.add(separacion(Tema.ESPACIO_BLOQUE));
        contenedor.add(izquierda(estado));
        contenedor.add(separacion(Tema.ESPACIO_SECCION));
        contenedor.add(izquierda(resultado));

        add(izquierda(contenedor));
    }

    /** El campo con sus botones a la derecha, alineados con su base. */
    private JPanel filaConsulta() {
        JPanel fila = new JPanel(new GridBagLayout());
        fila.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.anchor = GridBagConstraints.SOUTHWEST;
        c.gridx = 0;
        fila.add(campoConEtiqueta(Textos.CODIGO_CUENTA, cuenta, ANCHO_CAMPO), c);
        c.gridx = 1;
        c.insets = new Insets(0, Tema.ESPACIO_BLOQUE, 0, 0);
        fila.add(filaBotones(consultar, cancelar), c);
        c.gridx = 2;
        c.weightx = 1;
        fila.add(Box.createHorizontalGlue(), c);
        return fila;
    }

    // ---- Lectura ----

    public String getCuenta() {
        return cuenta.getText().trim();
    }

    // ---- Eventos ----

    public void alConsultar(Runnable accion) {
        consultar.addActionListener(e -> accion.run());
        cuenta.addActionListener(e -> accion.run());
    }

    // ---- Estado ----

    public void marcarVacio() {
        EstilosUi.marcarError(cuenta, true);
        cuenta.requestFocusInWindow();
    }

    /** Sin movimientos no es un error: se informa sin tabla. */
    public void mostrarSinMovimientos() {
        resultado.setVisible(false);
        estado.mostrarExito(Textos.SIN_MOVIMIENTOS);
    }

    /** Cabecera, cantidad y tabla; la columna «Cuenta de referencia» solo aparece si algún movimiento la tiene. */
    public void mostrarMovimientos(String codigoCuenta, List<FilaMovimiento> filas) {
        boolean conReferencia = filas.stream()
                .anyMatch(f -> f.cuentaReferencia() != null && !f.cuentaReferencia().isBlank());

        List<String> columnas = new ArrayList<>(List.of(Textos.NUMERO, Textos.FECHA, Textos.TIPO, Textos.ACCION,
                Textos.IMPORTE, Textos.EMPLEADO_COLUMNA));
        boolean[] derecha = {true, false, false, false, true, false, false};
        boolean[] pastillas = {false, false, false, true, false, false, false};
        int[] pesos = {6, 10, 16, 9, 12, 22, 15};
        if (conReferencia) {
            columnas.add(Textos.CUENTA_REFERENCIA);
        }
        List<String[]> datos = new ArrayList<>();
        for (FilaMovimiento f : filas) {
            List<String> fila = new ArrayList<>(List.of(valor(f.numero()), Formato.fecha(f.fecha()), valor(f.tipo()),
                    Formato.accion(f.accion()), Formato.moneda(f.importe()), valor(f.empleado())));
            if (conReferencia) {
                fila.add(valor(f.cuentaReferencia()));
            }
            datos.add(fila.toArray(new String[0]));
        }
        tabla.setDatos(columnas.toArray(new String[0]), java.util.Arrays.copyOf(derecha, columnas.size()),
                java.util.Arrays.copyOf(pesos, columnas.size()),
                java.util.Arrays.copyOf(pastillas, columnas.size()), datos);
        titulo.setText(Textos.movimientosDe(codigoCuenta));
        pastillaCantidad.removeAll();
        pastillaCantidad.add(new Pastilla(Textos.cantidadMovimientos(filas.size()), Pastilla.Tono.MARCA));
        pastillaCantidad.revalidate();
        estado.ocultar();
        resultado.setVisible(true);
        revalidate();
        repaint();
    }

    private static String valor(String texto) {
        return texto == null ? "" : texto;
    }

    @Override
    protected void ocultarResultado() {
        resultado.setVisible(false);
    }

    @Override
    public void alMostrar() {
        limpiarMarcas();
        cuenta.setText("");
        ocultarResultado();
        estado.ocultar();
        cuenta.requestFocusInWindow();
    }
}
