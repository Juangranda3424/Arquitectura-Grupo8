package ec.edu.monster.vista;

import java.util.List;

/**
 * Pantalla de inicio (iniciar sesión, cambiar de tema o salir) y formulario de login. Las claves se muestran en texto
 * plano al digitarlas: es una limitación del cliente de consola (decisión del 2026-10-26).
 */
public class AutenticacionVista extends VistaBase {

    /** @return 0 si elige iniciar sesión, -1 si elige salir */
    public int elegirInicio() {
        while (true) {
            int opcion = elegir(Textos.MARCA, cabecera(),
                    List.of(Textos.INICIAR_SESION, Textos.OPCION_TEMA), Textos.SALIR);
            if (opcion == 1) {
                Consola.cambiarTema();
                Marca.portada();
                mostrarExito(Marca.temaActual());
                continue;
            }
            return opcion == 0 ? 0 : -1;
        }
    }

    public void mostrarFormulario() {
        mostrarTitulo(Textos.TITULO_LOGIN);
        mostrar(Textos.AYUDA_LOGIN);
    }

    public String pedirUsuario() {
        return pedir(Textos.USUARIO);
    }

    public String pedirClave() {
        return pedir(Textos.CLAVE);
    }

    /** Marca, subtítulo e integrantes que acompañan a la marca del recuadro de acceso. */
    private static List<Consola.Celda> cabecera() {
        return List.of(
                Consola.Celda.con(Textos.SUBTITULO, Consola.codigo(Tema.Rol.ACENTO)),
                Consola.Celda.con(Textos.INTEGRANTES, Consola.codigo(Tema.Rol.APAGADO)),
                Consola.Celda.con(Textos.CLIENTE, Consola.codigo(Tema.Rol.APAGADO)),
                Consola.Celda.de(""));
    }
}
