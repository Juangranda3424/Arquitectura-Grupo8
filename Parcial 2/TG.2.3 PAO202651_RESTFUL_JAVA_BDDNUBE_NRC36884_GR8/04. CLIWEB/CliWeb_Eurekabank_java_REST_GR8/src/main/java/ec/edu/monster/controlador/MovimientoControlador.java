package ec.edu.monster.controlador;

import ec.edu.monster.dto.RespuestaMovimientosDto;
import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.vista.FilaMovimiento;
import ec.edu.monster.vista.TablaMovimientos;
import ec.edu.monster.vista.Textos;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Consultar movimientos ({@code /movimientos}). No cambia saldos, así que el {@code POST} devuelve la página directamente
 * (no usa Post/Redirect/Get). Una cuenta sin movimientos no es un error: se informa sin tabla. Las filas conservan el orden
 * del servidor.
 */
@WebServlet(name = "MovimientoControlador", urlPatterns = "/movimientos")
public class MovimientoControlador extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(MovimientoControlador.class.getName());

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        ContextoWeb.mostrar(peticion, respuesta, "movimientos");
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String cuenta = ControladorOperacion.texto(peticion.getParameter("cuenta"));
        peticion.setAttribute("cuenta", cuenta);
        if (ControladorOperacion.vacio(cuenta)) {
            peticion.setAttribute("error", Textos.campoObligatorio(Textos.CODIGO_CUENTA));
            peticion.setAttribute("invalido", "cuenta");
            ContextoWeb.mostrar(peticion, respuesta, "movimientos");
            return;
        }
        try {
            RespuestaMovimientosDto r = ContextoWeb.contexto(peticion).movimientos().consultar(cuenta);
            List<FilaMovimiento> filas = r.getMovimientos().stream()
                    .map(m -> new FilaMovimiento(m.getNumeroMovimiento(), m.getFecha(), m.getTipoMovimiento(),
                            m.getAccion(), m.getImporte(), m.getEmpleadoNombre(), m.getCuentaReferencia()))
                    .toList();
            peticion.setAttribute("cuentaConsultada", cuenta);
            if (filas.isEmpty()) {
                peticion.setAttribute("sinMovimientos", Textos.SIN_MOVIMIENTOS);
            } else {
                peticion.setAttribute("tabla", TablaMovimientos.de(filas));
            }
        } catch (ExcepcionServicio e) {
            if (ContextoWeb.AUTH_001.equals(e.getCodigo())) {
                ContextoWeb.sesionNoValida(peticion, respuesta);
                return;
            }
            peticion.setAttribute("error", e.getMessage());
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Error inesperado en /movimientos", e);
            peticion.setAttribute("error", Textos.ERROR_INESPERADO);
        }
        ContextoWeb.mostrar(peticion, respuesta, "movimientos");
    }
}
