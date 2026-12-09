package ec.edu.monster.mashup.controlador;

import com.google.gson.Gson;
import ec.edu.monster.mashup.api.ExcepcionMashup;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Las agencias en JSON para el mapa. El navegador nunca llama al servidor REST: este servlet lo hace en su nombre
 * con las credenciales de la sesión y entrega solo los datos que el mapa necesita.
 */
@WebServlet(name = "AgenciasApiMashupServlet", urlPatterns = "/mashup/api/agencias")
public class AgenciasApiMashupServlet extends ServletMashup {

    private static final Gson GSON = new Gson();

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        respuesta.setContentType("application/json");
        respuesta.setCharacterEncoding("UTF-8");
        try {
            respuesta.getWriter().write(GSON.toJson(ContextoMashup.cliente().agencias(ContextoMashup.acceso(peticion))));
        } catch (ExcepcionMashup e) {
            respuesta.setStatus(e.esSesionNoValida() ? HttpServletResponse.SC_UNAUTHORIZED
                    : HttpServletResponse.SC_BAD_GATEWAY);
            respuesta.getWriter().write("{\"error\":\"No fue posible consultar las agencias\"}");
        }
    }
}
