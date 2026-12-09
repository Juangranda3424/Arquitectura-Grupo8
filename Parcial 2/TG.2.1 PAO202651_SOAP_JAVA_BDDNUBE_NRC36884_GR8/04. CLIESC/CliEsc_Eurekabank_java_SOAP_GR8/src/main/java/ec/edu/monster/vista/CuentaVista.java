package ec.edu.monster.vista;

import ec.edu.monster.vista.estilo.EstilosUi;
import ec.edu.monster.vista.estilo.TarjetaResultado;
import ec.edu.monster.vista.estilo.Tema;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Depósito y retiro (docs/PANTALLAS.md §5.3): encabezado · Código de cuenta · Importe · botones · zona de estado · tarjeta.
 * Una sola clase para las dos operaciones: cambian el título y el botón principal.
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
    private final JPanel tarjeta = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));

    public CuentaVista(Tipo tipo) {
        super(Tema.ANCHO_CONTENIDO_FORMULARIO, Tema.PANEL_SOBRE_IMAGEN);
        this.tipo = tipo;
        this.principal = EstilosUi.botonPrimario(tipo.boton);
        registrar(cuenta, importe, principal, cancelar);
        tarjeta.setOpaque(false);
        tarjeta.setVisible(false);

        add(izquierda(EstilosUi.encabezadoPantalla(tipo.titulo)));
        add(separacion(Tema.ESPACIO_SECCION));
        add(izquierda(EstilosUi.etiqueta(Textos.CODIGO_CUENTA)));
        add(izquierda(cuenta));
        add(separacion(Tema.ESPACIO_BLOQUE));
        add(izquierda(EstilosUi.etiqueta(Textos.IMPORTE)));
        add(izquierda(importe));
        add(separacion(Tema.ESPACIO_SECCION));
        add(filaBotones(principal, cancelar));
        add(separacion(Tema.ESPACIO_BLOQUE));
        add(izquierda(estado));
        add(izquierda(tarjeta));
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
        tarjeta.removeAll();
        tarjeta.add(crearTarjeta(datos));
        tarjeta.setVisible(true);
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
        tarjeta.setVisible(false);
        tarjeta.removeAll();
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
