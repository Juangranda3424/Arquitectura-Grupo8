using CoreWCF;
using CoreWCF.Channels;
using ec.edu.monster.mashup.controlador;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.ws.contrato;
using ec.edu.monster.ws.contrato;

namespace ec.edu.monster.mashup.ws;

/// <summary>Endpoint SOAP publicado como ServicioMashup. Solo recibe, delega y devuelve.</summary>
[ServiceBehavior(Name = ConvencionSoap.ServicioMashup, Namespace = ConvencionSoap.Tns,
    InstanceContextMode = InstanceContextMode.PerCall, ConcurrencyMode = ConcurrencyMode.Multiple)]
public class MashupWS(MashupControlador controlador) : IMashupWS
{
    public RespuestaMashupSesion IniciarSesion(string? usuario, string? clave) =>
        MashupMapeador.ARespuestaSesion(controlador.Login(usuario, clave, Origen()));

    public RespuestaMashupPerfil ObtenerPerfil(string? usuario, string? clave) =>
        MashupMapeador.ARespuestaPerfil(controlador.Perfil(Acceso(usuario, clave)));

    public RespuestaMashupCuentas ListarCuentas(string? usuario, string? clave) =>
        MashupMapeador.ARespuestaCuentas(controlador.Cuentas(Acceso(usuario, clave)));

    public RespuestaMashupMovimientos ListarMovimientos(string? usuario, string? clave, string? idCuenta) =>
        MashupMapeador.ARespuestaMovimientos(controlador.Movimientos(Acceso(usuario, clave), idCuenta));

    public RespuestaMashupOperacion Depositar(string? usuario, string? clave, string? idCuenta, string? valor) =>
        MashupMapeador.ARespuestaOperacion(controlador.Depositar(Acceso(usuario, clave), idCuenta, valor));

    public RespuestaMashupOperacion Retirar(string? usuario, string? clave, string? idCuenta, string? valor) =>
        MashupMapeador.ARespuestaOperacion(controlador.Retirar(Acceso(usuario, clave), idCuenta, valor));

    public RespuestaMashupConversion ConvertirMoneda(string? usuario, string? clave, string? cuenta, string? importe, string? origen, string? destino) =>
        MashupMapeador.ARespuestaConversion(controlador.Convertir(Acceso(usuario, clave), cuenta, importe, origen, destino));

    public RespuestaMashupAgencias ListarAgencias(string? usuario, string? clave) =>
        MashupMapeador.ARespuestaAgencias(controlador.Agencias(Acceso(usuario, clave)));

    public RespuestaMashupComercios ListarComercios(string? usuario, string? clave) =>
        MashupMapeador.ARespuestaComercios(controlador.Comercios(Acceso(usuario, clave)));

    public RespuestaMashupComercios RegistrarComercio(string? usuario, string? clave, string? nombre, string? ruc, string? direccion, string? telefono, string? correo) =>
        MashupMapeador.ARespuestaComercios(controlador.RegistrarComercio(Acceso(usuario, clave),
            new SolicitudComercio(nombre, ruc, direccion, telefono, correo)));

    public RespuestaMashupQr GenerarQr(string? usuario, string? clave, string? idComercio) =>
        MashupMapeador.ARespuestaQr(controlador.GenerarQR(Acceso(usuario, clave), idComercio));

    public RespuestaMashupQr ObtenerQr(string? usuario, string? clave, string? idQr) =>
        MashupMapeador.ARespuestaQr(controlador.ObtenerQR(Acceso(usuario, clave), idQr));

    public RespuestaMashupDatosComercio IdentificarComercio(string? usuario, string? clave, string? token) =>
        MashupMapeador.ARespuestaDatosComercio(controlador.IdentificarComercio(Acceso(usuario, clave), token));

    public RespuestaMashupReferencia PagarConQr(string? usuario, string? clave, string? idCuenta, string? token, string? importe, string? claveIdempotencia) =>
        MashupMapeador.ARespuestaReferencia(controlador.Pagar(Acceso(usuario, clave), idCuenta, token, importe, claveIdempotencia));

    public RespuestaMashupPago ObtenerComprobante(string? usuario, string? clave, string? referencia) =>
        MashupMapeador.ARespuestaPago(controlador.Comprobante(Acceso(usuario, clave), referencia));

    public RespuestaMashupPagos ListarHistorialPagos(string? usuario, string? clave) =>
        MashupMapeador.ARespuestaPagos(controlador.HistorialPagos(Acceso(usuario, clave)));

    private static Acceso Acceso(string? usuario, string? clave) => new(usuario ?? "", clave ?? "", Origen());

    /// <summary>Dirección de la conexión, que el cliente no puede alterar; se usa en el control de intentos.</summary>
    private static string Origen() =>
        OperationContext.Current?.IncomingMessageProperties.TryGetValue(RemoteEndpointMessageProperty.Name,
            out object? valor) == true && valor is RemoteEndpointMessageProperty remoto
            ? remoto.Address
            : "desconocido";
}
