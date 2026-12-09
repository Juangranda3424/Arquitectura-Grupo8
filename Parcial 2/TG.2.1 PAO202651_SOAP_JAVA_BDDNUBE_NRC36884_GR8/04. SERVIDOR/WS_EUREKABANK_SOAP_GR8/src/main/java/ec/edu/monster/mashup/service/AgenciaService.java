package ec.edu.monster.mashup.service;

import ec.edu.monster.mashup.model.Agencia;
import ec.edu.monster.mashup.model.AgenciaMapa;
import ec.edu.monster.mashup.repository.AgenciaRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.logging.Logger;

public class AgenciaService {

    private static final Logger LOG = Logger.getLogger(AgenciaService.class.getName());

    private final AgenciaRepository agencias;

    public AgenciaService(AgenciaRepository agencias) {
        this.agencias = agencias;
    }

    /** Agencias activas que se pueden representar en un mapa. */
    public List<AgenciaMapa> disponibles() {
        return agencias.listarActivas().stream()
                .filter(AgenciaService::tieneCoordenadasValidas)
                .map(a -> new AgenciaMapa(a.getIdAgencia(), a.getCodigo(), a.getNombre(),
                        a.getDireccion(), a.getCiudad(), a.getProvincia(), a.getTelefono(),
                        a.getHorario(), a.getServicios(), a.getLatitud(), a.getLongitud()))
                .toList();
    }

    private static boolean tieneCoordenadasValidas(Agencia agencia) {
        boolean validas = dentro(agencia.getLatitud(), 90) && dentro(agencia.getLongitud(), 180);
        if (!validas) {
            LOG.warning(() -> "Agencia excluida del mapa por coordenadas inválidas: " + agencia.getCodigo());
        }
        return validas;
    }

    private static boolean dentro(BigDecimal valor, int limite) {
        return valor != null && valor.abs().compareTo(BigDecimal.valueOf(limite)) <= 0;
    }
}
