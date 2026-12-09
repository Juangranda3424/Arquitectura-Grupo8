using CoreWCF;
using ec.edu.monster.controlador;
using ec.edu.monster.ws.contrato;

namespace ec.edu.monster.ws;

/// <summary>
/// Endpoint SOAP publicado como ServicioReporte. Solo recibe, delega y devuelve.
/// </summary>
[ServiceBehavior(Name = ConvencionSoap.ServicioReporte, Namespace = ConvencionSoap.Tns,
    InstanceContextMode = InstanceContextMode.PerCall, ConcurrencyMode = ConcurrencyMode.Multiple)]
public class MovimientoWS : IMovimientoWS
{
    private readonly MovimientoControlador _controlador;

    public MovimientoWS(MovimientoControlador controlador)
    {
        _controlador = controlador;
    }

    public RespuestaMovimientos ObtenerMovimientos(string codigoCuenta, string usuarioEmpleado, string claveEmpleado) =>
        MovimientoMapeador.ARespuestaMovimientos(
            _controlador.ObtenerMovimientos(codigoCuenta, usuarioEmpleado, claveEmpleado));
}
