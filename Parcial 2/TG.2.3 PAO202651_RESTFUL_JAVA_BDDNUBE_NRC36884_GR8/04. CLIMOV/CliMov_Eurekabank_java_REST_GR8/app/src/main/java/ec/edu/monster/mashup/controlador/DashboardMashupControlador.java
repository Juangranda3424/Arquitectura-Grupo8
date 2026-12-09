package ec.edu.monster.mashup.controlador;

import androidx.lifecycle.ViewModel;

import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.servicios.AutenticacionMashupServicio;
import ec.edu.monster.mashup.vista.TextosMashup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Panel principal del Mashup. Saluda al usuario de la sesión, ofrece los módulos de su rol y cierra la sesión; no llama
 * al servidor (no hay estado «ocupado») y no sabe qué pantalla sigue: la actividad decide a dónde ir. También lo usa la
 * barra superior de cada pantalla para cerrar la sesión.
 */
public class DashboardMashupControlador extends ViewModel {

    private final AutenticacionMashupServicio autenticacion;
    private final SesionMashup sesion;

    public DashboardMashupControlador(AutenticacionMashupServicio autenticacion, SesionMashup sesion) {
        this.autenticacion = autenticacion;
        this.sesion = sesion;
    }

    /** Sin sesión (p. ej. el sistema cerró el proceso) el panel no tiene sentido: la actividad vuelve al acceso. */
    public boolean haySesion() {
        return sesion.estaActiva();
    }

    public boolean esAdmin() {
        return sesion.esAdmin();
    }

    public String saludo() {
        return TextosMashup.bienvenida(sesion.getNombre(), sesion.esAdmin());
    }

    /**
     * Los módulos que ve cada rol, los mismos del Mashup web: el cliente opera con sus cuentas y pagos; el administrador
     * registra comercios; agencias y perfil son de cualquiera. La actividad muestra solo los que ya tienen pantalla.
     */
    public List<OpcionMashup> opciones() {
        List<OpcionMashup> opciones = new ArrayList<>();
        if (!sesion.esAdmin()) {
            opciones.add(new OpcionMashup(OpcionMashup.CUENTAS, TextosMashup.OPCION_CUENTAS,
                    TextosMashup.DESCRIPCION_CUENTAS, "wallet"));
            opciones.add(new OpcionMashup(OpcionMashup.MOVIMIENTOS, TextosMashup.OPCION_MOVIMIENTOS,
                    TextosMashup.DESCRIPCION_MOVIMIENTOS, "arrow_left_right"));
            opciones.add(new OpcionMashup(OpcionMashup.CONVERSION, TextosMashup.OPCION_CONVERSION,
                    TextosMashup.DESCRIPCION_CONVERSION, "coins"));
            opciones.add(new OpcionMashup(OpcionMashup.PAGO_QR, TextosMashup.OPCION_PAGO_QR,
                    TextosMashup.DESCRIPCION_PAGO_QR, "qr_code"));
            opciones.add(new OpcionMashup(OpcionMashup.HISTORIAL_PAGOS, TextosMashup.OPCION_HISTORIAL_PAGOS,
                    TextosMashup.DESCRIPCION_HISTORIAL_PAGOS, "history"));
        } else {
            opciones.add(new OpcionMashup(OpcionMashup.COMERCIOS, TextosMashup.OPCION_COMERCIOS,
                    TextosMashup.DESCRIPCION_COMERCIOS, "store"));
        }
        opciones.add(new OpcionMashup(OpcionMashup.AGENCIAS, TextosMashup.OPCION_AGENCIAS,
                TextosMashup.DESCRIPCION_AGENCIAS, "map_pin"));
        opciones.add(new OpcionMashup(OpcionMashup.PERFIL, TextosMashup.OPCION_PERFIL,
                TextosMashup.DESCRIPCION_PERFIL, "user"));
        return Collections.unmodifiableList(opciones);
    }

    public void cerrarSesion() {
        autenticacion.cerrarSesion();
    }
}
