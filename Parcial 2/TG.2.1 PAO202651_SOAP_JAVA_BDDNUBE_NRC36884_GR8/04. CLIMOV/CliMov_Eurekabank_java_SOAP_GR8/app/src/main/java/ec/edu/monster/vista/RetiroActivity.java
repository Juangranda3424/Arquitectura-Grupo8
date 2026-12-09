package ec.edu.monster.vista;

import ec.edu.monster.controlador.DatosOperacion;
import ec.edu.monster.controlador.OperacionControlador;
import ec.edu.monster.controlador.RetiroControlador;

/** Retiro: título, botón y controlador propios sobre la pantalla común de {@link CuentaActivity}. */
public class RetiroActivity extends CuentaActivity {

    private RetiroControlador controlador;

    @Override
    protected String titulo() {
        return Textos.TITULO_RETIRO;
    }

    @Override
    protected String textoBoton() {
        return Textos.RETIRAR;
    }

    @Override
    protected OperacionControlador<DatosOperacion> crearControlador() {
        controlador = controlador(RetiroControlador.class);
        return controlador;
    }

    @Override
    protected void aceptar(String cuenta, String importe) {
        controlador.retirar(cuenta, importe);
    }
}
