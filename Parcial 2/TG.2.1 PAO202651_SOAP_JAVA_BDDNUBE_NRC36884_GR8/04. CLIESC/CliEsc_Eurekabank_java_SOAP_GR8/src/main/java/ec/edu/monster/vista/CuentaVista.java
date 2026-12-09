package ec.edu.monster.vista;

import ec.edu.monster.vista.estilo.EstilosUi;
import ec.edu.monster.vista.estilo.PanelRedondeado;
import ec.edu.monster.vista.estilo.TarjetaResultado;
import ec.edu.monster.vista.estilo.Tema;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Depósito y retiro: tarjeta con Código de cuenta · Importe · botones · zona de estado y, al terminar, la tarjeta del
 * movimiento. Una sola clase para las dos operaciones: cambian el título y el botón principal.
 */
public class CuentaVista extends VistaBase {

    public enum Tipo {
        DEPOSITO(Textos.TITULO_DEPOSITO, Textos.DEPOSITAR),
        RETIRO(Textos.TITULO_RETIRO, Textos.RETIRAR);

        private final String titulo;
        private final String boton;

        Tipo(String titulo, String boton) {
            this.titulo = titulo;
            this.boton = boton;
        }
    }

    /** Campos de la pantalla, en orden. */
    public enum Campo { CUENTA, IMPORTE }

    private final Tipo tipo;
    private final JTextField cuenta = EstilosUi.campoTexto(null);
    private final JTextField importe = EstilosUi.campoTexto(null);
    private final JButton principal;
    private final JPanel resultado = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));

    public CuentaVista(Tipo tipo) {
        super(Tema.ANCHO_CONTENIDO_FORMULARIO);
        this.tipo = tipo;
        this.principal = EstilosUi.botonPrimario(tipo.boton);
        registrar(cuenta, importe, principal, cancelar);
        resultado.setOpaque(false);
        resultado.setVisible(false);

        PanelRedondeado panel = tarjeta();
        panel.add(izquierda(EstilosUi.etiqueta(Textos.CODIGO_CUENTA)));
        panel.add(izquierda(cuenta));
        panel.add(separacion(12));
        panel.add(izquierda(EstilosUi.etiqueta(Textos.IMPORTE)));
        panel.add(izquierda(importe));
        panel.add(separacion(18));
        panel.add(filaBotones(principal, cancelar));
        panel.add(separacion(14));
        panel.add(izquierda(estado));
        panel.add(separacion(12));
        panel.add(izquierda(resultado));

        add(anchoCompleto(panel));
    }

    // ---- Lectura ----

    public Tipo getTipo() {
        return tipo;
    }

    public String getCuenta() {
        return cuenta.getText().trim();
    }

    public String getImporte() {
        return importe.getText().trim();
    }

    // ---- Eventos ----

    /** Botón principal, o Enter en cualquiera de los dos campos. */
    public void alAceptar(Runnable accion) {
        principal.addActionListener(e -> accion.run());
        cuenta.addActionListener(e -> accion.run());
        importe.addActionListener(e -> accion.run());
    }

    // ---- Estado ----

    public void marcarVacio(Campo campo) {
        JTextField destino = campo == Campo.CUENTA ? cuenta : importe;
        EstilosUi.marcarError(destino, true);
        destino.requestFocusInWindow();
    }

    /** Muestra la tarjeta del movimiento realizado y deja los campos vacíos para la siguiente operación. */
    public void mostrarMovimiento(DatosMovimiento datos) {
        resultado.removeAll();
        resultado.add(crearTarjeta(datos));
        resultado.setVisible(true);
        cuenta.setText("");
        importe.setText("");
        revalidate();
        repaint();
    }

    static TarjetaResultado crearTarjeta(DatosMovimiento d) {
        return new TarjetaResultado(d.estado(), d.suma(), Formato.monedaConSigno(d.importe(), d.suma()),
                Formato.moneda(d.saldoAnterior()) + " → " + Formato.moneda(d.saldoNuevo()),
                Textos.pieMovimiento(d.cuenta(), d.numeroMovimiento()));
    }

    @Override
    protected void ocultarResultado() {
        resultado.setVisible(false);
        resultado.removeAll();
    }

    @Override
    public void alMostrar() {
        limpiarMarcas();
        cuenta.setText("");
        importe.setText("");
        ocultarResultado();
        estado.ocultar();
        cuenta.requestFocusInWindow();
    }
}
