package ec.edu.monster.vista;

import ec.edu.monster.vista.estilo.EstilosUi;
import ec.edu.monster.vista.estilo.EtiquetaTema;
import ec.edu.monster.vista.estilo.MonogramaE;
import ec.edu.monster.vista.estilo.Pastilla;
import ec.edu.monster.vista.estilo.Tarjeta;
import ec.edu.monster.vista.estilo.Tema;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Pantalla de acceso: tarjeta con la marca del Grupo 8, Usuario, Clave, Iniciar sesión y zona de estado. Pasiva: lee lo
 * escrito y avisa de los eventos. Se muestra junto al panel de marca, sin barra lateral.
 */
public class LoginVista extends VistaBase {

    /** Campos de la pantalla, en orden. */
    public enum Campo { USUARIO, CLAVE }

    private final JTextField usuario = EstilosUi.campoTexto(null);
    private final JPasswordField clave = EstilosUi.campoContrasenia();
    private final JButton entrar = EstilosUi.botonPrimario(Textos.INICIAR_SESION);

    public LoginVista() {
        super(Tema.ANCHO_COLUMNA);
        registrar(usuario, clave, entrar);

        Tarjeta tarjeta = new Tarjeta();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));

        tarjeta.add(izquierda(marca()));
        tarjeta.add(separacion(Tema.ESPACIO_SECCION));
        JPanel filaPastilla = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filaPastilla.setOpaque(false);
        filaPastilla.add(new Pastilla(Textos.AYUDA_ACCESO, Pastilla.Tono.MARCA));
        tarjeta.add(izquierda(filaPastilla));
        tarjeta.add(separacion(Tema.ESPACIO_SECCION));

        tarjeta.add(izquierda(EstilosUi.etiqueta(Textos.USUARIO)));
        tarjeta.add(izquierda(usuario));
        tarjeta.add(separacion(Tema.ESPACIO_BLOQUE));
        tarjeta.add(izquierda(EstilosUi.etiqueta(Textos.CLAVE)));
        tarjeta.add(izquierda(clave));
        tarjeta.add(separacion(Tema.ESPACIO_SECCION));
        tarjeta.add(izquierda(entrar));
        tarjeta.add(separacion(Tema.ESPACIO_BLOQUE));
        tarjeta.add(izquierda(estado));
        tarjeta.add(separacion(Tema.ESPACIO_SECCION));
        tarjeta.add(izquierda(pie()));

        add(izquierda(tarjeta));
    }

    /** Monograma «E», nombre de la marca y subtítulo del grupo. */
    private static JPanel marca() {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        fila.setOpaque(false);
        fila.add(new MonogramaE(46));
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        EtiquetaTema nombre = new EtiquetaTema(Textos.NOMBRE_APLICACION, Font.BOLD,
                Tema.TAM_TITULO_APLICACION, Tema::texto);
        EtiquetaTema subtitulo = new EtiquetaTema(Textos.SUBTITULO_GRUPO, Font.PLAIN,
                Tema.TAM_ETIQUETA, Tema::textoSuave);
        nombre.setAlignmentX(LEFT_ALIGNMENT);
        subtitulo.setAlignmentX(LEFT_ALIGNMENT);
        textos.add(nombre);
        textos.add(javax.swing.Box.createVerticalStrut(2));
        textos.add(subtitulo);
        fila.add(textos);
        return fila;
    }

    /** Integrantes del grupo y pie del cliente. */
    private static JPanel pie() {
        JPanel columna = new JPanel();
        columna.setOpaque(false);
        columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));
        EtiquetaTema integrantes = new EtiquetaTema(
                "<html><div style='width:" + EstilosUi.anchoHtml(Tema.ANCHO_COLUMNA - 2 * Tema.PADDING_TARJETA)
                        + "px'>" + Textos.INTEGRANTES + "</div></html>",
                Font.PLAIN, Tema.TAM_ETIQUETA, Tema::textoSuave);
        EtiquetaTema pie = new EtiquetaTema(Textos.PIE_CLIENTE, Font.PLAIN, Tema.TAM_ETIQUETA,
                Tema::textoSuave);
        integrantes.setAlignmentX(LEFT_ALIGNMENT);
        pie.setAlignmentX(LEFT_ALIGNMENT);
        columna.add(integrantes);
        columna.add(javax.swing.Box.createVerticalStrut(2));
        columna.add(pie);
        return columna;
    }

    // ---- Lectura ----

    public String getUsuario() {
        return usuario.getText().trim();
    }

    public String getClave() {
        return new String(clave.getPassword());
    }

    // ---- Eventos ----

    /** Botón, o Enter en cualquiera de los dos campos. */
    public void alIniciarSesion(Runnable accion) {
        entrar.addActionListener(e -> accion.run());
        usuario.addActionListener(e -> accion.run());
        clave.addActionListener(e -> accion.run());
    }

    // ---- Estado ----

    public void marcarVacio(Campo campo) {
        EstilosUi.marcarError(campo == Campo.USUARIO ? usuario : clave, true);
    }

    public void limpiarClave() {
        clave.setText("");
    }

    @Override
    public void alMostrar() {
        limpiarMarcas();
        clave.setText("");
        estado.ocultar();
        usuario.requestFocusInWindow();
    }

    /** Vuelve al campo de usuario tras un error (el usuario se conserva). */
    public void enfocarUsuario() {
        usuario.requestFocusInWindow();
    }
}
