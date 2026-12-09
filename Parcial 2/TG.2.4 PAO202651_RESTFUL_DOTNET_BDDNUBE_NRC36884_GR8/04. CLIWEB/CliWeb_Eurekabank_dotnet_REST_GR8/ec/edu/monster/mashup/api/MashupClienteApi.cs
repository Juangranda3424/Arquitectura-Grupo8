using ec.edu.monster.api;
using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.modelo;

namespace ec.edu.monster.mashup.api;

/// <summary>Envoltura del Mashup: la común más los datos de la operación.</summary>
public class RespuestaMashupDto<T> : RespuestaBaseDto
{
    public T? Datos { get; set; }
}

/// <summary>Operaciones del Mashup. Un error del servidor o de red llega como <see cref="ExcepcionServicio"/>.</summary>
public interface IMashupCliente
{
    Task<SesionDto> LoginAsync(string usuario, string clave);
    Task<PerfilDto> PerfilAsync(AccesoMashup acceso);
    Task<List<CuentaDto>> CuentasAsync(AccesoMashup acceso);
    Task<List<MovimientoDto>> MovimientosAsync(AccesoMashup acceso, string idCuenta);
    Task<OperacionDto> DepositarAsync(AccesoMashup acceso, string idCuenta, string valor);
    Task<OperacionDto> RetirarAsync(AccesoMashup acceso, string idCuenta, string valor);
    Task<ConversionDto> ConvertirCuentaAsync(AccesoMashup acceso, string idCuenta, string destino);
    Task<ConversionDto> ConvertirImporteAsync(AccesoMashup acceso, string importe, string origen, string destino);
    Task<DatosComercioDto> IdentificarComercioAsync(AccesoMashup acceso, string token);
    Task<ReferenciaDto> PagarAsync(AccesoMashup acceso, string idCuenta, string token, string importe, string clave);
    Task<PagoDto> ComprobanteAsync(AccesoMashup acceso, string referencia);
    Task<List<PagoDto>> HistorialPagosAsync(AccesoMashup acceso);
    Task<List<ComercioDto>> ComerciosAsync(AccesoMashup acceso);
    Task<List<ComercioDto>> RegistrarComercioAsync(AccesoMashup acceso, SolicitudComercio solicitud);
    Task<QrDto> GenerarQrAsync(AccesoMashup acceso, string idComercio);
    Task<QrDto> QrAsync(AccesoMashup acceso, string idQr);
    Task<List<AgenciaDto>> AgenciasAsync(AccesoMashup acceso);
}

/// <summary>Implementación REST sobre <c>mashup/…</c>, con autenticación Basic en cada petición.</summary>
public sealed class MashupClienteApi(ITransporte transporte) : IMashupCliente
{
    // La conversión espera a un servicio externo: necesita más margen que el resto del cliente.
    private static readonly Lazy<HttpClient> Http = new(() => new HttpClient { Timeout = TimeSpan.FromSeconds(30) });

    public static IMashupCliente Crear() =>
        new MashupClienteApi(new TransporteHttp(ConfiguracionApi.UrlBase(), Http.Value));

    public Task<SesionDto> LoginAsync(string usuario, string clave) =>
        Llamar<SesionDto>("POST", "auth/login", TraductorApi.Cuerpo("usuario", usuario, "clave", clave), null);

    public Task<PerfilDto> PerfilAsync(AccesoMashup acceso) => Leer<PerfilDto>(acceso, "auth/perfil");

    public Task<List<CuentaDto>> CuentasAsync(AccesoMashup acceso) => Leer<List<CuentaDto>>(acceso, "cuentas");

    public Task<List<MovimientoDto>> MovimientosAsync(AccesoMashup acceso, string idCuenta) =>
        Leer<List<MovimientoDto>>(acceso, Cuenta(idCuenta) + "/movimientos");

    public Task<OperacionDto> DepositarAsync(AccesoMashup acceso, string idCuenta, string valor) =>
        Operar(acceso, Cuenta(idCuenta) + "/depositos", valor);

    public Task<OperacionDto> RetirarAsync(AccesoMashup acceso, string idCuenta, string valor) =>
        Operar(acceso, Cuenta(idCuenta) + "/retiros", valor);

    public Task<ConversionDto> ConvertirCuentaAsync(AccesoMashup acceso, string idCuenta, string destino) =>
        Leer<ConversionDto>(acceso, "consultas/conversion?cuenta=" + Cod(idCuenta) + "&destino=" + Cod(destino));

    public Task<ConversionDto> ConvertirImporteAsync(AccesoMashup acceso, string importe, string origen,
        string destino) =>
        Leer<ConversionDto>(acceso,
            "consultas/conversion?importe=" + Cod(importe) + "&origen=" + Cod(origen) + "&destino=" + Cod(destino));

    public Task<DatosComercioDto> IdentificarComercioAsync(AccesoMashup acceso, string token) =>
        Leer<DatosComercioDto>(acceso, "pagos/comercio?token=" + Cod(token));

    public Task<ReferenciaDto> PagarAsync(AccesoMashup acceso, string idCuenta, string token, string importe,
        string clave) =>
        Llamar<ReferenciaDto>("POST", "pagos",
            TraductorApi.Cuerpo("idCuenta", idCuenta, "token", token, "importe", importe, "clave", clave),
            Basic(acceso));

    public Task<PagoDto> ComprobanteAsync(AccesoMashup acceso, string referencia) =>
        Leer<PagoDto>(acceso, "pagos/" + Cod(referencia));

    public Task<List<PagoDto>> HistorialPagosAsync(AccesoMashup acceso) =>
        Leer<List<PagoDto>>(acceso, "pagos/historial");

    public Task<List<ComercioDto>> ComerciosAsync(AccesoMashup acceso) => Leer<List<ComercioDto>>(acceso, "comercios");

    public Task<List<ComercioDto>> RegistrarComercioAsync(AccesoMashup acceso, SolicitudComercio solicitud) =>
        Llamar<List<ComercioDto>>("POST", "comercios", TraductorApi.Cuerpo(
            "nombre", solicitud.Nombre, "ruc", solicitud.Ruc, "direccion", solicitud.Direccion,
            "telefono", solicitud.Telefono, "correo", solicitud.Correo), Basic(acceso));

    public Task<QrDto> GenerarQrAsync(AccesoMashup acceso, string idComercio) =>
        Llamar<QrDto>("POST", "comercios/" + Cod(idComercio) + "/qr", null, Basic(acceso));

    public Task<QrDto> QrAsync(AccesoMashup acceso, string idQr) => Leer<QrDto>(acceso, "comercios/qr/" + Cod(idQr));

    public Task<List<AgenciaDto>> AgenciasAsync(AccesoMashup acceso) =>
        Leer<List<AgenciaDto>>(acceso, "consultas/agencias");

    private static string Cod(string texto) => TraductorApi.Codificar(texto);

    private static string Cuenta(string idCuenta) => "cuentas/" + Cod(idCuenta);

    private Task<OperacionDto> Operar(AccesoMashup acceso, string ruta, string valor) =>
        Llamar<OperacionDto>("POST", ruta, TraductorApi.Cuerpo("valor", valor), Basic(acceso));

    private Task<T> Leer<T>(AccesoMashup acceso, string ruta) where T : class =>
        Llamar<T>("GET", ruta, null, Basic(acceso));

    private static string Basic(AccesoMashup acceso) => TraductorApi.AutorizacionBasic(acceso.Usuario, acceso.Clave);

    private async Task<T> Llamar<T>(string metodo, string ruta, string? cuerpo, string? autorizacion) where T : class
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
