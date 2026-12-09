package ec.edu.monster.vista;

import android.app.Activity;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import ec.edu.monster.R;
import ec.edu.monster.AplicacionCliente;
import ec.edu.monster.controlador.MenuControlador;
import ec.edu.monster.databinding.ActivityMenuBinding;

/**
 * Menú principal (S8): barra con la marca y el interruptor de tema, panel de navegación lateral con las operaciones,
 * tarjeta KPI con el saludo y las opciones como tarjetas, con «Cerrar sesión» debajo. Decide a qué pantalla ir según la
 * opción elegida (en la lista o en el panel lateral); «atrás» sale de la aplicación sin cerrar la sesión.
 */
public class MenuActivity extends AppCompatActivity {

    private MenuControlador controlador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AplicacionCliente app = (AplicacionCliente) getApplication();
        controlador = new ViewModelProvider(this, app.getFabrica()).get(MenuControlador.class);
        if (!controlador.haySesion()) {
            Navegacion.irALogin(this, null, false);
            return;
        }

        ActivityMenuBinding binding = ActivityMenuBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        MarcaEureka.textos(binding.txtMarca, binding.txtSubtitulo);
        MarcaEureka.cabeceraLateral(binding.navegacionLateral);
        MarcaEureka.tema(binding.btnTema);

        binding.txtSaludo.setText(controlador.saludo());
        binding.txtKpiEtiqueta.setText(Textos.SESION_ACTIVA);
        binding.txtIntegrantes.setText(Textos.INTEGRANTES);
        binding.txtSeccion.setText(Textos.OPERACIONES);
        binding.txtPie.setText(Textos.INTEGRANTES);

        binding.btnDeposito.setText(Textos.OPCION_DEPOSITO);
        binding.btnRetiro.setText(Textos.OPCION_RETIRO);
        binding.btnTransferencia.setText(Textos.OPCION_TRANSFERENCIA);
        binding.btnMovimientos.setText(Textos.OPCION_MOVIMIENTOS);
        binding.btnCerrarSesion.setText(Textos.CERRAR_SESION);

        binding.btnDeposito.setOnClickListener(v -> Navegacion.abrir(this, DepositoActivity.class));
        binding.btnRetiro.setOnClickListener(v -> Navegacion.abrir(this, RetiroActivity.class));
        binding.btnTransferencia.setOnClickListener(v -> Navegacion.abrir(this, TransferenciaActivity.class));
        binding.btnMovimientos.setOnClickListener(v -> Navegacion.abrir(this, MovimientoActivity.class));
        binding.btnCerrarSesion.setOnClickListener(v -> cerrarSesion());

        binding.btnMenu.setOnClickListener(v -> binding.raiz.openDrawer(binding.navegacionLateral));
        binding.navegacionLateral.setNavigationItemSelectedListener(opcion -> {
            int id = opcion.getItemId();
            binding.raiz.closeDrawer(binding.navegacionLateral);
            if (id == R.id.navSalir) {
                cerrarSesion();
                return true;
            }
            Class<? extends Activity> destino = destino(id);
            if (destino != null) {
                Navegacion.abrir(this, destino);
            }
            return true;
        });
    }

    /** Pantalla a la que lleva cada opción del panel lateral. */
    private static Class<? extends Activity> destino(int id) {
        if (id == R.id.navDeposito) {
            return DepositoActivity.class;
        }
        if (id == R.id.navRetiro) {
            return RetiroActivity.class;
        }
        if (id == R.id.navTransferencia) {
            return TransferenciaActivity.class;
        }
        if (id == R.id.navMovimientos) {
            return MovimientoActivity.class;
        }
        return null;
    }

    private void cerrarSesion() {
        controlador.cerrarSesion();
        Navegacion.irALogin(this, null, false);
    }
}
