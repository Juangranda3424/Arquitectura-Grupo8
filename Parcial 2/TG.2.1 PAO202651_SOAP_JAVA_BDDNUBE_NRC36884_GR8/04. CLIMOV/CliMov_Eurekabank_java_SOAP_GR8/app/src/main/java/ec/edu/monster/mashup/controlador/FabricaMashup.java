package ec.edu.monster.mashup.controlador;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.servicios.AgenciasMashupServicio;
import ec.edu.monster.mashup.servicios.AutenticacionMashupServicio;
import ec.edu.monster.mashup.servicios.BancaMashupServicio;
import ec.edu.monster.mashup.servicios.ComerciosMashupServicio;
import ec.edu.monster.mashup.servicios.PagosMashupServicio;

import java.util.UUID;
import java.util.concurrent.Executors;

/**
 * Crea los controladores (ViewModel) del Mashup inyectándoles los servicios compartidos y un ejecutor propio
 * ({@code Executors.newSingleThreadExecutor()}: lo cierra {@code ControladorBase.onCleared}). Es aparte de
 * {@code FabricaControladores} para dejar intacto el SOA. Por cada controlador nuevo, agregar un «if» en
 * {@link #create}.
 */
public class FabricaMashup implements ViewModelProvider.Factory {

    private final AutenticacionMashupServicio autenticacion;
    private final BancaMashupServicio banca;
    private final PagosMashupServicio pagos;
    private final ComerciosMashupServicio comercios;
    private final AgenciasMashupServicio agencias;
    private final SesionMashup sesion;

    public FabricaMashup(AutenticacionMashupServicio autenticacion, BancaMashupServicio banca,
            PagosMashupServicio pagos, ComerciosMashupServicio comercios, AgenciasMashupServicio agencias,
            SesionMashup sesion) {
        this.autenticacion = autenticacion;
        this.banca = banca;
        this.pagos = pagos;
        this.comercios = comercios;
        this.agencias = agencias;
        this.sesion = sesion;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> clase) {
        if (clase.isAssignableFrom(LoginMashupControlador.class)) {
            return (T) new LoginMashupControlador(autenticacion, sesion, Executors.newSingleThreadExecutor());
        }
        if (clase.isAssignableFrom(DashboardMashupControlador.class)) {
            return (T) new DashboardMashupControlador(autenticacion, sesion);
        }
        if (clase.isAssignableFrom(PerfilMashupControlador.class)) {
            return (T) new PerfilMashupControlador(banca, sesion, Executors.newSingleThreadExecutor());
        }
        if (clase.isAssignableFrom(CuentasMashupControlador.class)) {
            return (T) new CuentasMashupControlador(banca, sesion, Executors.newSingleThreadExecutor());
        }
        if (clase.isAssignableFrom(MovimientosMashupControlador.class)) {
            return (T) new MovimientosMashupControlador(banca, sesion, Executors.newSingleThreadExecutor());
        }
        if (clase.isAssignableFrom(ConversionMashupControlador.class)) {
            return (T) new ConversionMashupControlador(banca, sesion, Executors.newSingleThreadExecutor());
        }
        if (clase.isAssignableFrom(PagoQrMashupControlador.class)) {
            return (T) new PagoQrMashupControlador(sesion);
        }
        if (clase.isAssignableFrom(ConfirmarPagoMashupControlador.class)) {
            // Una clave de idempotencia nueva por cada confirmación que se abre
            return (T) new ConfirmarPagoMashupControlador(pagos, banca, sesion,
                    () -> UUID.randomUUID().toString(), Executors.newSingleThreadExecutor());
        }
        if (clase.isAssignableFrom(ComprobanteMashupControlador.class)) {
            return (T) new ComprobanteMashupControlador(pagos, sesion, Executors.newSingleThreadExecutor());
        }
        if (clase.isAssignableFrom(HistorialPagosMashupControlador.class)) {
            return (T) new HistorialPagosMashupControlador(pagos, sesion, Executors.newSingleThreadExecutor());
        }
        if (clase.isAssignableFrom(ComerciosMashupControlador.class)) {
            return (T) new ComerciosMashupControlador(comercios, sesion, Executors.newSingleThreadExecutor());
        }
        if (clase.isAssignableFrom(QrComercioMashupControlador.class)) {
            return (T) new QrComercioMashupControlador(comercios, sesion, Executors.newSingleThreadExecutor());
        }
        if (clase.isAssignableFrom(AgenciasMashupControlador.class)) {
            return (T) new AgenciasMashupControlador(agencias, sesion, Executors.newSingleThreadExecutor());
        }
        throw new IllegalArgumentException("Controlador desconocido: " + clase.getName());
    }
}
