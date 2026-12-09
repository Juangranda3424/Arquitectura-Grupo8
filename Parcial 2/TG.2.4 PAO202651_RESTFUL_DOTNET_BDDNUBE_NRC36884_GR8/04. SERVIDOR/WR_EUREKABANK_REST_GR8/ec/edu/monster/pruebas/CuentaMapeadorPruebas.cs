using ec.edu.monster.dto;
using ec.edu.monster.api;
using ec.edu.monster.api.contrato;
using Xunit;

namespace ec.edu.monster.pruebas;

public class CuentaMapeadorPruebas
{
    private static readonly OperacionCuentaRespuesta Operacion = new(
        "00100001", 100m, 6900.00m, 7000.00m, 8);

    [Fact]
    public void UnDepositoExitosoSeEscribeComoTextoConDosDecimales()
    {
        RespuestaDeposito respuesta = CuentaMapeador.ARespuestaDeposito(Resultado.Exito(Operacion));

        Assert.Equal("OK", respuesta.Estado);
        Assert.Equal("200", respuesta.Codigo);
        Assert.Equal("00100001", respuesta.CodigoCuenta);
        Assert.Equal("100.00", respuesta.Importe);
        Assert.Equal("6900.00", respuesta.SaldoAnterior);
        Assert.Equal("7000.00", respuesta.SaldoNuevo);
        Assert.Equal("8", respuesta.NumeroMovimiento);
    }

    [Fact]
    public void UnRetiroExitosoSeEscribeComoTextoConDosDecimales()
    {
        RespuestaRetiro respuesta = CuentaMapeador.ARespuestaRetiro(Resultado.Exito(Operacion));

        Assert.Equal("OK", respuesta.Estado);
        Assert.Equal("100.00", respuesta.Importe);
        Assert.Equal("7000.00", respuesta.SaldoNuevo);
        Assert.Equal("8", respuesta.NumeroMovimiento);
    }

    [Fact]
    public void UnErrorDeDepositoCopiaSoloLaEnvoltura()
    {
        RespuestaDeposito respuesta = CuentaMapeador.ARespuestaDeposito(
            Resultado.Error<OperacionCuentaRespuesta>("CTA-001", "La cuenta no existe"));

        Assert.Equal("ERROR", respuesta.Estado);
        Assert.Equal("CTA-001", respuesta.Codigo);
        Assert.Equal("La cuenta no existe", respuesta.Mensaje);
        Assert.Null(respuesta.SaldoNuevo);
        Assert.Null(respuesta.NumeroMovimiento);
    }

    [Fact]
    public void UnaTransferenciaExitosaIncluyeLosSaldosDeAmbasCuentas()
    {
        var datos = new TransferenciaRespuesta("00200001", "00200002", 200m,
            7000.00m, 6800.00m, 6800.00m, 7000.00m, 16, 4);

        RespuestaTransferencia respuesta = CuentaMapeador.ARespuestaTransferencia(Resultado.Exito(datos));

        Assert.Equal("OK", respuesta.Estado);
        Assert.Equal("00200001", respuesta.CuentaOrigen);
        Assert.Equal("00200002", respuesta.CuentaDestino);
        Assert.Equal("200.00", respuesta.Importe);
        Assert.Equal("7000.00", respuesta.SaldoAnteriorOrigen);
        Assert.Equal("6800.00", respuesta.SaldoNuevoOrigen);
        Assert.Equal("6800.00", respuesta.SaldoAnteriorDestino);
        Assert.Equal("7000.00", respuesta.SaldoNuevoDestino);
        Assert.Equal("16", respuesta.NumeroMovimientoOrigen);
        Assert.Equal("4", respuesta.NumeroMovimientoDestino);
    }

    [Fact]
    public void UnErrorDeTransferenciaCopiaSoloLaEnvoltura()
    {
        RespuestaTransferencia respuesta = CuentaMapeador.ARespuestaTransferencia(
            Resultado.Error<TransferenciaRespuesta>("CTA-004", "Saldo insuficiente"));

        Assert.Equal("ERROR", respuesta.Estado);
        Assert.Equal("CTA-004", respuesta.Codigo);
        Assert.Null(respuesta.SaldoNuevoOrigen);
        Assert.Null(respuesta.CuentaDestino);
    }
}
