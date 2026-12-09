using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.ws;
using ec.edu.monster.mashup.modelo;

namespace ec.edu.monster.mashup.servicios;

/// <summary>Casos de uso del Mashup: llama al servicio con las credenciales de la sesión.</summary>
public class MashupServicio(IMashupCliente cliente, SesionMashup sesion)
{
    public SesionMashup Sesion => sesion;

    public async Task<UsuarioMashup> IniciarSesionAsync(string usuario, string clave)
    {
        UsuarioMashup datos = await cliente.LoginAsync(usuario, clave);
        sesion.Iniciar(usuario, clave, datos);
        return datos;
    }

    public void CerrarSesion() => sesion.Limpiar();

    public Task<PerfilCliente> PerfilAsync() => ConSesion(() => cliente.PerfilAsync(sesion.NombreUsuario, sesion.Clave));

    public Task<List<CuentaDto>> CuentasAsync() => ConSesion(() => cliente.CuentasAsync(Usuario, Clave));

    public Task<List<MovimientoDto>> MovimientosAsync(string idCuenta) =>
        ConSesion(() => cliente.MovimientosAsync(Usuario, Clave, idCuenta));

    public Task<OperacionDto> OperarAsync(string idCuenta, bool deposito, string valor) =>
        ConSesion(() => cliente.OperarAsync(Usuario, Clave, idCuenta, deposito, valor.Trim()));

    public Task<ConversionDto> ConvertirCuentaAsync(string idCuenta, string destino) =>
        ConSesion(() => cliente.ConvertirCuentaAsync(Usuario, Clave, idCuenta, destino));

    public Task<ConversionDto> ConvertirImporteAsync(string importe, string origen, string destino) =>
        ConSesion(() => cliente.ConvertirImporteAsync(Usuario, Clave, importe.Trim(), origen, destino));

    public Task<DatosComercioDto> IdentificarComercioAsync(string token) =>
        ConSesion(() => cliente.IdentificarComercioAsync(Usuario, Clave, token));

    public Task<ReferenciaDto> PagarAsync(string idCuenta, string token, string importe, string solicitud) =>
        ConSesion(() => cliente.PagarAsync(Usuario, Clave, idCuenta, token, importe.Trim(), solicitud));

    public Task<PagoDto> ComprobanteAsync(string referencia) =>
        ConSesion(() => cliente.ComprobanteAsync(Usuario, Clave, referencia));

    public Task<List<PagoDto>> HistorialPagosAsync() => ConSesion(() => cliente.HistorialPagosAsync(Usuario, Clave));

    public Task<List<ComercioDto>> ComerciosAsync() => ConSesion(() => cliente.ComerciosAsync(Usuario, Clave));

    public Task<List<ComercioDto>> RegistrarComercioAsync(SolicitudComercio solicitud) =>
        ConSesion(() => cliente.RegistrarComercioAsync(Usuario, Clave, solicitud));

    public Task<QrDto> GenerarQrAsync(string idComercio) =>
        ConSesion(() => cliente.GenerarQrAsync(Usuario, Clave, idComercio));

    public Task<QrDto> QrAsync(string idQr) => ConSesion(() => cliente.QrAsync(Usuario, Clave, idQr));

    public Task<List<AgenciaDto>> AgenciasAsync() => ConSesion(() => cliente.AgenciasAsync(Usuario, Clave));

    private string Usuario => sesion.NombreUsuario;

    private string Clave => sesion.Clave;

    private Task<T> ConSesion<T>(Func<Task<T>> llamada) => sesion.EstaActiva
        ? llamada()
        : Task.FromException<T>(new ExcepcionServicio("AUTH-001", "La sesión no es válida"));
}
