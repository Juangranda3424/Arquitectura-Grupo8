using ec.edu.monster.api;
using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.modelo;

namespace ec.edu.monster.mashup.api;

/// <summary>Envoltura de las respuestas del Mashup: la común más <c>datos</c>.</summary>
public class RespuestaMashupDto<T> : RespuestaBaseDto
{
    public T? Datos { get; set; }
}

public interface IMashupCliente
{
    Task<UsuarioMashup> LoginAsync(string usuario, string clave);
    Task<PerfilCliente> PerfilAsync(string usuario, string clave);
    Task<List<CuentaDto>> CuentasAsync(string usuario, string clave);
    Task<List<MovimientoDto>> MovimientosAsync(string usuario, string clave, string idCuenta);
    Task<OperacionDto> OperarAsync(string usuario, string clave, string idCuenta, bool deposito, string valor);
    Task<ConversionDto> ConvertirCuentaAsync(string usuario, string clave, string idCuenta, string destino);
    Task<ConversionDto> ConvertirImporteAsync(string usuario, string clave, string importe, string origen,
        string destino);
    Task<DatosComercioDto> IdentificarComercioAsync(string usuario, string clave, string token);
    Task<ReferenciaDto> PagarAsync(string usuario, string clave, string idCuenta, string token, string importe,
        string solicitud);
    Task<PagoDto> ComprobanteAsync(string usuario, string clave, string referencia);
    Task<List<PagoDto>> HistorialPagosAsync(string usuario, string clave);
    Task<List<ComercioDto>> ComerciosAsync(string usuario, string clave);
    Task<List<ComercioDto>> RegistrarComercioAsync(string usuario, string clave, SolicitudComercio solicitud);
    Task<QrDto> GenerarQrAsync(string usuario, string clave, string idComercio);
    Task<QrDto> QrAsync(string usuario, string clave, string idQr);
    Task<List<AgenciaDto>> AgenciasAsync(string usuario, string clave);
}

/// <summary>Cliente REST de la capa <c>mashup/</c> del servidor.</summary>
public sealed class MashupClienteApi(ITransporte transporte) : IMashupCliente
{
    // Algunas consultas esperan a un servicio externo: necesitan más margen que la ventanilla.
    private static readonly Lazy<HttpClient> Http = new(() => new HttpClient { Timeout = TimeSpan.FromSeconds(30) });

    public static IMashupCliente Crear() =>
        new MashupClienteApi(new TransporteHttp(ConfiguracionApi.UrlBase(), Http.Value));

    public Task<UsuarioMashup> LoginAsync(string usuario, string clave) =>
        LlamarAsync<UsuarioMashup>("POST", "auth/login",
            TraductorApi.Cuerpo("usuario", usuario, "clave", clave), null);

    public Task<PerfilCliente> PerfilAsync(string usuario, string clave) =>
        LlamarAsync<PerfilCliente>("GET", "auth/perfil", null, TraductorApi.AutorizacionBasic(usuario, clave));

    public Task<List<CuentaDto>> CuentasAsync(string usuario, string clave) =>
        LeerAsync<List<CuentaDto>>(usuario, clave, "cuentas");

    public Task<List<MovimientoDto>> MovimientosAsync(string usuario, string clave, string idCuenta) =>
        LeerAsync<List<MovimientoDto>>(usuario, clave, Cuenta(idCuenta) + "/movimientos");

    public Task<OperacionDto> OperarAsync(string usuario, string clave, string idCuenta, bool deposito,
        string valor) =>
        LlamarAsync<OperacionDto>("POST", Cuenta(idCuenta) + (deposito ? "/depositos" : "/retiros"),
            TraductorApi.Cuerpo("valor", valor), TraductorApi.AutorizacionBasic(usuario, clave));

    public Task<ConversionDto> ConvertirCuentaAsync(string usuario, string clave, string idCuenta, string destino) =>
        LeerAsync<ConversionDto>(usuario, clave,
            "consultas/conversion?cuenta=" + Cod(idCuenta) + "&destino=" + Cod(destino));

    public Task<ConversionDto> ConvertirImporteAsync(string usuario, string clave, string importe, string origen,
        string destino) =>
        LeerAsync<ConversionDto>(usuario, clave,
            "consultas/conversion?importe=" + Cod(importe) + "&origen=" + Cod(origen) + "&destino=" + Cod(destino));

    public Task<DatosComercioDto> IdentificarComercioAsync(string usuario, string clave, string token) =>
        LeerAsync<DatosComercioDto>(usuario, clave, "pagos/comercio?token=" + Cod(token));

    public Task<ReferenciaDto> PagarAsync(string usuario, string clave, string idCuenta, string token, string importe,
        string solicitud) =>
        LlamarAsync<ReferenciaDto>("POST", "pagos",
            TraductorApi.Cuerpo("idCuenta", idCuenta, "token", token, "importe", importe, "clave", solicitud),
            TraductorApi.AutorizacionBasic(usuario, clave));

    public Task<PagoDto> ComprobanteAsync(string usuario, string clave, string referencia) =>
        LeerAsync<PagoDto>(usuario, clave, "pagos/" + Cod(referencia));

    public Task<List<PagoDto>> HistorialPagosAsync(string usuario, string clave) =>
        LeerAsync<List<PagoDto>>(usuario, clave, "pagos/historial");

    public Task<List<ComercioDto>> ComerciosAsync(string usuario, string clave) =>
        LeerAsync<List<ComercioDto>>(usuario, clave, "comercios");

    public Task<List<ComercioDto>> RegistrarComercioAsync(string usuario, string clave, SolicitudComercio solicitud) =>
        LlamarAsync<List<ComercioDto>>("POST", "comercios", TraductorApi.Cuerpo(
            "nombre", solicitud.Nombre, "ruc", solicitud.Ruc, "direccion", solicitud.Direccion,
            "telefono", solicitud.Telefono, "correo", solicitud.Correo),
            TraductorApi.AutorizacionBasic(usuario, clave));

    public Task<QrDto> GenerarQrAsync(string usuario, string clave, string idComercio) =>
        LlamarAsync<QrDto>("POST", "comercios/" + Cod(idComercio) + "/qr", null,
            TraductorApi.AutorizacionBasic(usuario, clave));

    public Task<QrDto> QrAsync(string usuario, string clave, string idQr) =>
        LeerAsync<QrDto>(usuario, clave, "comercios/qr/" + Cod(idQr));

    public Task<List<AgenciaDto>> AgenciasAsync(string usuario, string clave) =>
        LeerAsync<List<AgenciaDto>>(usuario, clave, "consultas/agencias");

    private static string Cod(string texto) => TraductorApi.Codificar(texto);

    private static string Cuenta(string id) => "cuentas/" + Cod(id);

    private Task<T> LeerAsync<T>(string usuario, string clave, string ruta) =>
        LlamarAsync<T>("GET", ruta, null, TraductorApi.AutorizacionBasic(usuario, clave));

    private async Task<T> LlamarAsync<T>(string metodo, string ruta, string? cuerpo, string? autorizacion)
    {
        var respuesta = await TraductorApi.LlamarAsync<RespuestaMashupDto<T>>(
            transporte, metodo, "mashup/" + ruta, cuerpo, autorizacion);
        if (!respuesta.EsOk)
        {
            throw new ExcepcionServicio(respuesta.Codigo ?? ExcepcionServicio.Srv000,
                respuesta.Mensaje ?? ExcepcionServicio.MensajeSrv000);
        }
        return respuesta.Datos
            ?? throw new ExcepcionServicio(ExcepcionServicio.Srv000, ExcepcionServicio.MensajeSrv000);
    }
}
