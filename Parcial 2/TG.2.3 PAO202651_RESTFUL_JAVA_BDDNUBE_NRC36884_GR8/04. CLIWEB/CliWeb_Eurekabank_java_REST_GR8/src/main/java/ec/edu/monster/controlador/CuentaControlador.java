package ec.edu.monster.controlador;

import ec.edu.monster.dto.RespuestaDepositoDto;
import ec.edu.monster.dto.RespuestaRetiroDto;
import ec.edu.monster.vista.DatosMovimiento;
import ec.edu.monster.vista.Textos;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * Depósito ({@code /deposito}) y retiro ({@code /retiro}): una sola clase; la ruta dice cuál. Valida vacíos en el orden de la
 * pantalla (código de cuenta, importe) y, si sale bien, deja la tarjeta del movimiento y los campos vacíos.
 */
@WebServlet(name = "CuentaControlador", urlPatterns = {"/deposito", "/retiro"})
public class CuentaControlador extends ControladorOperacion {

    private static boolean esDeposito(HttpServletRequest peticion) {
        return "/deposito".equals(peticion.getServletPath());
    }

    @Override
    String vista() {
        return "cuenta";
    }

    @Override
    void preparar(HttpServletRequest peticion) {
        boolean deposito = esDeposito(peticion);
        peticion.setAttribute("titulo", deposito ? Textos.TITULO_DEPOSITO : Textos.TITULO_RETIRO);
        peticion.setAttribute("boton", deposito ? Textos.DEPOSITAR : Textos.RETIRAR);
        peticion.setAttribute("accion", peticion.getServletPath());
    }

    @Override
    void ejecutar(HttpServletRequest peticion, ContextoEmpleado contexto, Map<String, Object> flash) {
        String cuenta = texto(peticion.getParameter("cuenta"));
        String importe = texto(peticion.getParameter("importe"));
        if (vacio(cuenta)) {
            flash.put("error", Textos.campoObligatorio(Textos.CODIGO_CUENTA));
            flash.put("invalido", "cuenta");
            conservarLoEscrito(peticion, flash);
            return;
        }
        if (vacio(importe)) {
            flash.put("error", Textos.campoObligatorio(Textos.IMPORTE));
            flash.put("invalido", "importe");
            conservarLoEscrito(peticion, flash);
            return;
        }
        if (esDeposito(peticion)) {
            RespuestaDepositoDto r = contexto.cuentas().depositar(cuenta, importe);
            flash.put("tarjeta", new DatosMovimiento(Textos.EXITO_DEPOSITO, true, r.getImporte(), r.getSaldoAnterior(),
                    r.getSaldoNuevo(), r.getCodigoCuenta(), r.getNumeroMovimiento()));
        } else {
            RespuestaRetiroDto r = contexto.cuentas().retirar(cuenta, importe);
            flash.put("tarjeta", new DatosMovimiento(Textos.EXITO_RETIRO, false, r.getImporte(), r.getSaldoAnterior(),
                    r.getSaldoNuevo(), r.getCodigoCuenta(), r.getNumeroMovimiento()));
        }
    }

    @Override
    void conservarLoEscrito(HttpServletRequest peticion, Map<String, Object> flash) {
        flash.put("cuenta", texto(peticion.getParameter("cuenta")));
        flash.put("importe", texto(peticion.getParameter("importe")));
    }
}
