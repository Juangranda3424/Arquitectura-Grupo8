using System.ServiceModel;
using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.ws;
using ec.edu.monster.ws.generado.mashup;

namespace ec.edu.monster.mashup.ws;

/// <summary>
/// Implementación SOAP sobre ServicioMashup: envuelve el proxy generado, envía las credenciales en cada operación y
/// copia la respuesta a los modelos propios del móvil. Ningún tipo generado sale de aquí.
/// </summary>
public sealed class MashupClienteWS(Func<ServicioMashupClient> crearProxy) : IMashupCliente
{
    // La conversión espera a un servicio externo y los listados crecen: más margen que en la ventanilla.
    private static readonly TimeSpan TiempoLimite = TimeSpan.FromSeconds(30);
    private const int TamanoMaximo = 4 * 1024 * 1024;

    public static IMashupCliente Crear()
    {
        string url = ConfiguracionServicio.UrlMashup();
        return new MashupClienteWS(() =>
        {
            BasicHttpBinding binding = ConfiguracionServicio.CrearBinding(url);
            binding.SendTimeout = binding.ReceiveTimeout = TiempoLimite;
            binding.MaxReceivedMessageSize = TamanoMaximo;
            return new ServicioMashupClient(binding, new EndpointAddress(url));
        });
    }

    public Task<UsuarioMashup> LoginAsync(string usuario, string clave) =>
        Llamar(p => p.mashupIniciarSesionAsync(usuario, clave), Convertir);

    public Task<PerfilCliente> PerfilAsync(string usuario, string clave) =>
        Llamar(p => p.mashupObtenerPerfilAsync(usuario, clave), Convertir);

    public Task<List<CuentaDto>> CuentasAsync(string usuario, string clave) =>
        Llamar(p => p.mashupListarCuentasAsync(usuario, clave), Convertir);

    public Task<List<MovimientoDto>> MovimientosAsync(string usuario, string clave, string idCuenta) =>
        Llamar(p => p.mashupListarMovimientosAsync(usuario, clave, idCuenta), Convertir);

    public Task<OperacionDto> OperarAsync(string usuario, string clave, string idCuenta, bool deposito, string valor) => deposito
        ? Llamar(p => p.mashupDepositarAsync(usuario, clave, idCuenta, valor), Convertir)
        : Llamar(p => p.mashupRetirarAsync(usuario, clave, idCuenta, valor), Convertir);

    public Task<ConversionDto> ConvertirCuentaAsync(string usuario, string clave, string idCuenta, string destino) =>
        Llamar(p => p.mashupConvertirMonedaAsync(usuario, clave, idCuenta, null, null, destino), Convertir);

    public Task<ConversionDto> ConvertirImporteAsync(string usuario, string clave, string importe, string origen, string destino) =>
        Llamar(p => p.mashupConvertirMonedaAsync(usuario, clave, null, importe, origen, destino), Convertir);

    public Task<DatosComercioDto> IdentificarComercioAsync(string usuario, string clave, string token) =>
        Llamar(p => p.mashupIdentificarComercioAsync(usuario, clave, token), Convertir);

    public Task<ReferenciaDto> PagarAsync(string usuario, string clave, string idCuenta, string token, string importe, string solicitud) =>
        Llamar(p => p.mashupPagarConQrAsync(usuario, clave, idCuenta, token, importe, solicitud), Convertir);

    public Task<PagoDto> ComprobanteAsync(string usuario, string clave, string referencia) =>
        Llamar(p => p.mashupObtenerComprobanteAsync(usuario, clave, referencia), Convertir);

    public Task<List<PagoDto>> HistorialPagosAsync(string usuario, string clave) =>
        Llamar(p => p.mashupListarHistorialPagosAsync(usuario, clave), Convertir);

    public Task<List<ComercioDto>> ComerciosAsync(string usuario, string clave) =>
        Llamar(p => p.mashupListarComerciosAsync(usuario, clave), Convertir);

    public Task<List<ComercioDto>> RegistrarComercioAsync(string usuario, string clave, SolicitudComercio s) =>
        Llamar(p => p.mashupRegistrarComercioAsync(usuario, clave, s.Nombre, s.Ruc, s.Direccion, s.Telefono, s.Correo), Convertir);

    public Task<QrDto> GenerarQrAsync(string usuario, string clave, string idComercio) =>
        Llamar(p => p.mashupGenerarQrAsync(usuario, clave, idComercio), Convertir);

