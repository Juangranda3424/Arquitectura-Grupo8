using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.modelo;

namespace ec.edu.monster.mashup.ws;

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
