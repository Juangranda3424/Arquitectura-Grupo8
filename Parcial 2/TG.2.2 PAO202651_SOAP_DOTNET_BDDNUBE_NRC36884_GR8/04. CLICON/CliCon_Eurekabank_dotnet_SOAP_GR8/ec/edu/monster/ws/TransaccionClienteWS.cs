using System.ServiceModel;
using ec.edu.monster.dto;
using ec.edu.monster.ws.generado.transaccion;

namespace ec.edu.monster.ws;

/// <summary>
/// Implementación SOAP de <see cref="ITransaccionCliente"/>: envuelve el proxy que genera dotnet-svcutil, copia cada
/// respuesta generada a un DTO propio y traduce los fallos de red a <c>RED</c>. Ningún tipo generado sale de aquí.
/// </summary>
public sealed class TransaccionClienteWS : ITransaccionCliente
{
    private readonly Func<ServicioTransaccionClient> _crearProxy;

    public TransaccionClienteWS(Func<ServicioTransaccionClient> crearProxy)
    {
        _crearProxy = crearProxy;
    }

    /// <summary>Cliente listo para usar: URL completa configurada y tiempos límite.</summary>
    public static ITransaccionCliente Crear()
    {
        string url = ConfiguracionServicio.UrlTransaccion();
        return new TransaccionClienteWS(() =>
            new ServicioTransaccionClient(ConfiguracionServicio.CrearBinding(url), new EndpointAddress(url)));
    }

    public Task<RespuestaDepositoDto?> RealizarDepositoAsync(string codigoCuenta, string importe,
        string usuarioEmpleado, string claveEmpleado) =>
        TraductorRed.LlamarAsync(_crearProxy, async proxy =>
            Convertir(await proxy.realizarDepositoAsync(codigoCuenta, importe, usuarioEmpleado, claveEmpleado)));

    public Task<RespuestaRetiroDto?> RealizarRetiroAsync(string codigoCuenta, string importe,
        string usuarioEmpleado, string claveEmpleado) =>
        TraductorRed.LlamarAsync(_crearProxy, async proxy =>
            Convertir(await proxy.realizarRetiroAsync(codigoCuenta, importe, usuarioEmpleado, claveEmpleado)));

    public Task<RespuestaTransferenciaDto?> RealizarTransferenciaAsync(string cuentaOrigen, string cuentaDestino,
        string importe, string usuarioEmpleado, string claveEmpleado) =>
        TraductorRed.LlamarAsync(_crearProxy, async proxy =>
            Convertir(await proxy.realizarTransferenciaAsync(cuentaOrigen, cuentaDestino, importe,
                usuarioEmpleado, claveEmpleado)));

    internal static RespuestaDepositoDto? Convertir(RespuestaDeposito? r)
    {
        if (r is null)
        {
            return null;
        }
        return new RespuestaDepositoDto
        {
            Estado = r.estado,
            Codigo = r.codigo,
            Mensaje = r.mensaje,
            CodigoCuenta = r.codigoCuenta,
            Importe = r.importe,
            SaldoAnterior = r.saldoAnterior,
            SaldoNuevo = r.saldoNuevo,
            NumeroMovimiento = r.numeroMovimiento
        };
    }

    internal static RespuestaRetiroDto? Convertir(RespuestaRetiro? r)
    {
        if (r is null)
        {
            return null;
        }
        return new RespuestaRetiroDto
        {
            Estado = r.estado,
            Codigo = r.codigo,
            Mensaje = r.mensaje,
            CodigoCuenta = r.codigoCuenta,
            Importe = r.importe,
            SaldoAnterior = r.saldoAnterior,
            SaldoNuevo = r.saldoNuevo,
            NumeroMovimiento = r.numeroMovimiento
        };
    }

    internal static RespuestaTransferenciaDto? Convertir(RespuestaTransferencia? r)
    {
        if (r is null)
        {
            return null;
        }
        return new RespuestaTransferenciaDto
        {
            Estado = r.estado,
            Codigo = r.codigo,
            Mensaje = r.mensaje,
            CuentaOrigen = r.cuentaOrigen,
            CuentaDestino = r.cuentaDestino,
            Importe = r.importe,
            SaldoAnteriorOrigen = r.saldoAnteriorOrigen,
            SaldoNuevoOrigen = r.saldoNuevoOrigen,
            SaldoAnteriorDestino = r.saldoAnteriorDestino,
            SaldoNuevoDestino = r.saldoNuevoDestino,
            NumeroMovimientoOrigen = r.numeroMovimientoOrigen,
            NumeroMovimientoDestino = r.numeroMovimientoDestino
        };
    }
}
