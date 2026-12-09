using CoreWCF;
using ec.edu.monster.controlador;
using ec.edu.monster.ws.contrato;

namespace ec.edu.monster.ws;

/// <summary>
/// Endpoint SOAP publicado como ServicioAutenticacion. Solo recibe, delega y devuelve.
/// </summary>
[ServiceBehavior(Name = ConvencionSoap.ServicioAutenticacion, Namespace = ConvencionSoap.Tns,
    InstanceContextMode = InstanceContextMode.PerCall, ConcurrencyMode = ConcurrencyMode.Multiple)]
public class AutenticacionWS : IAutenticacionWS
{
    private readonly AutenticacionControlador _controlador;

    public AutenticacionWS(AutenticacionControlador controlador)
    {
        _controlador = controlador;
    }

    public RespuestaLogin Login(string usuario, string clave) =>
        AutenticacionMapeador.ARespuestaLogin(_controlador.Login(usuario, clave));
}
