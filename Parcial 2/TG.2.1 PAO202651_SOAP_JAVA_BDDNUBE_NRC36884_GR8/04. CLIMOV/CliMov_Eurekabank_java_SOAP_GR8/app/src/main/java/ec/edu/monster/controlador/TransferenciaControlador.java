package ec.edu.monster.controlador;

import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.servicios.CuentaServicio;
import ec.edu.monster.vista.DatosMovimiento;
import ec.edu.monster.vista.Textos;

import java.util.concurrent.Executor;

/**
 * Transferencia. Valida vacíos en el orden de la pantalla (origen, destino, importe), llama en segundo plano y publica
 * el éxito con dos tarjetas, el origen como salida y el destino como ingreso, y el mensaje de éxito una sola vez.
 */
public class TransferenciaControlador extends OperacionControlador<DatosOperacion> {

    private final CuentaServicio servicio;

    public TransferenciaControlador(CuentaServicio servicio, AutenticacionServicio autenticacion, Sesion sesion,
            Executor ejecutor) {
        super(ejecutor, autenticacion, sesion, DatosOperacion.vacio(), DatosOperacion.conSesionNoValida());
        this.servicio = servicio;
    }

    public void transferir(String origen, String destino, String importe) {
        if (vacio(origen)) {
            rechazar(Textos.campoObligatorio(Textos.CUENTA_ORIGEN));
            return;
        }
        if (vacio(destino)) {
            rechazar(Textos.campoObligatorio(Textos.CUENTA_DESTINO));
            return;
        }
        if (vacio(importe)) {
            rechazar(Textos.campoObligatorio(Textos.IMPORTE));
            return;
        }
        ejecutar(Textos.PROCESANDO, () -> servicio.transferir(origen, destino, importe), r -> exito(
                DatosOperacion.con(
                        new DatosMovimiento(Textos.CUENTA_ORIGEN, false, r.getImporte(), r.getSaldoAnteriorOrigen(),
                                r.getSaldoNuevoOrigen(), r.getCuentaOrigen(), r.getNumeroMovimientoOrigen()),
                        new DatosMovimiento(Textos.CUENTA_DESTINO, true, r.getImporte(), r.getSaldoAnteriorDestino(),
                                r.getSaldoNuevoDestino(), r.getCuentaDestino(), r.getNumeroMovimientoDestino())),
                Textos.EXITO_TRANSFERENCIA));
    }
}
