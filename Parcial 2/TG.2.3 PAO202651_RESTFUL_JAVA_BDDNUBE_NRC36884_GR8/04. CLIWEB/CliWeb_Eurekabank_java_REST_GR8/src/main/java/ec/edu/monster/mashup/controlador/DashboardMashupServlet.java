package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.modelo.OpcionMenu;
import ec.edu.monster.mashup.modelo.UsuarioSesion;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Panel principal del Mashup. La raíz {@code /mashup} lleva a él (sin sesión, el filtro envía al login). */
@WebServlet(name = "DashboardMashupServlet", urlPatterns = {"/mashup", "/mashup/", "/mashup/dashboard"})
public class DashboardMashupServlet extends ServletMashup {

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        if (!"/mashup/dashboard".equals(peticion.getServletPath())) {
            ContextoMashup.redirigir(peticion, respuesta, "/dashboard");
            return;
        }
        peticion.setAttribute("opciones", opcionesPara(ContextoMashup.usuario(peticion)));
        ContextoMashup.mostrar(peticion, respuesta, "dashboard");
    }

    /** Los módulos que ve cada rol. Las rutas son relativas al contexto de la aplicación. */
    static List<OpcionMenu> opcionesPara(UsuarioSesion usuario) {
        List<OpcionMenu> opciones = new ArrayList<>();
        if (!usuario.isAdmin()) {
            opciones.add(new OpcionMenu("Mis cuentas", "Consultar cuentas y saldos", "/mashup/cuentas", "wallet"));
            opciones.add(new OpcionMenu("Movimientos", "Historial, depósitos y retiros", "/mashup/movimientos",
                    "arrow-left-right"));
            opciones.add(new OpcionMenu("Conversión monetaria", "Consultar tasas externas", "/mashup/conversion",
                    "coins"));
            opciones.add(new OpcionMenu("Pagar con QR", "Pagar a establecimientos", "/mashup/pago-qr", "qr-code"));
            opciones.add(new OpcionMenu("Historial de pagos", "Consultar comprobantes", "/mashup/pagos/historial",
                    "history"));
        }
        if (usuario.isAdmin()) {
            opciones.add(new OpcionMenu("Comercios", "Registrar comercios y generar QR", "/mashup/admin/comercios",
                    "store"));
        }
        opciones.add(new OpcionMenu("Agencias y rutas", "Ubicar agencias en el mapa", "/mashup/agencias", "map-pin"));
        opciones.add(new OpcionMenu("Mi perfil", "Consultar información personal", "/mashup/perfil", "user"));
        return opciones;
    }
}
