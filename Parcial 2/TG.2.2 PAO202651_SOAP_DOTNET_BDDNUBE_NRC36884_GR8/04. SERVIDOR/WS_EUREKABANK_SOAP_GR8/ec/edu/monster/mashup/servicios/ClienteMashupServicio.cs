using ec.edu.monster.mashup.db;
using ec.edu.monster.mashup.excepciones;
using ec.edu.monster.mashup.modelo;

namespace ec.edu.monster.mashup.servicios;

public class ClienteMashupServicio(IClienteMashupRepositorio clientes)
{
    public Cliente ObtenerPerfil(long idCliente) =>
        clientes.BuscarPorId(idCliente)
        ?? throw new ExcepcionNegocio(TipoError.NoEncontrado, "No se encontraron los datos del cliente");
}
