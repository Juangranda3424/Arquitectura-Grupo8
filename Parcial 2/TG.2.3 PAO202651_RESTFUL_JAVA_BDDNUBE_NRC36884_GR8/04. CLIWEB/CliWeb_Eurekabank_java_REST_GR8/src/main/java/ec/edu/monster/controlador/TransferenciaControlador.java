package ec.edu.monster.controlador;

import ec.edu.monster.dto.RespuestaTransferenciaDto;
import ec.edu.monster.vista.DatosMovimiento;
import ec.edu.monster.vista.Textos;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * Transferencia ({@code /transferencia}). Valida vacíos en el orden de la pantalla (origen, destino, importe) y, si sale bien,
 * deja el mensaje de éxito y las dos tarjetas: el origen como salida y el destino como ingreso.
 */
@WebServlet(name = "TransferenciaControlador", urlPatterns = "/transferencia")
public class TransferenciaControlador extends ControladorOperacion {

    @Override
    String vista() {
        return "transferencia";
    }

    @Override
    void preparar(HttpServletRequest peticion) {
        peticion.setAttribute("accion", peticion.getServletPath());
    }

    @Override
    void ejecutar(HttpServletRequest peticion, ContextoEmpleado contexto, Map<String, Object> flash) {
        String origen = texto(peticion.getParameter("origen"));
        String destino = texto(peticion.getParameter("destino"));
        String importe = texto(peticion.getParameter("importe"));
        if (vacio(origen)) {
            falta(peticion, flash, Textos.CUENTA_ORIGEN, "origen");
            return;
        }
        if (vacio(destino)) {
            falta(peticion, flash, Textos.CUENTA_DESTINO, "destino");
            return;
        }
        if (vacio(importe)) {
            falta(peticion, flash, Textos.IMPORTE, "importe");
            return;
        }
        RespuestaTransferenciaDto r = contexto.cuentas().transferir(origen, destino, importe);
        flash.put("exito", Textos.EXITO_TRANSFERENCIA);
        flash.put("tarjetaOrigen", new DatosMovimiento(Textos.CUENTA_ORIGEN, false, r.getImporte(),
                r.getSaldoAnteriorOrigen(), r.getSaldoNuevoOrigen(), r.getCuentaOrigen(), r.getNumeroMovimientoOrigen()));
        flash.put("tarjetaDestino", new DatosMovimiento(Textos.CUENTA_DESTINO, true, r.getImporte(),
                r.getSaldoAnteriorDestino(), r.getSaldoNuevoDestino(), r.getCuentaDestino(),
                r.getNumeroMovimientoDestino()));
    }

    private void falta(HttpServletRequest peticion, Map<String, Object> flash, String etiqueta, String campo) {
        flash.put("error", Textos.campoObligatorio(etiqueta));
        flash.put("invalido", campo);
        conservarLoEscrito(peticion, flash);
    }

    @Override
    void conservarLoEscrito(HttpServletRequest peticion, Map<String, Object> flash) {
        flash.put("origen", texto(peticion.getParameter("origen")));
        flash.put("destino", texto(peticion.getParameter("destino")));
        flash.put("importe", texto(peticion.getParameter("importe")));
    }
}
