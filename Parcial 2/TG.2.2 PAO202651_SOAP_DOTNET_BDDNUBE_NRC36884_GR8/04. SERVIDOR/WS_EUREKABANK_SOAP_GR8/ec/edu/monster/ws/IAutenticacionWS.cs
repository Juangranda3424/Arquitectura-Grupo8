using CoreWCF;
using ec.edu.monster.ws.contrato;

namespace ec.edu.monster.ws;

/// <summary>
/// Contrato del servicio SOAP ServicioAutenticacion. Los nombres de los parámetros son los nombres XML.
/// </summary>
[ServiceContract(Name = ConvencionSoap.ServicioAutenticacion, Namespace = ConvencionSoap.Tns)]
public interface IAutenticacionWS
{
    [OperationContract(Name = "login")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaLogin Login(string usuario, string clave);
}
