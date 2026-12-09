using ec.edu.monster.dto;
using ec.edu.monster.api.contrato;

namespace ec.edu.monster.api;

public static class MovimientoMapeador
{
    public static RespuestaMovimientos ARespuestaMovimientos(Resultado<List<MovimientoDetalleRespuesta>> resultado)
    {
        var respuesta = new RespuestaMovimientos();
        respuesta.AplicarEnvoltura(resultado.Estado.ToString(), resultado.Codigo, resultado.Mensaje);
        if (resultado.Datos is not null)
        {
            foreach (MovimientoDetalleRespuesta m in resultado.Datos)
            {
                respuesta.Movimientos.Add(new MovimientoDetalle(
                    m.CodigoCuenta,
                    ConversorTexto.Entero(m.NumeroMovimiento),
                    ConversorTexto.Fecha(m.Fecha)!,
                    m.TipoMovimiento,
                    m.Accion,
                    ConversorTexto.Decimal(m.Importe)!,
                    m.EmpleadoNombre,
                    m.CuentaReferencia));
            }
        }
        return respuesta;
    }
}
