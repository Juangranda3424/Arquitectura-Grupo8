package ec.edu.monster.controlador;

import ec.edu.monster.dto.MovimientoDetalleDto;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.servicios.MovimientoServicio;
import ec.edu.monster.vista.FilaMovimiento;
import ec.edu.monster.vista.Textos;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

/**
 * Consultar movimientos. Valida el código de cuenta vacío, consulta en segundo plano y publica los movimientos en el orden
 * del servidor. Una cuenta sin movimientos no es un error: se publica {@link Textos#SIN_MOVIMIENTOS} como mensaje y la lista
 * queda vacía. Si falla, conserva la consulta anterior.
 */
public class MovimientoControlador extends OperacionControlador<DatosMovimientos> {

    private final MovimientoServicio servicio;

    public MovimientoControlador(MovimientoServicio servicio, AutenticacionServicio autenticacion, Sesion sesion,
            Executor ejecutor) {
        super(ejecutor, autenticacion, sesion, DatosMovimientos.vacio(), DatosMovimientos.conSesionNoValida());
        this.servicio = servicio;
    }

    public void consultar(String cuenta) {
        if (vacio(cuenta)) {
            rechazar(Textos.campoObligatorio(Textos.CODIGO_CUENTA));
            return;
        }
        String codigo = cuenta.trim();
        ejecutar(Textos.CONSULTANDO, () -> servicio.consultar(codigo), r -> {
            List<FilaMovimiento> filas = new ArrayList<>();
            for (MovimientoDetalleDto m : r.getMovimientos()) {
                filas.add(new FilaMovimiento(m.getNumeroMovimiento(), m.getFecha(), m.getTipoMovimiento(), m.getAccion(),
                        m.getImporte(), m.getEmpleadoNombre(), m.getCuentaReferencia()));
            }
            if (filas.isEmpty()) {
                return exito(DatosMovimientos.vacio(), Textos.SIN_MOVIMIENTOS);
            }
            return libre(DatosMovimientos.con(codigo, filas));
        });
    }
}
