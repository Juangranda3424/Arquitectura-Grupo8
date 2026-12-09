package ec.edu.monster.controlador;

import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.servicios.CuentaServicio;
import ec.edu.monster.vista.DatosMovimiento;
import ec.edu.monster.vista.Textos;

import java.util.concurrent.Executor;

/**
 * Retiro. Igual que el depósito, pero la tarjeta muestra una salida de saldo. No pide la clave de la cuenta.
 */
public class RetiroControlador extends OperacionControlador<DatosOperacion> {

    private final CuentaServicio servicio;

    public RetiroControlador(CuentaServicio servicio, AutenticacionServicio autenticacion, Sesion sesion,
            Executor ejecutor) {
        super(ejecutor, autenticacion, sesion, DatosOperacion.vacio(), DatosOperacion.conSesionNoValida());
        this.servicio = servicio;
    }

    public void retirar(String cuenta, String importe) {
        if (vacio(cuenta)) {
            rechazar(Textos.campoObligatorio(Textos.CODIGO_CUENTA));
            return;
        }
        if (vacio(importe)) {
            rechazar(Textos.campoObligatorio(Textos.IMPORTE));
            return;
        }
        ejecutar(Textos.PROCESANDO, () -> servicio.retirar(cuenta, importe), r -> exito(
                DatosOperacion.con(new DatosMovimiento(Textos.EXITO_RETIRO, false, r.getImporte(),
                        r.getSaldoAnterior(), r.getSaldoNuevo(), r.getCodigoCuenta(), r.getNumeroMovimiento())),
                null));
    }
}
