using CoreWCF;
using ec.edu.monster.ws.contrato;

namespace ec.edu.monster.ws;

/// <summary>
/// Contrato del servicio SOAP ServicioTransaccion. Los nombres de los parámetros son los nombres XML.
/// </summary>
[ServiceContract(Name = ConvencionSoap.ServicioTransaccion, Namespace = ConvencionSoap.Tns)]
public interface ICuentaWS
{
    [OperationContract(Name = "realizarDeposito")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaDeposito RealizarDeposito(string codigoCuenta, string importe, string usuarioEmpleado, string claveEmpleado);

    [OperationContract(Name = "realizarRetiro")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaRetiro RealizarRetiro(string codigoCuenta, string importe, string usuarioEmpleado, string claveEmpleado);

    [OperationContract(Name = "realizarTransferencia")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaTransferencia RealizarTransferencia(string cuentaOrigen, string cuentaDestino, string importe,
        string usuarioEmpleado, string claveEmpleado);
}
