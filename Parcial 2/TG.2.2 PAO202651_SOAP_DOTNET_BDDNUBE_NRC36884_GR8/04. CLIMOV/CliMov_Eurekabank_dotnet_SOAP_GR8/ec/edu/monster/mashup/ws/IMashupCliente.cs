using ec.edu.monster.mashup.modelo;

namespace ec.edu.monster.mashup.ws;

/// <summary>Operaciones del Mashup. Un error del servidor o de red llega como <c>ExcepcionServicio</c>.</summary>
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
