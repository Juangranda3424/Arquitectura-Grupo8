using CoreWCF;
using ec.edu.monster.controlador;
using ec.edu.monster.ws.contrato;

namespace ec.edu.monster.ws;

/// <summary>
/// Endpoint SOAP publicado como ServicioTransaccion. Solo recibe, delega y devuelve.
/// </summary>
[ServiceBehavior(Name = ConvencionSoap.ServicioTransaccion, Namespace = ConvencionSoap.Tns,
    InstanceContextMode = InstanceContextMode.PerCall, ConcurrencyMode = ConcurrencyMode.Multiple)]
public class CuentaWS : ICuentaWS
{
    private readonly CuentaControlador _controlador;

    public CuentaWS(CuentaControlador controlador)
    {
        _controlador = controlador;
    }

    public RespuestaDeposito RealizarDeposito(string codigoCuenta, string importe,
        string usuarioEmpleado, string claveEmpleado) =>
        CuentaMapeador.ARespuestaDeposito(
            _controlador.Depositar(codigoCuenta, importe, usuarioEmpleado, claveEmpleado));

    public RespuestaRetiro RealizarRetiro(string codigoCuenta, string importe,
        string usuarioEmpleado, string claveEmpleado) =>
        CuentaMapeador.ARespuestaRetiro(
            _controlador.Retirar(codigoCuenta, importe, usuarioEmpleado, claveEmpleado));

    public RespuestaTransferencia RealizarTransferencia(string cuentaOrigen, string cuentaDestino,
        string importe, string usuarioEmpleado, string claveEmpleado) =>
        CuentaMapeador.ARespuestaTransferencia(
            _controlador.Transferir(cuentaOrigen, cuentaDestino, importe, usuarioEmpleado, claveEmpleado));
}
