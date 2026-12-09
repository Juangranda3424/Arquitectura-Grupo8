package ec.edu.monster.controlador;

import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.vista.Textos;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Acceso. {@code GET /login} muestra el formulario (o redirige al menú si ya hay sesión), {@code POST /login} autentica y
 * {@code POST /logout} cierra la sesión (sin mensaje). En el login {@code AUTH-001} es una credencial inválida: se muestra su
 * mensaje, la clave nunca vuelve a la página y el usuario se conserva.
 */
@WebServlet(name = "LoginControlador", urlPatterns = {"/login", "/logout"})
public class LoginControlador extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(LoginControlador.class.getName());

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        if ("/logout".equals(peticion.getServletPath())) {
            ContextoWeb.redirigir(peticion, respuesta, "/login");
            return;
        }
        if (ContextoWeb.hayEmpleado(peticion)) {
            ContextoWeb.redirigir(peticion, respuesta, "/menu");
            return;
        }
        String aviso = ContextoWeb.tomarAviso(peticion);
        if (aviso != null) {
            peticion.setAttribute("error", aviso);
        }
        ContextoWeb.mostrar(peticion, respuesta, "login");
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        if ("/logout".equals(peticion.getServletPath())) {
            ContextoWeb.cerrarSesion(peticion, respuesta);
            ContextoWeb.redirigir(peticion, respuesta, "/login");
            return;
        }
        String usuario = ControladorOperacion.texto(peticion.getParameter("usuario"));
        String clave = peticion.getParameter("clave") == null ? "" : peticion.getParameter("clave");
        peticion.setAttribute("usuario", usuario);   // la clave nunca se devuelve a la página
        if (ControladorOperacion.vacio(usuario)) {
            rechazar(peticion, respuesta, Textos.campoObligatorio(Textos.USUARIO), "usuario");
            return;
        }
        if (ControladorOperacion.vacio(clave)) {
            rechazar(peticion, respuesta, Textos.campoObligatorio(Textos.CLAVE), "clave");
            return;
        }
        try {
            ContextoWeb.contexto(peticion).autenticacion().iniciarSesion(usuario, clave);
        } catch (ExcepcionServicio e) {
            rechazar(peticion, respuesta, e.getMessage(), null);
            return;
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Error inesperado en /login", e);
            rechazar(peticion, respuesta, Textos.ERROR_INESPERADO, null);
            return;
        }
        peticion.changeSessionId();   // identificador nuevo tras autenticar: evita la fijación de sesión
        ContextoWeb.redirigir(peticion, respuesta, "/menu");
    }

    private void rechazar(HttpServletRequest peticion, HttpServletResponse respuesta, String mensaje, String invalido)
            throws ServletException, IOException {
        peticion.setAttribute("error", mensaje);
        peticion.setAttribute("invalido", invalido);
        ContextoWeb.mostrar(peticion, respuesta, "login");
    }
}
