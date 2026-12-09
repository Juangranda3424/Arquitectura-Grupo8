package ec.edu.monster.vista;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.lifecycle.ViewModelProvider;

import ec.edu.monster.AplicacionCliente;
import ec.edu.monster.R;
import ec.edu.monster.controlador.MenuControlador;
import ec.edu.monster.databinding.ActivityMenuBinding;

/**
 * Menú principal (docs/PANTALLAS.md §5.2) con la identidad del Grupo 8 (S8): barra superior con el logotipo y el botón de
 * tema, tarjeta KPI con el saludo, las operaciones como tarjetas y la navegación lateral (cajón) con las mismas pantallas
 * y el cierre de sesión. Decide a qué pantalla ir según la opción elegida; «atrás» sale de la aplicación sin cerrar la
 * sesión.
 */
public class MenuActivity extends AppCompatActivity {

    private ActivityMenuBinding binding;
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

        binding = ActivityMenuBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.txtSaludo.setText(controlador.saludo());
        binding.txtDeposito.setText(Textos.OPCION_DEPOSITO);
        binding.txtRetiro.setText(Textos.OPCION_RETIRO);
        binding.txtTransferencia.setText(Textos.OPCION_TRANSFERENCIA);
        binding.txtMovimientos.setText(Textos.OPCION_MOVIMIENTOS);
        binding.btnCerrarSesion.setText(Textos.CERRAR_SESION);

        binding.btnDeposito.setOnClickListener(v -> Navegacion.abrir(this, DepositoActivity.class));
        binding.btnRetiro.setOnClickListener(v -> Navegacion.abrir(this, RetiroActivity.class));
        binding.btnTransferencia.setOnClickListener(v -> Navegacion.abrir(this, TransferenciaActivity.class));
        binding.btnMovimientos.setOnClickListener(v -> Navegacion.abrir(this, MovimientoActivity.class));
        binding.btnCerrarSesion.setOnClickListener(v -> cerrarSesion());

        Tema.configurarBoton(binding.btnTema);
        binding.btnMenu.setOnClickListener(v -> binding.cajon.openDrawer(GravityCompat.START));
        binding.navegacion.setNavigationItemSelectedListener(this::elegirOpcion);
    }

    /** Opciones de la navegación lateral: las mismas pantallas del menú, el tema y el cierre de sesión. */
    private boolean elegirOpcion(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.navDeposito) {
            Navegacion.abrir(this, DepositoActivity.class);
        } else if (id == R.id.navRetiro) {
            Navegacion.abrir(this, RetiroActivity.class);
        } else if (id == R.id.navTransferencia) {
            Navegacion.abrir(this, TransferenciaActivity.class);
        } else if (id == R.id.navMovimientos) {
            Navegacion.abrir(this, MovimientoActivity.class);
        } else if (id == R.id.navCerrarSesion) {
            cerrarSesion();
        }
        binding.cajon.closeDrawer(GravityCompat.START);
        return true;
    }

    private void cerrarSesion() {
        controlador.cerrarSesion();
        Navegacion.irALogin(this, null, false);
    }

    /** «Atrás» con el cajón abierto solo lo cierra (como cualquier navegación lateral). */
    @Override
    public void onBackPressed() {
        if (binding != null && binding.cajon.isDrawerOpen(GravityCompat.START)) {
            binding.cajon.closeDrawer(GravityCompat.START);
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
