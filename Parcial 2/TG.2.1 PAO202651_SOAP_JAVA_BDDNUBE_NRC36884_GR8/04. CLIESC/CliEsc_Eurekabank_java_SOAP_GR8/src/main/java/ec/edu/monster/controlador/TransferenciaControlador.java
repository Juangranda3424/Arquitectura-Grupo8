package ec.edu.monster.controlador;

import ec.edu.monster.servicios.CuentaServicio;
import ec.edu.monster.vista.DatosMovimiento;
import ec.edu.monster.vista.Textos;
import ec.edu.monster.vista.TransferenciaVista;

/**
 * Transferencia. Valida vacíos en el orden de la pantalla (origen, destino, importe), llama en segundo plano y muestra
 * el éxito con las dos tarjetas: el origen como salida y el destino como ingreso.
 */
public class TransferenciaControlador extends ControladorBase {

    private final TransferenciaVista vista;
    private final CuentaServicio servicio;

    public TransferenciaControlador(TransferenciaVista vista, CuentaServicio servicio, Runnable alCancelar,
            Runnable alSesionNoValida) {
        super(vista, alSesionNoValida);
        this.vista = vista;
        this.servicio = servicio;
        vista.alAceptar(this::aceptar);
        vista.alCancelar(() -> {
            if (!estaOcupado()) {
                alCancelar.run();
            }
        });
    }

    private void aceptar() {
        if (estaOcupado()) {
            return;
        }
        vista.limpiarMarcas();
        String origen = vista.getOrigen();
        String destino = vista.getDestino();
        String importe = vista.getImporte();
        if (vacio(origen)) {
            vista.marcarVacio(TransferenciaVista.Campo.ORIGEN);
            vista.mostrarError(Textos.campoObligatorio(Textos.CUENTA_ORIGEN));
            return;
        }
        if (vacio(destino)) {
            vista.marcarVacio(TransferenciaVista.Campo.DESTINO);
            vista.mostrarError(Textos.campoObligatorio(Textos.CUENTA_DESTINO));
            return;
        }
        if (vacio(importe)) {
            vista.marcarVacio(TransferenciaVista.Campo.IMPORTE);
            vista.mostrarError(Textos.campoObligatorio(Textos.IMPORTE));
            return;
        }
        ejecutar(Textos.PROCESANDO, () -> servicio.transferir(origen, destino, importe), r ->
                vista.mostrarTransferencia(Textos.EXITO_TRANSFERENCIA,
                        new DatosMovimiento(Textos.CUENTA_ORIGEN, false, r.getImporte(), r.getSaldoAnteriorOrigen(),
                                r.getSaldoNuevoOrigen(), r.getCuentaOrigen(), r.getNumeroMovimientoOrigen()),
                        new DatosMovimiento(Textos.CUENTA_DESTINO, true, r.getImporte(), r.getSaldoAnteriorDestino(),
                                r.getSaldoNuevoDestino(), r.getCuentaDestino(), r.getNumeroMovimientoDestino())));
    }
}
