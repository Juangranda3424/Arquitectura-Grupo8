package ec.edu.monster;

import android.app.Application;

import ec.edu.monster.controlador.FabricaControladores;
import ec.edu.monster.mashup.controlador.FabricaMashup;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.servicios.AgenciasMashupServicio;
import ec.edu.monster.mashup.servicios.AutenticacionMashupServicio;
import ec.edu.monster.mashup.servicios.BancaMashupServicio;
import ec.edu.monster.mashup.servicios.ComerciosMashupServicio;
import ec.edu.monster.mashup.servicios.PagosMashupServicio;
import ec.edu.monster.mashup.ws.ClienteMashup;
import ec.edu.monster.mashup.ws.ClienteMashupWS;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.servicios.CuentaServicio;
import ec.edu.monster.servicios.MovimientoServicio;
import ec.edu.monster.ws.AutenticacionClienteWS;
import ec.edu.monster.ws.ReporteClienteWS;
import ec.edu.monster.ws.TransaccionClienteWS;
import ec.edu.monster.vista.TemaApp;

/**
 * Punto de composición: crea UNA {@link Sesion}, los tres clientes SOAP y los tres servicios por proceso (más los del Mashup, con su propia sesión) y los comparte
 * con los controladores a través de la fábrica. La sesión vive solo en memoria: si Android mata el proceso se pierde y
 * la app vuelve al login (comportamiento esperado, ESPECIFICACION_CLIENTES.md §3).
 *
 * @author: Frederick Tipán
 */
public class AplicacionCliente extends Application {

    private FabricaControladores fabrica;
    private FabricaMashup fabricaMashup;

    @Override
    public void onCreate() {
        super.onCreate();
        // Identidad visual (S8): el modo claro/oscuro elegido se aplica antes de crear cualquier pantalla.
        TemaApp.aplicar(this);
        Sesion sesion = new Sesion();
        AutenticacionServicio autenticacion = new AutenticacionServicio(
                new AutenticacionClienteWS(getString(R.string.url_autenticacion)), sesion);
        CuentaServicio cuenta = new CuentaServicio(
                new TransaccionClienteWS(getString(R.string.url_transaccion)), sesion);
        MovimientoServicio movimiento = new MovimientoServicio(
                new ReporteClienteWS(getString(R.string.url_reporte)), sesion);
        fabrica = new FabricaControladores(autenticacion, cuenta, movimiento, sesion);

        // Mashup: sesión propia, independiente de la del empleado del SOA
        SesionMashup sesionMashup = new SesionMashup();
        ClienteMashup clienteMashup = new ClienteMashupWS(getString(R.string.url_mashup));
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
