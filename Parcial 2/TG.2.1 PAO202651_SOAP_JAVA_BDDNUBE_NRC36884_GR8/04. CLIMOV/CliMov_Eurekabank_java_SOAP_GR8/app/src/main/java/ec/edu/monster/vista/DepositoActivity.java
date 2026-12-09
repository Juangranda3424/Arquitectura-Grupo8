package ec.edu.monster.vista;

import ec.edu.monster.controlador.DepositoControlador;
import ec.edu.monster.controlador.DatosOperacion;
import ec.edu.monster.controlador.OperacionControlador;

/** Depósito: título, botón y controlador propios sobre la pantalla común de {@link CuentaActivity}. */
public class DepositoActivity extends CuentaActivity {

    private DepositoControlador controlador;

    @Override
    protected String titulo() {
        return Textos.TITULO_DEPOSITO;
    }

    @Override
    protected String textoBoton() {
        return Textos.DEPOSITAR;
    }

    @Override
    protected OperacionControlador<DatosOperacion> crearControlador() {
        controlador = controlador(DepositoControlador.class);
        return controlador;
    }

    @Override
    protected void aceptar(String cuenta, String importe) {
        controlador.depositar(cuenta, importe);
    }
}