    public Task<QrDto> QrAsync(string usuario, string clave, string idQr) =>
        Llamar(p => p.mashupObtenerQrAsync(usuario, clave, idQr), Convertir);

    public Task<List<AgenciaDto>> AgenciasAsync(string usuario, string clave) =>
        Llamar(p => p.mashupListarAgenciasAsync(usuario, clave), Convertir);

    private async Task<TDatos> Llamar<TRespuesta, TDatos>(Func<ServicioMashupClient, Task<TRespuesta>> operacion,
        Func<TRespuesta, TDatos> convertir) where TRespuesta : RespuestaBase =>
        convertir(Exigir(await TraductorRed.LlamarAsync(crearProxy, operacion)));

    /// <summary>La respuesta, solo si es de éxito; si no, la excepción con el código y el mensaje del servidor.</summary>
    internal static TRespuesta Exigir<TRespuesta>(TRespuesta? respuesta) where TRespuesta : RespuestaBase
    {
        if (respuesta?.estado == "OK")
        {
            return respuesta;
        }
        throw new ExcepcionServicio(respuesta?.codigo ?? ExcepcionServicio.Srv000,
            respuesta?.mensaje ?? ExcepcionServicio.MensajeSrv000);
    }

    private static string T(string? texto) => texto ?? "";

    private static List<TDestino> Lista<TOrigen, TDestino>(IEnumerable<TOrigen>? origen,
        Func<TOrigen, TDestino> convertir) => origen?.Select(convertir).ToList() ?? [];

    private static UsuarioMashup Convertir(RespuestaMashupSesion r) =>
        new(T(r.clienteId), T(r.nombre), T(r.rol));

    private static PerfilCliente Convertir(RespuestaMashupPerfil r) =>
        new(T(r.nombreCompleto), T(r.identificacion), T(r.correo), r.telefono);

    private static OperacionDto Convertir(RespuestaMashupOperacion r) =>
        new(T(r.tipo), T(r.valor), T(r.saldoAnterior), T(r.saldoNuevo), T(r.numeroCuenta), T(r.moneda));

    private static ConversionDto Convertir(RespuestaMashupConversion r) =>
        new(T(r.importe), T(r.origen), T(r.destino), T(r.tasa), r.fecha, T(r.resultado));

    private static DatosComercioDto Convertir(RespuestaMashupDatosComercio r) =>
        new(T(r.nombre), T(r.ruc), r.direccion);

    private static ReferenciaDto Convertir(RespuestaMashupReferencia r) =>
        new(T(r.referencia));

    private static PagoDto Convertir(RespuestaMashupPago r) =>
        new(T(r.referencia), T(r.cliente), T(r.comercio), T(r.importe), T(r.moneda), T(r.cuentaOrigen),
        T(r.estadoPago), r.fecha);

    private static QrDto Convertir(RespuestaMashupQr r) =>
        new(T(r.idQR), T(r.contenido), T(r.imagenBase64));

    internal static List<CuentaDto> Convertir(RespuestaMashupCuentas r) =>
        Lista(r.cuentas, x => new CuentaDto(T(x.id), T(x.numero), T(x.tipo), T(x.saldo), T(x.moneda), T(x.estadoCuenta)));

    internal static List<MovimientoDto> Convertir(RespuestaMashupMovimientos r) =>
        Lista(r.movimientos, x => new MovimientoDto(T(x.fecha), T(x.tipo), T(x.valor), x.descripcion, T(x.saldoResultante)));

    internal static List<PagoDto> Convertir(RespuestaMashupPagos r) =>
        Lista(r.pagos, x => new PagoDto(T(x.referencia), T(x.cliente), T(x.comercio), T(x.importe), T(x.moneda),
            T(x.cuentaOrigen), T(x.estadoPago), x.fecha));

    internal static List<ComercioDto> Convertir(RespuestaMashupComercios r) =>
        Lista(r.comercios, x => new ComercioDto(T(x.id), T(x.nombre), T(x.ruc), T(x.numeroCuenta), T(x.estadoComercio), x.idQR, x.token));

    internal static List<AgenciaDto> Convertir(RespuestaMashupAgencias r) =>
        Lista(r.agencias, x => new AgenciaDto(T(x.id), T(x.codigoAgencia), T(x.nombre), T(x.direccion), T(x.ciudad), T(x.provincia),
            x.telefono, x.horario, x.servicios, T(x.latitud), T(x.longitud)));
}
