package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.api.AccesoMashup;
import ec.edu.monster.mashup.api.ExcepcionMashup;
import ec.edu.monster.mashup.modelo.UsuarioSesion;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Acceso al Mashup. Tiene sus propias credenciales (usuarios de la banca en línea, distintos de los empleados del SOA); la
 * verificación (BCrypt, bloqueo por intentos) es del servidor.
 */
@WebServlet(name = "LoginMashupServlet", urlPatterns = "/mashup/login")
public class LoginMashupServlet extends ServletMashup {

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        if (ContextoMashup.usuarioOpcional(peticion) != null) {
            ContextoMashup.redirigir(peticion, respuesta, "/dashboard");
            return;
        }
        ContextoMashup.mostrar(peticion, respuesta, "login");
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String usuario = peticion.getParameter("username");
        String clave = peticion.getParameter("password");
        try {
            UsuarioSesion sesion = ContextoMashup.cliente().login(usuario, clave);
            ContextoMashup.iniciar(peticion, sesion, new AccesoMashup(usuario.trim(), clave));
            ContextoMashup.redirigir(peticion, respuesta, "/dashboard");
        } catch (ExcepcionMashup e) {
            peticion.setAttribute("error", e.getMessage());
            peticion.setAttribute("username", usuario);   // la clave nunca vuelve a la página
            ContextoMashup.mostrar(peticion, respuesta, "login");
        }
    }
}
