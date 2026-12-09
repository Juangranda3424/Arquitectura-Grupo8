using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.modelo;
using ec.edu.monster.servicios;
using ec.edu.monster.api;
using Moq;
using Xunit;
using static ec.edu.monster.pruebas.RespuestasFalsas;

namespace ec.edu.monster.pruebas;

public class CuentaServicioPruebas
{
    private readonly Mock<ITransaccionCliente> _cliente = new();
    private readonly Sesion _sesion = new();
    private readonly CuentaServicio _servicio;
    private readonly RespuestaDepositoDto _deposito = DepositoOk();
    private readonly RespuestaRetiroDto _retiro = RetiroOk();
    private readonly RespuestaTransferenciaDto _transferencia = TransferenciaOk();

    public CuentaServicioPruebas()
    {
        _sesion.Iniciar("cromero", "chicho", "0001", "Carlos Alberto", "Romero", "Castillo");
        _servicio = new CuentaServicio(_cliente.Object, _sesion);
        _cliente.Setup(c => c.RealizarDepositoAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ReturnsAsync(_deposito);
        _cliente.Setup(c => c.RealizarRetiroAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ReturnsAsync(_retiro);
        _cliente.Setup(c => c.RealizarTransferenciaAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ReturnsAsync(_transferencia);
    }

    // ------------------------------------------------------------------ depósito

    [Fact]
    public async Task DepositarEnviaLaCuentaElImporteYLasCredencialesDeLaSesion()
    {
        RespuestaDepositoDto respuesta = await _servicio.DepositarAsync("00100001", "100.50");

        Assert.Same(_deposito, respuesta);
        _cliente.Verify(c => c.RealizarDepositoAsync("00100001", "100.50", "cromero", "chicho"), Times.Once);
        _cliente.VerifyNoOtherCalls();
    }

    [Fact]
    public async Task ElImporteConComaSeEnviaConPuntoDecimal()
    {
        await _servicio.DepositarAsync("00100001", "100,50");

        _cliente.Verify(c => c.RealizarDepositoAsync("00100001", "100.50", "cromero", "chicho"), Times.Once);
    }

    [Fact]
    public async Task DepositarRecortaLosEspaciosDeLaCuentaYDelImporte()
    {
        await _servicio.DepositarAsync("  00100001 ", " 100,5  ");

        _cliente.Verify(c => c.RealizarDepositoAsync("00100001", "100.5", "cromero", "chicho"), Times.Once);
    }

    [Fact]
    public async Task UnErrorDeNegocioDelDepositoLanzaElCodigoYElMensajeDelServidor()
    {
        _cliente.Setup(c => c.RealizarDepositoAsync("99999999", "10", "cromero", "chicho")).ReturnsAsync(
            Error(new RespuestaDepositoDto(), "CTA-001", "La cuenta no existe"));

        ExcepcionServicio e = await Assert.ThrowsAsync<ExcepcionServicio>(() => _servicio.DepositarAsync("99999999", "10"));

        Assert.Equal("CTA-001", e.Codigo);
        Assert.Equal("La cuenta no existe", e.Message);
    }

    [Fact]
    public async Task UnErrorDeFormatoDelServidorSeMuestraTalCualSinValidarEnElCliente()
    {
        _cliente.Setup(c => c.RealizarDepositoAsync("00100001", "10.999", "cromero", "chicho")).ReturnsAsync(
            Error(new RespuestaDepositoDto(), "DATA-001", "El campo importe no puede tener más de 2 decimales"));

        ExcepcionServicio e = await Assert.ThrowsAsync<ExcepcionServicio>(() => _servicio.DepositarAsync("00100001", "10.999"));

        Assert.Equal("El campo importe no puede tener más de 2 decimales", e.Message);
        _cliente.Verify(c => c.RealizarDepositoAsync("00100001", "10.999", "cromero", "chicho"), Times.Once);
    }

    // ------------------------------------------------------------------ retiro

    [Fact]
    public async Task RetirarEnviaSoloLaCuentaElImporteYLasCredencialesSinClaveDeCuenta()
    {
        RespuestaRetiroDto respuesta = await _servicio.RetirarAsync("00100001", "50");

        Assert.Same(_retiro, respuesta);
        _cliente.Verify(c => c.RealizarRetiroAsync("00100001", "50", "cromero", "chicho"), Times.Once);
        _cliente.VerifyNoOtherCalls();
    }

    [Fact]
    public async Task UnRetiroConSaldoInsuficienteLanzaElMensajeDelServidor()
    {
        _cliente.Setup(c => c.RealizarRetiroAsync("00100001", "99999999", "cromero", "chicho")).ReturnsAsync(
            Error(new RespuestaRetiroDto(), "CTA-004", "Saldo insuficiente"));

        ExcepcionServicio e = await Assert.ThrowsAsync<ExcepcionServicio>(() => _servicio.RetirarAsync("00100001", "99999999"));

        Assert.Equal("CTA-004", e.Codigo);
        Assert.Equal("Saldo insuficiente", e.Message);
    }

    [Fact]
    public async Task ElImporteDelRetiroConComaSeEnviaConPunto()
    {
        await _servicio.RetirarAsync("00100001", "50,25");

        _cliente.Verify(c => c.RealizarRetiroAsync("00100001", "50.25", "cromero", "chicho"), Times.Once);
    }

    // ------------------------------------------------------------------ transferencia

    [Fact]
    public async Task TransferirEnviaLasDosCuentasEnOrdenElImporteYLasCredenciales()
    {
        RespuestaTransferenciaDto respuesta = await _servicio.TransferirAsync("00200001", "00200002", "200");

        Assert.Same(_transferencia, respuesta);
        _cliente.Verify(c => c.RealizarTransferenciaAsync("00200001", "00200002", "200", "cromero", "chicho"), Times.Once);
        _cliente.VerifyNoOtherCalls();
    }

    [Fact]
    public async Task TransferirDevuelveElResultadoDeAmbasCuentas()
    {
        RespuestaTransferenciaDto respuesta = await _servicio.TransferirAsync("00200001", "00200002", "200");

        Assert.Equal("6800.00", respuesta.SaldoNuevoOrigen);
        Assert.Equal("7000.00", respuesta.SaldoNuevoDestino);
        Assert.Equal("16", respuesta.NumeroMovimientoOrigen);
        Assert.Equal("4", respuesta.NumeroMovimientoDestino);
    }

    [Fact]
    public async Task UnErrorDeLaTransferenciaLanzaElMensajeDelServidor()
    {
        _cliente.Setup(c => c.RealizarTransferenciaAsync("00200001", "00200003", "100", "cromero", "chicho")).ReturnsAsync(
            Error(new RespuestaTransferenciaDto(), "CTA-006", "Las cuentas deben ser de la misma moneda"));

        ExcepcionServicio e = await Assert.ThrowsAsync<ExcepcionServicio>(
            () => _servicio.TransferirAsync("00200001", "00200003", "100"));

        Assert.Equal("CTA-006", e.Codigo);
        Assert.Equal("Las cuentas deben ser de la misma moneda", e.Message);
    }

    [Fact]
    public async Task ElImporteDeLaTransferenciaConComaSeEnviaConPunto()
    {
        await _servicio.TransferirAsync("00200001", "00200002", "200,5");

        _cliente.Verify(c => c.RealizarTransferenciaAsync("00200001", "00200002", "200.5", "cromero", "chicho"), Times.Once);
    }

    // ------------------------------------------------------------------ comunes

    [Fact]
    public async Task UnaRespuestaNulaEsIlegibleEnLasTresOperaciones()
    {
        _cliente.Setup(c => c.RealizarDepositoAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ReturnsAsync((RespuestaDepositoDto?)null);
        _cliente.Setup(c => c.RealizarRetiroAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ReturnsAsync((RespuestaRetiroDto?)null);
        _cliente.Setup(c => c.RealizarTransferenciaAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ReturnsAsync((RespuestaTransferenciaDto?)null);

        Assert.True((await Assert.ThrowsAsync<ExcepcionServicio>(() => _servicio.DepositarAsync("00100001", "1"))).RespuestaIlegible);
        Assert.True((await Assert.ThrowsAsync<ExcepcionServicio>(() => _servicio.RetirarAsync("00100001", "1"))).RespuestaIlegible);
        Assert.True((await Assert.ThrowsAsync<ExcepcionServicio>(() => _servicio.TransferirAsync("00200001", "00200002", "1"))).RespuestaIlegible);
    }

    [Fact]
    public async Task UnFalloDeRedSePropagaComoRed()
    {
        _cliente.Setup(c => c.RealizarDepositoAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new ExcepcionServicio(ExcepcionServicio.Red, ExcepcionServicio.MensajeRed));

        ExcepcionServicio e = await Assert.ThrowsAsync<ExcepcionServicio>(() => _servicio.DepositarAsync("00100001", "1"));

        Assert.True(e.ServidorNoDisponible);
        Assert.Equal(ExcepcionServicio.MensajeRed, e.Message);
    }

    [Fact]
    public async Task SinSesionNoSeLlamaAlServidorEnNingunaOperacion()
    {
        _sesion.Limpiar();

        await Assert.ThrowsAsync<InvalidOperationException>(() => _servicio.DepositarAsync("00100001", "1"));
        await Assert.ThrowsAsync<InvalidOperationException>(() => _servicio.RetirarAsync("00100001", "1"));
        await Assert.ThrowsAsync<InvalidOperationException>(() => _servicio.TransferirAsync("00200001", "00200002", "1"));

        _cliente.VerifyNoOtherCalls();
    }

    [Fact]
    public async Task LasCredencialesSeTomanDeLaSesionEnCadaLlamada()
    {
        await _servicio.DepositarAsync("00100001", "1");
        _sesion.Iniciar("lcastro", "flaca", "0002", "Lidia", "Castro", "Vargas");
        await _servicio.DepositarAsync("00100001", "2");

        _cliente.Verify(c => c.RealizarDepositoAsync("00100001", "1", "cromero", "chicho"), Times.Once);
        _cliente.Verify(c => c.RealizarDepositoAsync("00100001", "2", "lcastro", "flaca"), Times.Once);
        _cliente.VerifyNoOtherCalls();
    }
}
