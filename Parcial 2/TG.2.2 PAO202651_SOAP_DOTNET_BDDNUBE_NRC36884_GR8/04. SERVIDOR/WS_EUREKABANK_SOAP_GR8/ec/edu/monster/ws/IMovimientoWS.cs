using CoreWCF;
using ec.edu.monster.ws.contrato;

namespace ec.edu.monster.ws;

/// <summary>
/// Contrato del servicio SOAP ServicioReporte. Los nombres de los parámetros son los nombres XML.
/// </summary>
[ServiceContract(Name = ConvencionSoap.ServicioReporte, Namespace = ConvencionSoap.Tns)]
public interface IMovimientoWS
{
    [OperationContract(Name = "obtenerMovimientos")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaMovimientos ObtenerMovimientos(string codigoCuenta, string usuarioEmpleado, string claveEmpleado);
}
