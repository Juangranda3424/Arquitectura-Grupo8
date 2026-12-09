package ec.edu.monster.vista;

import android.view.View;
import android.widget.LinearLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import ec.edu.monster.AplicacionCliente;
import ec.edu.monster.controlador.ControladorBase;
import ec.edu.monster.controlador.DatosOperacion;
import ec.edu.monster.controlador.FabricaControladores;
import ec.edu.monster.controlador.OperacionControlador;
import ec.edu.monster.databinding.BarraSoaBinding;
import ec.edu.monster.databinding.ZonaEstadoBinding;

import java.util.Collections;

/**
 * Base de las pantallas con sesión que llaman al servidor (depósito, retiro, transferencia, movimientos): lo que dibujan igual
 * (docs/PANTALLAS.md §3 y §4). Pide el controlador a la fábrica, vuelve al login si no hay sesión o dejó de ser válida,
 * deshabilita todos los controles mientras está ocupado y hace que «atrás» equivalga a {@code Cancelar} (ignorado mientras
 * espera). Las operaciones que cambian saldos usan además {@link #enlazar}, que dibuja las tarjetas de resultado. No conoce
 * {@code ws} ni {@code dto}.
 */
abstract class OperacionActivity extends AppCompatActivity {

    private boolean ocupado;

    /** La fábrica de controladores de la aplicación. */
    protected final FabricaControladores fabrica() {
        return ((AplicacionCliente) getApplication()).getFabrica();
    }

    protected final <C extends OperacionControlador<?>> C controlador(Class<C> clase) {
        return new ViewModelProvider(this, fabrica()).get(clase);
    }

    /**
     * Si no hay sesión (p. ej. el sistema cerró el proceso) pasa al login y devuelve {@code true}: la actividad no debe
     * construirse.
     */
    protected final boolean sinSesion(OperacionControlador<?> controlador) {
        if (controlador.haySesion()) {
            return false;
        }
        Navegacion.irALogin(this, null, false);
        return true;
    }

    /** Sale de la pantalla sin llamar al servidor; se ignora mientras espera. */
    protected final void cancelar() {
        if (!ocupado) {
            finish();
        }
    }

    /** Deshabilita todos los controles mientras hay una llamada en curso y los habilita al terminar. */
    protected final void aplicarOcupado(boolean ocupado, View... controles) {
        this.ocupado = ocupado;
        for (View control : controles) {
            control.setEnabled(!ocupado);
        }
    }

    /** La sesión dejó de ser válida: vuelve al login con el aviso. */
    protected final void volverPorSesionNoValida(String mensaje) {
        Navegacion.irALogin(this, mensaje, true);
    }

    /** «Atrás» equivale a {@code Cancelar}. */
    protected final void instalarAtras() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                cancelar();
            }
        });
    }

    /** Barra superior común (S8): marca del Grupo 8 y el interruptor de tema claro/oscuro. */
    protected final void instalarBarra(BarraSoaBinding barra) {
        MarcaEureka.textos(barra.txtMarca, barra.txtSubtitulo);
        MarcaEureka.tema(barra.btnTema);
    }

    /**
     * Conecta una operación que cambia saldos con su controlador: dibuja el estado en la zona de estado, muestra las
     * tarjetas solo tras un éxito (y deja los campos vacíos) y vuelve al login si la sesión dejó de ser válida.
     *
     * @param tarjetas      contenedor de las tarjetas de resultado
     * @param limpiarCampos deja vacíos los campos tras un éxito
     * @param controles     todos los controles que se deshabilitan mientras espera (incluido {@code Cancelar})
     */
    protected final void enlazar(ControladorBase<DatosOperacion> controlador, ZonaEstadoBinding zona,
            LinearLayout tarjetas, Runnable limpiarCampos, View... controles) {
        ZonaEstado zonaEstado = new ZonaEstado(zona);
        controlador.getEstado().observe(this, estado -> {
            aplicarOcupado(estado.ocupado, controles);
            zonaEstado.mostrar(estado.ocupado, estado.mensaje, estado.error);
            boolean exito = !estado.ocupado && !estado.error && !estado.datos.tarjetas.isEmpty();
            TarjetasResultado.mostrar(tarjetas, exito ? estado.datos.tarjetas : Collections.<DatosMovimiento>emptyList());
            if (exito) {
                limpiarCampos.run();
            }
            if (estado.datos.sesionNoValida) {
                volverPorSesionNoValida(estado.mensaje);
            }
        });
        instalarAtras();
    }
}
