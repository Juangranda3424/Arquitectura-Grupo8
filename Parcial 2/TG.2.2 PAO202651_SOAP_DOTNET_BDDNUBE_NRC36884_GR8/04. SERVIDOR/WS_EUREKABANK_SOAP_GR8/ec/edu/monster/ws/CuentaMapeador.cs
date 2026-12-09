using ec.edu.monster.dto;
using ec.edu.monster.ws.contrato;

namespace ec.edu.monster.ws;

/// <summary>
/// Convierte los Resultado de depósito, retiro y transferencia en tipos de contrato.
/// </summary>
public static class CuentaMapeador
{
    public static RespuestaDeposito ARespuestaDeposito(Resultado<OperacionCuentaRespuesta> resultado)
    {
        var respuesta = new RespuestaDeposito();
        respuesta.AplicarEnvoltura(resultado.Estado.ToString(), resultado.Codigo, resultado.Mensaje);
        OperacionCuentaRespuesta? datos = resultado.Datos;
        if (datos is not null)
        {
            respuesta.CargarDatos(datos.CodigoCuenta, ConversorTexto.Decimal(datos.Importe)!,
                ConversorTexto.Decimal(datos.SaldoAnterior)!, ConversorTexto.Decimal(datos.SaldoNuevo)!,
                ConversorTexto.Entero(datos.NumeroMovimiento));
        }
        return respuesta;
    }

    public static RespuestaRetiro ARespuestaRetiro(Resultado<OperacionCuentaRespuesta> resultado)
    {
        var respuesta = new RespuestaRetiro();
        respuesta.AplicarEnvoltura(resultado.Estado.ToString(), resultado.Codigo, resultado.Mensaje);
        OperacionCuentaRespuesta? datos = resultado.Datos;
        if (datos is not null)
        {
            respuesta.CargarDatos(datos.CodigoCuenta, ConversorTexto.Decimal(datos.Importe)!,
                ConversorTexto.Decimal(datos.SaldoAnterior)!, ConversorTexto.Decimal(datos.SaldoNuevo)!,
                ConversorTexto.Entero(datos.NumeroMovimiento));
        }
        return respuesta;
    }

    public static RespuestaTransferencia ARespuestaTransferencia(Resultado<TransferenciaRespuesta> resultado)
    {
        var respuesta = new RespuestaTransferencia();
        respuesta.AplicarEnvoltura(resultado.Estado.ToString(), resultado.Codigo, resultado.Mensaje);
        TransferenciaRespuesta? datos = resultado.Datos;
        if (datos is not null)
        {
            respuesta.CargarDatos(datos.CuentaOrigen, datos.CuentaDestino,
                ConversorTexto.Decimal(datos.Importe)!,
                ConversorTexto.Decimal(datos.SaldoAnteriorOrigen)!,
                ConversorTexto.Decimal(datos.SaldoNuevoOrigen)!,
                ConversorTexto.Decimal(datos.SaldoAnteriorDestino)!,
                ConversorTexto.Decimal(datos.SaldoNuevoDestino)!,
                ConversorTexto.Entero(datos.NumeroMovimientoOrigen),
                ConversorTexto.Entero(datos.NumeroMovimientoDestino));
        }
        return respuesta;
    }
}
