package ec.edu.monster.vista;

import ec.edu.monster.vista.estilo.EstilosUi;
import ec.edu.monster.vista.estilo.PanelRedondeado;
import ec.edu.monster.vista.estilo.TablaDatos;
import ec.edu.monster.vista.estilo.Tema;
import java.awt.BorderLayout;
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
 * Consultar movimientos, a todo el ancho: tarjeta con Código de cuenta y sus botones, la zona de estado y, debajo,
 * «Movimientos de la cuenta…» con su cantidad y la tabla con filas cebra y la acción como píldora.
 */
public class MovimientoVista extends VistaBase {

    private static final int ANCHO_CAMPO = 420;
    /** Posición de la columna «Acción» en la tabla, que se muestra como píldora. */
    private static final int COLUMNA_ACCION = 3;

    private final JTextField cuenta = EstilosUi.campoTexto(null);
    private final JButton consultar = EstilosUi.botonPrimario(Textos.CONSULTAR);
    private final JLabel titulo = new JLabel();
    private final JLabel cantidad = new JLabel();
    private final TablaDatos tabla = new TablaDatos();
    private final JPanel resultado = new JPanel();

    public MovimientoVista() {
        super(0);
        registrar(cuenta, consultar, cancelar);
        tabla.setColumnaEstado(COLUMNA_ACCION);

        titulo.setFont(EstilosUi.fuente(Font.BOLD, Tema.TAM_CUERPO));
        titulo.setForeground(Tema.TEXTO);
        cantidad.setFont(EstilosUi.fuente(Font.PLAIN, Tema.TAM_MENSAJE));
        cantidad.setForeground(Tema.TEXTO_SECUNDARIO);
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.add(titulo, BorderLayout.WEST);
        cabecera.add(cantidad, BorderLayout.EAST);

        resultado.setOpaque(false);
        resultado.setLayout(new BoxLayout(resultado, BoxLayout.Y_AXIS));
        resultado.add(izquierda(cabecera));
        resultado.add(separacion(Tema.ESPACIO_BLOQUE));
        resultado.add(izquierda(tabla));
        resultado.setVisible(false);

        PanelRedondeado formulario = tarjeta();
        formulario.add(izquierda(filaConsulta()));
        formulario.add(separacion(Tema.ESPACIO_BLOQUE));
        formulario.add(izquierda(estado));

        add(anchoCompleto(formulario));
        add(separacion(Tema.ESPACIO_SECCION));
        add(izquierda(resultado));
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
        boolean conReferencia = filas.stream().anyMatch(f -> f.cuentaReferencia() != null && !f.cuentaReferencia().isBlank());

        List<String> columnas = new ArrayList<>(List.of(Textos.NUMERO, Textos.FECHA, Textos.TIPO, Textos.ACCION,
                Textos.IMPORTE, Textos.EMPLEADO_COLUMNA));
        boolean[] derecha = {true, false, false, false, true, false, false};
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
                java.util.Arrays.copyOf(pesos, columnas.size()), datos);
        titulo.setText(Textos.movimientosDe(codigoCuenta));
        cantidad.setText(Textos.cantidadMovimientos(filas.size()));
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
