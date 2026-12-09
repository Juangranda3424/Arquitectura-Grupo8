package ec.edu.monster.controlador;

import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.servicios.CuentaServicio;
import ec.edu.monster.vista.DatosMovimiento;
import ec.edu.monster.vista.Textos;

import java.util.concurrent.Executor;

/**
 * Depósito. Valida vacíos en el orden de la pantalla (cuenta, importe), llama en segundo plano y publica la tarjeta del
 * movimiento; si falla, conserva lo escrito. El mensaje de éxito va en el título de la tarjeta, no aparte.
 */
public class DepositoControlador extends OperacionControlador<DatosOperacion> {

    private final CuentaServicio servicio;

    public DepositoControlador(CuentaServicio servicio, AutenticacionServicio autenticacion, Sesion sesion,
            Executor ejecutor) {
        super(ejecutor, autenticacion, sesion, DatosOperacion.vacio(), DatosOperacion.conSesionNoValida());
        this.servicio = servicio;
    }

    public void depositar(String cuenta, String importe) {
        if (vacio(cuenta)) {
            rechazar(Textos.campoObligatorio(Textos.CODIGO_CUENTA));
            return;
        }
        if (vacio(importe)) {
            rechazar(Textos.campoObligatorio(Textos.IMPORTE));
            return;
        }
        ejecutar(Textos.PROCESANDO, () -> servicio.depositar(cuenta, importe), r -> exito(
                DatosOperacion.con(new DatosMovimiento(Textos.EXITO_DEPOSITO, true, r.getImporte(),
                        r.getSaldoAnterior(), r.getSaldoNuevo(), r.getCodigoCuenta(), r.getNumeroMovimiento())),
                null));
    }
}
