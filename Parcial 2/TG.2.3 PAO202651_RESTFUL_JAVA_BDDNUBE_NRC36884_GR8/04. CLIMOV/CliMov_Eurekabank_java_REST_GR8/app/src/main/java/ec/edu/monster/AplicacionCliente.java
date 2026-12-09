package ec.edu.monster;

import android.app.Application;

import ec.edu.monster.api.AutenticacionClienteApi;
import ec.edu.monster.api.ConfiguracionApi;
import ec.edu.monster.api.ReporteClienteApi;
import ec.edu.monster.api.TransaccionClienteApi;
import ec.edu.monster.controlador.FabricaControladores;
import ec.edu.monster.mashup.api.ClienteMashup;
import ec.edu.monster.mashup.api.ClienteMashupApi;
import ec.edu.monster.mashup.controlador.FabricaMashup;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.servicios.AgenciasMashupServicio;
import ec.edu.monster.mashup.servicios.AutenticacionMashupServicio;
import ec.edu.monster.mashup.servicios.BancaMashupServicio;
import ec.edu.monster.mashup.servicios.ComerciosMashupServicio;
import ec.edu.monster.mashup.servicios.PagosMashupServicio;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.servicios.CuentaServicio;
import ec.edu.monster.servicios.MovimientoServicio;
import ec.edu.monster.vista.Tema;

/**
 * Punto de composición: fija la URL base de la API (de {@code res/values/config.xml}), crea UNA {@link Sesion}, los tres
 * clientes REST y los tres servicios por proceso y los comparte con los controladores a través de la fábrica. La sesión
 * vive solo en memoria: si Android mata el proceso se pierde y la app vuelve al login (comportamiento esperado,
 * ESPECIFICACION_CLIENTES.md §3).
 *
 * @author: Frederick Tipán
 */
public class AplicacionCliente extends Application {

    private FabricaControladores fabrica;
    private FabricaMashup fabricaMashup;

    @Override
    public void onCreate() {
        super.onCreate();
        // Modo claro/oscuro guardado (S8): se aplica antes de que exista cualquier pantalla.
        Tema.aplicarGuardado(this);
        ConfiguracionApi.fijarUrlBase(getString(R.string.url_base_api));
        Sesion sesion = new Sesion();
        AutenticacionServicio autenticacion = new AutenticacionServicio(AutenticacionClienteApi.crear(), sesion);
        CuentaServicio cuenta = new CuentaServicio(TransaccionClienteApi.crear(), sesion);
        MovimientoServicio movimiento = new MovimientoServicio(ReporteClienteApi.crear(), sesion);
        fabrica = new FabricaControladores(autenticacion, cuenta, movimiento, sesion);

        // Mashup: sesión propia, independiente de la del empleado del SOA
        SesionMashup sesionMashup = new SesionMashup();
        ClienteMashup clienteMashup = ClienteMashupApi.crear();
        AutenticacionMashupServicio autenticacionMashup = new AutenticacionMashupServicio(clienteMashup, sesionMashup);
        BancaMashupServicio bancaMashup = new BancaMashupServicio(clienteMashup, sesionMashup);
        PagosMashupServicio pagosMashup = new PagosMashupServicio(clienteMashup, sesionMashup);
        ComerciosMashupServicio comerciosMashup = new ComerciosMashupServicio(clienteMashup, sesionMashup);
        AgenciasMashupServicio agenciasMashup = new AgenciasMashupServicio(clienteMashup, sesionMashup);
        fabricaMashup = new FabricaMashup(autenticacionMashup, bancaMashup, pagosMashup, comerciosMashup,
                agenciasMashup, sesionMashup);
    }

    public FabricaControladores getFabrica() {
        return fabrica;
    }

    public FabricaMashup getFabricaMashup() {
        return fabricaMashup;
    }
}
