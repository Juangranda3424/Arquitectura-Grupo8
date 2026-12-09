package ec.edu.monster.vista;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import ec.edu.monster.AplicacionCliente;
import ec.edu.monster.controlador.MenuControlador;
import ec.edu.monster.databinding.ActivityMenuBinding;

/**
 * Menú principal (docs/PANTALLAS.md §5.2): saludo y las opciones apiladas, con «Cerrar sesión» debajo. Decide a qué
 * pantalla ir según la opción elegida; «atrás» sale de la aplicación sin cerrar la sesión.
 */
public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AplicacionCliente app = (AplicacionCliente) getApplication();
        MenuControlador controlador = new ViewModelProvider(this, app.getFabrica()).get(MenuControlador.class);
        if (!controlador.haySesion()) {
            Navegacion.irALogin(this, null, false);
            return;
        }

        ActivityMenuBinding binding = ActivityMenuBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.txtSaludo.setText(controlador.saludo());
        binding.btnDeposito.setText(Textos.OPCION_DEPOSITO);
        binding.btnRetiro.setText(Textos.OPCION_RETIRO);
        binding.btnTransferencia.setText(Textos.OPCION_TRANSFERENCIA);
        binding.btnMovimientos.setText(Textos.OPCION_MOVIMIENTOS);
        binding.btnCerrarSesion.setText(Textos.CERRAR_SESION);

        binding.btnDeposito.setOnClickListener(v -> Navegacion.abrir(this, DepositoActivity.class));
        binding.btnRetiro.setOnClickListener(v -> Navegacion.abrir(this, RetiroActivity.class));
        binding.btnTransferencia.setOnClickListener(v -> Navegacion.abrir(this, TransferenciaActivity.class));
        binding.btnMovimientos.setOnClickListener(v -> Navegacion.abrir(this, MovimientoActivity.class));
        binding.btnCerrarSesion.setOnClickListener(v -> {
            controlador.cerrarSesion();
            Navegacion.irALogin(this, null, false);
        });
    }
}
