package ec.edu.monster.controlador;

import ec.edu.monster.dto.MovimientoDetalleRespuesta;
import ec.edu.monster.dto.Resultado;
import ec.edu.monster.modelo.Cuenta;
import ec.edu.monster.modelo.Empleado;
import ec.edu.monster.servicios.MovimientoServicio;
import jakarta.inject.Inject;
import java.util.List;

/**
 * Valida la forma de las entradas de la consulta de movimientos y delega en el servicio.
 */
public class MovimientoControlador extends ControladorBase {

    private final MovimientoServicio movimientoServicio;

    @Inject
    public MovimientoControlador(MovimientoServicio movimientoServicio) {
        this.movimientoServicio = movimientoServicio;
    }

    public Resultado<List<MovimientoDetalleRespuesta>> obtenerMovimientos(String codigoCuenta,
            String usuarioEmpleado, String claveEmpleado) {
        return ejecutar(() -> {
            String cuenta = ValidadorForma.digitosExactos(codigoCuenta, "código de cuenta",
                    Cuenta.LONGITUD_CODIGO);
            String usuario = ValidadorForma.textoHasta(usuarioEmpleado, "usuario del empleado",
                    Empleado.LONGITUD_MAXIMA_USUARIO);
            String clave = ValidadorForma.textoHasta(claveEmpleado, "clave del empleado",
                    Empleado.LONGITUD_MAXIMA_CLAVE);
            return movimientoServicio.obtenerMovimientos(cuenta, usuario, clave);
        });
    }
}
