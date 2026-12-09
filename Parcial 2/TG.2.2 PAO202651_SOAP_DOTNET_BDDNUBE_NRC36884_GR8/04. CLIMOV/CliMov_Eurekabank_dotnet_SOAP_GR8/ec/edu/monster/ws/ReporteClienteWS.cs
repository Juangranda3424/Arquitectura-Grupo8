using System.ServiceModel;
using ec.edu.monster.dto;
using ec.edu.monster.ws.generado.reporte;

namespace ec.edu.monster.ws;

/// <summary>
/// Implementación SOAP de <see cref="IReporteCliente"/>: envuelve el proxy que genera dotnet-svcutil, copia la respuesta
/// generada a DTO propios y traduce los fallos de red a <c>RED</c>. Ningún tipo generado sale de aquí.
/// </summary>
public sealed class ReporteClienteWS : IReporteCliente
{
    private readonly Func<ServicioReporteClient> _crearProxy;

    public ReporteClienteWS(Func<ServicioReporteClient> crearProxy)
    {
        _crearProxy = crearProxy;
    }

    /// <summary>Cliente listo para usar: URL completa configurada y tiempos límite.</summary>
    public static IReporteCliente Crear()
    {
        string url = ConfiguracionServicio.UrlReporte();
        return new ReporteClienteWS(() =>
            new ServicioReporteClient(ConfiguracionServicio.CrearBinding(url), new EndpointAddress(url)));
    }

    public Task<RespuestaMovimientosDto?> ObtenerMovimientosAsync(string codigoCuenta, string usuarioEmpleado,
        string claveEmpleado) =>
        TraductorRed.LlamarAsync(_crearProxy, async proxy =>
            Convertir(await proxy.obtenerMovimientosAsync(codigoCuenta, usuarioEmpleado, claveEmpleado)));

    internal static RespuestaMovimientosDto? Convertir(RespuestaMovimientos? r)
    {
        if (r is null)
        {
            return null;
        }
        var dto = new RespuestaMovimientosDto { Estado = r.estado, Codigo = r.codigo, Mensaje = r.mensaje };
        if (r.movimientos is not null)
        {
            foreach (MovimientoDetalle m in r.movimientos)
            {
                dto.Movimientos.Add(new MovimientoDetalleDto
                {
                    CodigoCuenta = m.codigoCuenta,
                    NumeroMovimiento = m.numeroMovimiento,
                    Fecha = m.fecha,
                    TipoMovimiento = m.tipoMovimiento,
                    Accion = m.accion,
                    Importe = m.importe,
                    EmpleadoNombre = m.empleadoNombre,
                    CuentaReferencia = m.cuentaReferencia
                });
            }
        }
        return dto;
    }
}
