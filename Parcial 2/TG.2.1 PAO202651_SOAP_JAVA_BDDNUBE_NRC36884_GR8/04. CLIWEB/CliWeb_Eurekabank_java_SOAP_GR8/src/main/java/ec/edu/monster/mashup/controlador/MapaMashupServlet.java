package ec.edu.monster.mashup.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Mapa de agencias y rutas (Leaflet, OpenStreetMap, geolocalización y OSRM se usan desde el navegador). */
@WebServlet(name = "MapaMashupServlet", urlPatterns = "/mashup/agencias")
public class MapaMashupServlet extends ServletMashup {

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        ContextoMashup.mostrar(peticion, respuesta, "agencias");
    }
}
