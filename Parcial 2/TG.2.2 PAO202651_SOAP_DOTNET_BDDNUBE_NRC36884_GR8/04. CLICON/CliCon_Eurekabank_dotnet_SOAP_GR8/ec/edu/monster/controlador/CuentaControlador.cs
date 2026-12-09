using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.servicios;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>Depósito, retiro y transferencia: pide los datos, valida vacíos y presenta el resultado.</summary>
public class CuentaControlador : ControladorBase
{
    private readonly CuentaVista _vista;
    private readonly CuentaServicio _servicio;

    public CuentaControlador(CuentaVista vista, CuentaServicio servicio) : base(vista)
    {
        _vista = vista;
        _servicio = servicio;
    }

    public async Task<Resultado> DepositarAsync()
    {
        _vista.MostrarTitulo(Textos.TituloDeposito);
        string cuenta = _vista.PedirCodigoCuenta();
        if (Vacio(cuenta))
        {
            return CampoObligatorio(Textos.CodigoCuenta);
        }
        string importe = _vista.PedirImporte();
        if (Vacio(importe))
        {
            return CampoObligatorio(Textos.Importe);
        }

        _vista.Mostrar(Textos.Procesando);
        try
        {
            RespuestaDepositoDto r = await _servicio.DepositarAsync(cuenta, importe);
            return Exito(Textos.ExitoDeposito, LineasDeOperacion(r.CodigoCuenta, r.Importe, r.SaldoAnterior,
                r.SaldoNuevo, r.NumeroMovimiento));
        }
        catch (ExcepcionServicio e)
        {
            return Manejar(e);
        }
        catch (Exception e) when (EsInesperado(e))
        {
            return Inesperado();
        }
    }

    public async Task<Resultado> RetirarAsync()
    {
        _vista.MostrarTitulo(Textos.TituloRetiro);
        string cuenta = _vista.PedirCodigoCuenta();
        if (Vacio(cuenta))
        {
            return CampoObligatorio(Textos.CodigoCuenta);
        }
        string importe = _vista.PedirImporte();
        if (Vacio(importe))
        {
            return CampoObligatorio(Textos.Importe);
        }

        _vista.Mostrar(Textos.Procesando);
        try
        {
            RespuestaRetiroDto r = await _servicio.RetirarAsync(cuenta, importe);
            return Exito(Textos.ExitoRetiro, LineasDeOperacion(r.CodigoCuenta, r.Importe, r.SaldoAnterior,
                r.SaldoNuevo, r.NumeroMovimiento));
        }
        catch (ExcepcionServicio e)
        {
            return Manejar(e);
        }
        catch (Exception e) when (EsInesperado(e))
        {
            return Inesperado();
        }
    }

    public async Task<Resultado> TransferirAsync()
    {
        _vista.MostrarTitulo(Textos.TituloTransferencia);
        string origen = _vista.PedirCuentaOrigen();
        if (Vacio(origen))
        {
            return CampoObligatorio(Textos.CuentaOrigen);
        }
        string destino = _vista.PedirCuentaDestino();
        if (Vacio(destino))
        {
            return CampoObligatorio(Textos.CuentaDestino);
        }
        string importe = _vista.PedirImporte();
        if (Vacio(importe))
        {
            return CampoObligatorio(Textos.Importe);
        }

        _vista.Mostrar(Textos.Procesando);
        try
        {
            RespuestaTransferenciaDto r = await _servicio.TransferirAsync(origen, destino, importe);
            return Exito(Textos.ExitoTransferencia,
            [
                Textos.Importe + ": " + Textos.Moneda(r.Importe),
                "",
                Textos.CuentaOrigen + ": " + r.CuentaOrigen,
                "  " + Textos.SaldoAnterior + ": " + Textos.Moneda(r.SaldoAnteriorOrigen),
                "  " + Textos.SaldoNuevo + ": " + Textos.Moneda(r.SaldoNuevoOrigen),
                "  " + Textos.NumeroMovimiento + ": " + r.NumeroMovimientoOrigen,
                "",
                Textos.CuentaDestino + ": " + r.CuentaDestino,
                "  " + Textos.SaldoAnterior + ": " + Textos.Moneda(r.SaldoAnteriorDestino),
                "  " + Textos.SaldoNuevo + ": " + Textos.Moneda(r.SaldoNuevoDestino),
                "  " + Textos.NumeroMovimiento + ": " + r.NumeroMovimientoDestino
            ]);
        }
        catch (ExcepcionServicio e)
        {
            return Manejar(e);
        }
        catch (Exception e) when (EsInesperado(e))
        {
            return Inesperado();
        }
    }

    /// <summary>Las líneas de resultado de un depósito o un retiro (mismo formato).</summary>
    private static List<string> LineasDeOperacion(string? cuenta, string? importe, string? saldoAnterior,
        string? saldoNuevo, string? numeroMovimiento) =>
    [
        Textos.Cuenta + ": " + cuenta,
        Textos.Importe + ": " + Textos.Moneda(importe),
        Textos.SaldoAnterior + ": " + Textos.Moneda(saldoAnterior),
        Textos.SaldoNuevo + ": " + Textos.Moneda(saldoNuevo),
        Textos.NumeroMovimiento + ": " + numeroMovimiento
    ];

    private Resultado Exito(string mensaje, List<string> lineas)
    {
        _vista.MostrarResultado(mensaje, lineas);
        _vista.Pausar();
        return Resultado.OperacionTerminada;
    }
}
