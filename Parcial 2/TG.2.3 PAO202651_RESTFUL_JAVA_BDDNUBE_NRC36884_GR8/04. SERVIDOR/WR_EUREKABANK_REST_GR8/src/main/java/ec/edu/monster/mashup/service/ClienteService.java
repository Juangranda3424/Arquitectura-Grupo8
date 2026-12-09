package ec.edu.monster.mashup.service;

import ec.edu.monster.mashup.model.PerfilCliente;
import ec.edu.monster.mashup.repository.ClienteRepository;

public class ClienteService {

    private final ClienteRepository clientes;

    public ClienteService(ClienteRepository clientes) {
        this.clientes = clientes;
    }

    public PerfilCliente obtenerPerfil(Long idCliente) {
        return clientes.buscarPorId(idCliente)
                .map(c -> new PerfilCliente(c.getNombreCompleto(), c.getIdentificacion(),
                        c.getCorreo(), c.getTelefono()))
                .orElseThrow(() -> new ExcepcionNegocio(ExcepcionNegocio.Tipo.NO_ENCONTRADO, "No se encontraron los datos del cliente"));
    }
}
