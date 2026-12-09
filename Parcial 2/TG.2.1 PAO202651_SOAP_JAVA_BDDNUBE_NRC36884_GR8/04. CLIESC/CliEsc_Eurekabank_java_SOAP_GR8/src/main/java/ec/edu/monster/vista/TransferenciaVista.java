package ec.edu.monster.vista;

import ec.edu.monster.vista.estilo.EstilosUi;
import ec.edu.monster.vista.estilo.FlechaDireccion;
import ec.edu.monster.vista.estilo.PanelRedondeado;
import ec.edu.monster.vista.estilo.Tema;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Transferencia: tarjeta con [origen → destino] · Importe · botones · zona de estado y, al terminar, las dos tarjetas
 * de resultado (origen y destino) en fila.
 */
public class TransferenciaVista extends VistaBase {

    /** Campos de la pantalla, en orden. */
    public enum Campo { ORIGEN, DESTINO, IMPORTE }

    private static final int ANCHO_IMPORTE = 280;
    private static final int ALTO_FLECHA = 24;

    private final JTextField origen = EstilosUi.campoTexto(null);
    private final JTextField destino = EstilosUi.campoTexto(null);
    private final JTextField importe = EstilosUi.campoTexto(null);
    private final JButton principal = EstilosUi.botonPrimario(Textos.TRANSFERIR);
    private final JPanel tarjetas = new JPanel(new FlowLayout(FlowLayout.LEFT, Tema.ESPACIO_BLOQUE, 0));

    public TransferenciaVista() {
        super(Tema.ANCHO_CONTENIDO_AMPLIO);
        registrar(origen, destino, importe, principal, cancelar);
        tarjetas.setOpaque(false);
        tarjetas.setVisible(false);

        PanelRedondeado panel = tarjeta();
        panel.add(izquierda(filaCuentas()));
        panel.add(separacion(Tema.ESPACIO_BLOQUE));
        panel.add(izquierda(campoConEtiqueta(Textos.IMPORTE, importe, ANCHO_IMPORTE)));
        panel.add(separacion(18));
        panel.add(filaBotones(principal, cancelar));
        panel.add(separacion(14));
        panel.add(izquierda(estado));
        panel.add(separacion(12));
        panel.add(izquierda(tarjetas));

        add(anchoCompleto(panel));
    }

    /** Origen y destino en horizontal, con la flecha entre ambos alineada con los campos. */
    private JPanel filaCuentas() {
        JPanel fila = new JPanel(new GridBagLayout());
        fila.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.SOUTH;

        c.gridx = 0;
        fila.add(campoConEtiqueta(Textos.CUENTA_ORIGEN, origen, 0), c);

        GridBagConstraints flecha = new GridBagConstraints();
        flecha.gridx = 1;
        flecha.gridy = 0;
        flecha.anchor = GridBagConstraints.SOUTH;
        flecha.insets = new Insets(0, Tema.ESPACIO_BLOQUE, (Tema.ALTURA_CONTROL - ALTO_FLECHA) / 2, Tema.ESPACIO_BLOQUE);
        fila.add(new FlechaDireccion(), flecha);

        c.gridx = 2;
        fila.add(campoConEtiqueta(Textos.CUENTA_DESTINO, destino, 0), c);
        return fila;
    }

    // ---- Lectura ----

    public String getOrigen() {
        return origen.getText().trim();
    }

    public String getDestino() {
        return destino.getText().trim();
    }

    public String getImporte() {
        return importe.getText().trim();
    }

    // ---- Eventos ----

    public void alAceptar(Runnable accion) {
        principal.addActionListener(e -> accion.run());
        origen.addActionListener(e -> accion.run());
        destino.addActionListener(e -> accion.run());
        importe.addActionListener(e -> accion.run());
    }

    // ---- Estado ----

    public void marcarVacio(Campo campo) {
        JTextField objetivo = switch (campo) {
            case ORIGEN -> origen;
            case DESTINO -> destino;
            case IMPORTE -> importe;
        };
        EstilosUi.marcarError(objetivo, true);
        objetivo.requestFocusInWindow();
    }

    /** Muestra el éxito y las dos tarjetas (origen: sale el importe; destino: entra) y vacía los campos. */
    public void mostrarTransferencia(String mensajeExito, DatosMovimiento deOrigen, DatosMovimiento deDestino) {
        estado.mostrarExito(mensajeExito);
        tarjetas.removeAll();
        tarjetas.add(CuentaVista.crearTarjeta(deOrigen));
        tarjetas.add(CuentaVista.crearTarjeta(deDestino));
        tarjetas.setVisible(true);
        origen.setText("");
        destino.setText("");
        importe.setText("");
        revalidate();
        repaint();
    }

    @Override
    protected void ocultarResultado() {
        tarjetas.setVisible(false);
        tarjetas.removeAll();
    }

    @Override
    public void alMostrar() {
        limpiarMarcas();
        origen.setText("");
        destino.setText("");
        importe.setText("");
        ocultarResultado();
        estado.ocultar();
        origen.requestFocusInWindow();
    }
}
