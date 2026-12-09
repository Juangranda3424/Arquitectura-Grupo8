package ec.edu.monster.controlador;

import ec.edu.monster.dto.RespuestaMovimientosDto;
import ec.edu.monster.servicios.MovimientoServicio;
import ec.edu.monster.vista.FilaMovimiento;
import ec.edu.monster.vista.MovimientoVista;
import ec.edu.monster.vista.Textos;
import java.util.List;

/**
 * Consultar movimientos. Una cuenta sin movimientos no es un error: se informa sin tabla. Las filas se muestran en
 * el orden del servidor.
 */
public class MovimientoControlador extends ControladorBase {

    private final MovimientoVista vista;
    private final MovimientoServicio servicio;

    public MovimientoControlador(MovimientoVista vista, MovimientoServicio servicio, Runnable alCancelar,
            Runnable alSesionNoValida) {
        super(vista, alSesionNoValida);
        this.vista = vista;
        this.servicio = servicio;
        vista.alConsultar(this::consultar);
        vista.alCancelar(() -> {
            if (!estaOcupado()) {
                alCancelar.run();
            }
        });
    }

    private void consultar() {
        if (estaOcupado()) {
            return;
        }
        vista.limpiarMarcas();
        String cuenta = vista.getCuenta();
        if (vacio(cuenta)) {
            vista.marcarVacio();
            vista.mostrarError(Textos.campoObligatorio(Textos.CODIGO_CUENTA));
            return;
        }
        ejecutar(Textos.CONSULTANDO, () -> servicio.consultar(cuenta), r -> mostrar(cuenta, r));
    }

    private void mostrar(String cuenta, RespuestaMovimientosDto respuesta) {
        List<FilaMovimiento> filas = respuesta.getMovimientos().stream()
                .map(m -> new FilaMovimiento(m.getNumeroMovimiento(), m.getFecha(), m.getTipoMovimiento(), m.getAccion(),
                        m.getImporte(), m.getEmpleadoNombre(), m.getCuentaReferencia()))
                .toList();
        if (filas.isEmpty()) {
            vista.mostrarSinMovimientos();
        } else {
            vista.mostrarMovimientos(cuenta, filas);
        }
    }
}
