package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.api.AccesoMashup;
import ec.edu.monster.mashup.api.ClienteMashup;
import ec.edu.monster.mashup.api.ExcepcionMashup;
import ec.edu.monster.mashup.modelo.CuentaResumen;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * Convertir es una consulta (no cambia nada), por eso todo llega por GET:
 * {@code /mashup/conversion?cuenta=1&destino=EUR} o {@code /mashup/conversion?importe=100&origen=USD&destino=EUR}.
 * La tasa la obtiene el servidor de Frankfurter.
 */
@WebServlet(name = "ConversionMashupServlet", urlPatterns = "/mashup/conversion")
public class ConversionMashupServlet extends ServletMashup {

    private static final List<String> MONEDAS =
            List.of("USD", "EUR", "GBP", "JPY", "CHF", "CAD", "MXN", "COP", "PEN", "BRL", "CNY");

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        AccesoMashup acceso = ContextoMashup.acceso(peticion);
        ClienteMashup cliente = ContextoMashup.cliente();
        List<CuentaResumen> propias = cliente.cuentas(acceso);
        peticion.setAttribute("cuentas", propias);
        peticion.setAttribute("monedas", MONEDAS);

        String idCuenta = peticion.getParameter("cuenta");
        String importe = peticion.getParameter("importe");
        String destino = codigo(peticion.getParameter("destino"));
        try {
            if (idCuenta != null) {
                CuentaResumen cuenta = propias.stream()
                        .filter(c -> c.getId().toString().equals(idCuenta))
                        .findFirst()
                        .orElseThrow(() -> new ExcepcionMashup("MSH-001", "La cuenta no existe"));
                // Se publica antes de consultar: si la API falla, el saldo se muestra igual
                peticion.setAttribute("seleccionada", cuenta);
                peticion.setAttribute("conversion", cliente.convertirCuenta(acceso, idCuenta, destino));
            } else if (importe != null) {
                peticion.setAttribute("conversion", cliente.convertirImporte(acceso, importe,
                        codigo(peticion.getParameter("origen")), destino));
            }
        } catch (ExcepcionMashup e) {
            ContextoMashup.soloNegocio(e);
            peticion.setAttribute("error", e.getMessage());
        }
        ContextoMashup.mostrar(peticion, respuesta, "conversion");
    }

    private static String codigo(String texto) {
        return texto == null ? null : texto.trim().toUpperCase(Locale.ROOT);
    }
}
