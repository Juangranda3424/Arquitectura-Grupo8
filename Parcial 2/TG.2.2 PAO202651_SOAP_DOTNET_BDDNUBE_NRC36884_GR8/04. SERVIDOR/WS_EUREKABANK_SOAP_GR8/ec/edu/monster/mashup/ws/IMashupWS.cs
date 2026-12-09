using CoreWCF;
using ec.edu.monster.mashup.ws.contrato;
using ec.edu.monster.ws.contrato;

namespace ec.edu.monster.mashup.ws;

/// <summary>
/// Contrato del servicio SOAP ServicioMashup (un único WSDL para todo el Mashup). El servidor no guarda sesión:
/// cada operación lleva el usuario y la clave. El prefijo mashup evita choques con la ventanilla en los clientes.
/// </summary>
[ServiceContract(Name = ConvencionSoap.ServicioMashup, Namespace = ConvencionSoap.Tns)]
public interface IMashupWS
{
    [OperationContract(Name = "mashupIniciarSesion")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaMashupSesion IniciarSesion(string? usuario, string? clave);

    [OperationContract(Name = "mashupObtenerPerfil")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaMashupPerfil ObtenerPerfil(string? usuario, string? clave);

    [OperationContract(Name = "mashupListarCuentas")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaMashupCuentas ListarCuentas(string? usuario, string? clave);

    [OperationContract(Name = "mashupListarMovimientos")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaMashupMovimientos ListarMovimientos(string? usuario, string? clave, string? idCuenta);

    [OperationContract(Name = "mashupDepositar")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaMashupOperacion Depositar(string? usuario, string? clave, string? idCuenta, string? valor);

    [OperationContract(Name = "mashupRetirar")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaMashupOperacion Retirar(string? usuario, string? clave, string? idCuenta, string? valor);

    [OperationContract(Name = "mashupConvertirMoneda")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaMashupConversion ConvertirMoneda(string? usuario, string? clave, string? cuenta, string? importe, string? origen, string? destino);

    [OperationContract(Name = "mashupListarAgencias")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaMashupAgencias ListarAgencias(string? usuario, string? clave);

    [OperationContract(Name = "mashupListarComercios")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaMashupComercios ListarComercios(string? usuario, string? clave);

    [OperationContract(Name = "mashupRegistrarComercio")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaMashupComercios RegistrarComercio(string? usuario, string? clave, string? nombre, string? ruc, string? direccion, string? telefono, string? correo);

    [OperationContract(Name = "mashupGenerarQr")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaMashupQr GenerarQr(string? usuario, string? clave, string? idComercio);

    [OperationContract(Name = "mashupObtenerQr")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaMashupQr ObtenerQr(string? usuario, string? clave, string? idQr);

    [OperationContract(Name = "mashupIdentificarComercio")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaMashupDatosComercio IdentificarComercio(string? usuario, string? clave, string? token);

    [OperationContract(Name = "mashupPagarConQr")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaMashupReferencia PagarConQr(string? usuario, string? clave, string? idCuenta, string? token, string? importe, string? claveIdempotencia);

    [OperationContract(Name = "mashupObtenerComprobante")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaMashupPago ObtenerComprobante(string? usuario, string? clave, string? referencia);

    [OperationContract(Name = "mashupListarHistorialPagos")]
    [return: MessageParameter(Name = ConvencionSoap.Retorno)]
    RespuestaMashupPagos ListarHistorialPagos(string? usuario, string? clave);
}
