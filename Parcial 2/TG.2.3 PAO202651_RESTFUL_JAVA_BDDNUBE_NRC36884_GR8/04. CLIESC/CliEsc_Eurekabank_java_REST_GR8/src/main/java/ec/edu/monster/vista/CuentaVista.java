package ec.edu.monster.vista;

import ec.edu.monster.vista.estilo.EstilosUi;
import ec.edu.monster.vista.estilo.Tarjeta;
import ec.edu.monster.vista.estilo.TarjetaResultado;
import ec.edu.monster.vista.estilo.Tema;
import java.awt.FlowLayout;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Depósito y retiro: tarjeta con el encabezado, Código de cuenta, Importe, botones, zona de estado y la tarjeta del
 * movimiento realizado. Una sola clase para las dos operaciones: cambian el título y el botón principal.
 */
public class CuentaVista extends VistaBase {

    public enum Tipo {
        DEPOSITO(Textos.TITULO_DEPOSITO, Textos.DEPOSITAR, Textos.AYUDA_DEPOSITO),
        RETIRO(Textos.TITULO_RETIRO, Textos.RETIRAR, Textos.AYUDA_RETIRO);

        private final String titulo;
        private final String boton;
        private final String ayuda;

        Tipo(String titulo, String boton, String ayuda) {
            this.titulo = titulo;
            this.boton = boton;
            this.ayuda = ayuda;
        }

        public String getTitulo() {
            return titulo;
        }

        public String getAyuda() {
            return ayuda;
        }
    }

    /** Campos de la pantalla, en orden. */
    public enum Campo { CUENTA, IMPORTE }

    private final Tipo tipo;
    private final JTextField cuenta = EstilosUi.campoTexto(null);
    private final JTextField importe = EstilosUi.campoTexto(null);
    private final JButton principal;
    private final JPanel tarjeta = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));

    public CuentaVista(Tipo tipo) {
        super(Tema.ANCHO_CONTENIDO_FORMULARIO);
        this.tipo = tipo;
        this.principal = EstilosUi.botonPrimario(tipo.boton);
        registrar(cuenta, importe, principal, cancelar);
        tarjeta.setOpaque(false);
        tarjeta.setVisible(false);

        Tarjeta formulario = new Tarjeta();
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.add(izquierda(cabecera(tipo.titulo, tipo.ayuda)));
        formulario.add(separacion(Tema.ESPACIO_SECCION));
        formulario.add(izquierda(EstilosUi.etiqueta(Textos.CODIGO_CUENTA)));
        formulario.add(izquierda(cuenta));
        formulario.add(separacion(Tema.ESPACIO_BLOQUE));
        formulario.add(izquierda(EstilosUi.etiqueta(Textos.IMPORTE)));
        formulario.add(izquierda(importe));
        formulario.add(separacion(Tema.ESPACIO_SECCION));
        formulario.add(izquierda(filaBotones(principal, cancelar)));
        formulario.add(separacion(Tema.ESPACIO_BLOQUE));
        formulario.add(izquierda(estado));
        formulario.add(separacion(Tema.ESPACIO_SECCION));
        formulario.add(izquierda(tarjeta));

        add(izquierda(formulario));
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
