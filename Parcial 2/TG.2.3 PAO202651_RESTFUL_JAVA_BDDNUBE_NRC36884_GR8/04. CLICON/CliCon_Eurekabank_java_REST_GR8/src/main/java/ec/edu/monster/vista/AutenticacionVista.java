package ec.edu.monster.vista;

import java.util.List;

/**
 * Pantalla de inicio (iniciar sesión o salir) y formulario de login. Las claves se muestran en texto plano al
 * digitarlas: es una limitación del cliente de consola (decisión del 2026-10-26).
 */
public class AutenticacionVista extends VistaBase {

    /** @return 0 si elige iniciar sesión, -1 si elige salir */
    public int elegirInicio() {
        mostrarTitulo(Textos.NOMBRE_APLICACION);
        return elegir("", List.of(Textos.INICIAR_SESION), Textos.SALIR);
    }

    public void mostrarFormulario() {
        mostrarTitulo(Textos.TITULO_LOGIN);
    }

    public String pedirUsuario() {
        return pedir(Textos.USUARIO);
    }

    public String pedirClave() {
        return pedir(Textos.CLAVE);
    }
}
