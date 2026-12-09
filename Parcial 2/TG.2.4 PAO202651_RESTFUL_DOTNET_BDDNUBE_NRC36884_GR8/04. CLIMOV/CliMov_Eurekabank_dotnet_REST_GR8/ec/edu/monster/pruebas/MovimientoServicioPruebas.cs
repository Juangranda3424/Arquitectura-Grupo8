using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.modelo;
using ec.edu.monster.servicios;
using ec.edu.monster.api;
using Moq;
using Xunit;
using static ec.edu.monster.pruebas.RespuestasFalsas;

namespace ec.edu.monster.pruebas;

public class MovimientoServicioPruebas
{
    private readonly Mock<IReporteCliente> _cliente = new();
    private readonly Sesion _sesion = new();
    private readonly MovimientoServicio _servicio;
    private RespuestaMovimientosDto _respuesta = Ok(new RespuestaMovimientosDto());

    public MovimientoServicioPruebas()
    {
        _sesion.Iniciar("cromero", "chicho", "0001", "Carlos Alberto", "Romero", "Castillo");
        _servicio = new MovimientoServicio(_cliente.Object, _sesion);
        _cliente.Setup(c => c.ObtenerMovimientosAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ReturnsAsync(() => _respuesta);
    }

    [Fact]
    public async Task ConsultarEnviaLaCuentaYLasCredencialesDeLaSesion()
    {
        await _servicio.ConsultarAsync("00200001");

        _cliente.Verify(c => c.ObtenerMovimientosAsync("00200001", "cromero", "chicho"), Times.Once);
        _cliente.VerifyNoOtherCalls();
    }

    [Fact]
    public async Task ConsultarRecortaLosEspaciosDeLaCuenta()
    {
        await _servicio.ConsultarAsync("  00200001 ");

        _cliente.Verify(c => c.ObtenerMovimientosAsync("00200001", "cromero", "chicho"), Times.Once);
    }

    [Fact]
    public async Task LosMovimientosLlegaranEnElOrdenDelServidorSinReordenarlos()
    {
        _respuesta.Movimientos.Add(Movimiento("16", "2026-10-26", "Transferencia salida", "SALIDA", "200.00", "00200002"));
        _respuesta.Movimientos.Add(Movimiento("15", "2022-03-15", "Deposito", "INGRESO", "1000.00", null));

        RespuestaMovimientosDto respuesta = await _servicio.ConsultarAsync("00200001");

        Assert.Equal(2, respuesta.Movimientos.Count);
        Assert.Equal("16", respuesta.Movimientos[0].NumeroMovimiento);
        Assert.Equal("00200002", respuesta.Movimientos[0].CuentaReferencia);
        Assert.Equal("15", respuesta.Movimientos[1].NumeroMovimiento);
        Assert.Null(respuesta.Movimientos[1].CuentaReferencia);
    }

    [Fact]
    public async Task UnaCuentaSinMovimientosDevuelveUnaListaVaciaYNoUnError()
    {
        RespuestaMovimientosDto respuesta = await _servicio.ConsultarAsync("00200001");

        Assert.True(respuesta.EsOk);
        Assert.Empty(respuesta.Movimientos);
    }

    [Fact]
    public async Task UnaCuentaInexistenteLanzaElMensajeDelServidor()
    {
        _respuesta = Error(new RespuestaMovimientosDto(), "CTA-001", "La cuenta no existe");

        ExcepcionServicio e = await Assert.ThrowsAsync<ExcepcionServicio>(() => _servicio.ConsultarAsync("99999999"));

        Assert.Equal("CTA-001", e.Codigo);
        Assert.Equal("La cuenta no existe", e.Message);
    }

    [Fact]
    public async Task UnaRespuestaNulaEsIlegible()
    {
        _cliente.Setup(c => c.ObtenerMovimientosAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ReturnsAsync((RespuestaMovimientosDto?)null);

        ExcepcionServicio e = await Assert.ThrowsAsync<ExcepcionServicio>(() => _servicio.ConsultarAsync("00200001"));

        Assert.True(e.RespuestaIlegible);
    }

    [Fact]
    public async Task UnFalloDeRedSePropagaComoRed()
    {
        _cliente.Setup(c => c.ObtenerMovimientosAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new ExcepcionServicio(ExcepcionServicio.Red, ExcepcionServicio.MensajeRed));

        ExcepcionServicio e = await Assert.ThrowsAsync<ExcepcionServicio>(() => _servicio.ConsultarAsync("00200001"));

        Assert.True(e.ServidorNoDisponible);
    }

    [Fact]
    public async Task SinSesionNoSeLlamaAlServidor()
    {
        _sesion.Limpiar();

        await Assert.ThrowsAsync<InvalidOperationException>(() => _servicio.ConsultarAsync("00200001"));

        _cliente.VerifyNoOtherCalls();
    }
}
