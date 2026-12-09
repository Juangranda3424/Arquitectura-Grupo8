package ec.edu.monster.vista;

import ec.edu.monster.vista.estilo.EstilosUi;
import ec.edu.monster.vista.estilo.PanelRedondeado;
import ec.edu.monster.vista.estilo.Tema;
import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Pantalla de acceso: tarjeta centrada con el titular · Usuario · Clave · Iniciar sesión · zona de estado y el pie con
 * los integrantes del grupo. Se muestra en la disposición dividida, junto al panel de marca.
 * Pasiva: lee lo escrito y avisa de los eventos.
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

        PanelRedondeado panel = tarjeta();
        panel.add(izquierda(EstilosUi.chip(Textos.SUBTITULO_MARCA)));
        panel.add(separacion(Tema.ESPACIO_BLOQUE));
        panel.add(izquierda(EstilosUi.titulo(Textos.TITULAR_ACCESO)));
        panel.add(separacion(2));
        panel.add(izquierda(EstilosUi.subtitulo(Textos.SUBTITULO_LOGIN)));
        panel.add(separacion(18));
        panel.add(izquierda(EstilosUi.etiqueta(Textos.USUARIO)));
        panel.add(izquierda(usuario));
        panel.add(separacion(12));
        panel.add(izquierda(EstilosUi.etiqueta(Textos.CLAVE)));
        panel.add(izquierda(clave));
        panel.add(separacion(18));
        panel.add(anchoCompleto(entrar));
        panel.add(separacion(12));
        panel.add(izquierda(estado));
        panel.add(separacion(16));
        panel.add(izquierda(EstilosUi.menudo(Textos.MIEMBROS_GRUPO)));
        add(anchoCompleto(panel));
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
