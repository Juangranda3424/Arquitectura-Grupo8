package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.api.AccesoMashup;
import ec.edu.monster.mashup.api.ExcepcionMashup;
import ec.edu.monster.mashup.modelo.ComercioResumen;
import ec.edu.monster.mashup.modelo.SolicitudComercio;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** Alta de comercios y lista con sus códigos QR. Solo el administrador (lo exige el filtro y también el servidor). */
@WebServlet(name = "ComercioMashupServlet", urlPatterns = "/mashup/admin/comercios")
public class ComercioMashupServlet extends ServletMashup {

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        ContextoMashup.recuperarAviso(peticion, "exito");
        ContextoMashup.recuperarAviso(peticion, "error");
        mostrar(peticion, respuesta, ContextoMashup.acceso(peticion));
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        AccesoMashup acceso = ContextoMashup.acceso(peticion);
        SolicitudComercio solicitud = new SolicitudComercio(
                peticion.getParameter("nombre"), peticion.getParameter("ruc"),
                peticion.getParameter("direccion"), peticion.getParameter("telefono"),
                peticion.getParameter("correo"));
        try {
            ContextoMashup.cliente().registrarComercio(acceso, solicitud);
            ContextoMashup.guardarAviso(peticion, "exito", "Comercio registrado correctamente");
            ContextoMashup.redirigir(peticion, respuesta, "/admin/comercios");
        } catch (ExcepcionMashup e) {
            ContextoMashup.soloNegocio(e);
            // Se vuelve a mostrar el formulario conservando lo escrito
            peticion.setAttribute("error", e.getMessage());
            peticion.setAttribute("solicitud", solicitud);
            mostrar(peticion, respuesta, acceso);
        }
    }

    private void mostrar(HttpServletRequest peticion, HttpServletResponse respuesta, AccesoMashup acceso)
            throws ServletException, IOException {
        List<ComercioResumen> comercios = ContextoMashup.cliente().comercios(acceso);
        peticion.setAttribute("comercios", comercios);
        String idQr = peticion.getParameter("qr");
        comercios.stream()
                .filter(c -> c.getIdQR() != null && c.getIdQR().toString().equals(idQr))
                .findFirst()
                .ifPresent(c -> peticion.setAttribute("seleccionado", c));
        ContextoMashup.mostrar(peticion, respuesta, "comercios");
    }
}
