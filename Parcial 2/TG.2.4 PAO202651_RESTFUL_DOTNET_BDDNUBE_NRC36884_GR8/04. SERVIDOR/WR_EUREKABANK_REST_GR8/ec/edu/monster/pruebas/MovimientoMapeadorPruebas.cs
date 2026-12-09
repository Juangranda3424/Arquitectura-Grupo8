using ec.edu.monster.dto;
using ec.edu.monster.api;
using ec.edu.monster.api.contrato;
using Xunit;

namespace ec.edu.monster.pruebas;

public class MovimientoMapeadorPruebas
{
    [Fact]
    public void LaListaConservaElOrdenYConvierteTodoATexto()
    {
        var datos = new List<MovimientoDetalleRespuesta>
        {
            new("00200001", 16, new DateOnly(2026, 10, 26), "Transferencia salida", "SALIDA",
                200m, "Romero Carlos Alberto", "00200002"),
            new("00200001", 15, new DateOnly(2022, 3, 15), "Deposito", "INGRESO",
                1000.5m, "Ramos Angelica", null)
        };

        RespuestaMovimientos respuesta = MovimientoMapeador.ARespuestaMovimientos(Resultado.Exito(datos));

        Assert.Equal("OK", respuesta.Estado);
        Assert.Equal(2, respuesta.Movimientos.Count);
        MovimientoDetalle primero = respuesta.Movimientos[0];
        Assert.Equal("16", primero.NumeroMovimiento);
        Assert.Equal("2026-10-26", primero.Fecha);
        Assert.Equal("200.00", primero.Importe);
        Assert.Equal("SALIDA", primero.Accion);
        Assert.Equal("00200002", primero.CuentaReferencia);
        MovimientoDetalle segundo = respuesta.Movimientos[1];
        Assert.Equal("15", segundo.NumeroMovimiento);
        Assert.Equal("1000.50", segundo.Importe);
    }

    [Fact]
    public void LaCuentaDeReferenciaQuedaSinValorCuandoElMovimientoNoEsUnaTransferencia()
    {
        var datos = new List<MovimientoDetalleRespuesta>
        {
            new("00100001", 8, new DateOnly(2026, 10, 26), "Deposito", "INGRESO", 100m,
                "Romero Carlos Alberto", null)
        };

        RespuestaMovimientos respuesta = MovimientoMapeador.ARespuestaMovimientos(Resultado.Exito(datos));

        Assert.Null(respuesta.Movimientos[0].CuentaReferencia);
    }

    [Fact]
    public void UnErrorDevuelveLaListaVaciaPeroNuncaNula()
    {
        RespuestaMovimientos respuesta = MovimientoMapeador.ARespuestaMovimientos(
            Resultado.Error<List<MovimientoDetalleRespuesta>>("CTA-001", "La cuenta no existe"));

        Assert.Equal("ERROR", respuesta.Estado);
        Assert.Equal("CTA-001", respuesta.Codigo);
        Assert.NotNull(respuesta.Movimientos);
        Assert.Empty(respuesta.Movimientos);
    }

    [Fact]
    public void UnaCuentaSinMovimientosDevuelveExitoConListaVacia()
    {
        RespuestaMovimientos respuesta = MovimientoMapeador.ARespuestaMovimientos(
            Resultado.Exito(new List<MovimientoDetalleRespuesta>()));

        Assert.Equal("OK", respuesta.Estado);
        Assert.Empty(respuesta.Movimientos);
    }
}
