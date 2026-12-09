package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.api.AccesoMashup;
import ec.edu.monster.mashup.api.ClienteMashup;
import ec.edu.monster.mashup.api.ExcepcionMashup;
import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.ResultadoOperacion;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** Movimientos de una cuenta y registro de depósitos y retiros (Post/Redirect/Get: recargar no repite la operación). */
@WebServlet(name = "MovimientoMashupServlet", urlPatterns = "/mashup/movimientos")
public class MovimientoMashupServlet extends ServletMashup {

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        AccesoMashup acceso = ContextoMashup.acceso(peticion);
        ClienteMashup cliente = ContextoMashup.cliente();
        ContextoMashup.recuperarAviso(peticion, "error");
        ContextoMashup.recuperarAviso(peticion, "resultado");
        ContextoMashup.recuperarAviso(peticion, "valor");

        List<CuentaResumen> cuentas = cliente.cuentas(acceso);
        peticion.setAttribute("cuentas", cuentas);
        String pedida = peticion.getParameter("cuenta");
        // Sin parámetro se muestra la primera cuenta del cliente
        CuentaResumen seleccionada = cuentas.stream()
                .filter(c -> pedida == null || c.getId().toString().equals(pedida))
                .findFirst()
                .orElse(null);
        if (seleccionada != null) {
            peticion.setAttribute("seleccionada", seleccionada);
            peticion.setAttribute("movimientos", cliente.movimientos(acceso, seleccionada.getId().toString()));
        } else if (pedida != null) {
            peticion.setAttribute("error", "La cuenta no existe");
        }
        ContextoMashup.mostrar(peticion, respuesta, "movimientos");
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        AccesoMashup acceso = ContextoMashup.acceso(peticion);
        String idCuenta = peticion.getParameter("idCuenta");
        String tipo = peticion.getParameter("tipo");
        String valor = peticion.getParameter("valor");
        try {
            ResultadoOperacion resultado;
            if ("DEPOSITO".equals(tipo)) {
                resultado = ContextoMashup.cliente().depositar(acceso, idCuenta, valor);
            } else if ("RETIRO".equals(tipo)) {
                resultado = ContextoMashup.cliente().retirar(acceso, idCuenta, valor);
            } else {
                throw new ExcepcionMashup("DATA-001", "Seleccione el tipo de operación");
            }
            ContextoMashup.guardarAviso(peticion, "resultado", resultado);
        } catch (ExcepcionMashup e) {
            ContextoMashup.soloNegocio(e);
            ContextoMashup.guardarAviso(peticion, "error", e.getMessage());
            ContextoMashup.guardarAviso(peticion, "valor", valor);
        }
        // Redirigir evita repetir la operación al recargar la página
        Long id = id(idCuenta);
        respuesta.sendRedirect(peticion.getContextPath() + ContextoMashup.BASE + "/movimientos"
                + (id == null ? "" : "?cuenta=" + id));
    }
}
