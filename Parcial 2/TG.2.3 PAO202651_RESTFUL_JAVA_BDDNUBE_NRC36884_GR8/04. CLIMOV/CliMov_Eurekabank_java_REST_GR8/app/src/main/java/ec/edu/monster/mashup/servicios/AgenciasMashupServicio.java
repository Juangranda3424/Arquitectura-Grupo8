package ec.edu.monster.mashup.servicios;

import ec.edu.monster.mashup.api.ClienteMashup;
import ec.edu.monster.mashup.modelo.AgenciaMapa;
import ec.edu.monster.mashup.modelo.SesionMashup;

import java.util.List;

/**
 * Agencias para el mapa. Es el cliente quien las pide al servidor con sus credenciales: la página del mapa (WebView) nunca
 * las conoce. El servidor ya entrega solo las agencias activas y con coordenadas válidas.
 */
public class AgenciasMashupServicio extends ServicioMashup {

    private final ClienteMashup cliente;

    public AgenciasMashupServicio(ClienteMashup cliente, SesionMashup sesion) {
        super(sesion);
        this.cliente = cliente;
    }

    public List<AgenciaMapa> agencias() {
        return cliente.agencias(acceso());
    }
}
