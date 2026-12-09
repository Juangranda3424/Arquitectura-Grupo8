package ec.edu.monster.controlador;

import ec.edu.monster.servicios.CuentaServicio;
import ec.edu.monster.vista.CuentaVista;
import ec.edu.monster.vista.DatosMovimiento;
import ec.edu.monster.vista.Textos;

/**
 * Depósito y retiro (una instancia por pantalla; la vista dice cuál). Valida vacíos en el orden de la pantalla, llama
 * en segundo plano y muestra la tarjeta del movimiento; si falla, conserva lo escrito.
 */
public class CuentaControlador extends ControladorBase {

    private final CuentaVista vista;
    private final CuentaServicio servicio;

    public CuentaControlador(CuentaVista vista, CuentaServicio servicio, Runnable alCancelar,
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
        String cuenta = vista.getCuenta();
        String importe = vista.getImporte();
        if (vacio(cuenta)) {
            vista.marcarVacio(CuentaVista.Campo.CUENTA);
            vista.mostrarError(Textos.campoObligatorio(Textos.CODIGO_CUENTA));
            return;
        }
        if (vacio(importe)) {
            vista.marcarVacio(CuentaVista.Campo.IMPORTE);
            vista.mostrarError(Textos.campoObligatorio(Textos.IMPORTE));
            return;
        }
        if (vista.getTipo() == CuentaVista.Tipo.DEPOSITO) {
            ejecutar(Textos.PROCESANDO, () -> servicio.depositar(cuenta, importe),
                    r -> vista.mostrarMovimiento(new DatosMovimiento(Textos.EXITO_DEPOSITO, true, r.getImporte(),
                            r.getSaldoAnterior(), r.getSaldoNuevo(), r.getCodigoCuenta(), r.getNumeroMovimiento())));
        } else {
            ejecutar(Textos.PROCESANDO, () -> servicio.retirar(cuenta, importe),
                    r -> vista.mostrarMovimiento(new DatosMovimiento(Textos.EXITO_RETIRO, false, r.getImporte(),
                            r.getSaldoAnterior(), r.getSaldoNuevo(), r.getCodigoCuenta(), r.getNumeroMovimiento())));
        }
    }
}
