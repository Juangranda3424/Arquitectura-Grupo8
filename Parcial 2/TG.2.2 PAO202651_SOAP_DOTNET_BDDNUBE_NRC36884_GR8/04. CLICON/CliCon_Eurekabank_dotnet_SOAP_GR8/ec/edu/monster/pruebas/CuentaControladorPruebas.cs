using ec.edu.monster.controlador;
using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.servicios;
using ec.edu.monster.vista;
using Moq;
using Xunit;
using static ec.edu.monster.pruebas.RespuestasFalsas;

namespace ec.edu.monster.pruebas;

public class CuentaControladorPruebas
{
    private readonly Mock<CuentaVista> _vista = new();
    private readonly Mock<CuentaServicio> _servicio = new(null!, null!);
    private readonly CuentaControlador _controlador;
    private IReadOnlyList<string>? _lineas;
    private string? _mensajeExito;

    public CuentaControladorPruebas()
    {
        _controlador = new CuentaControlador(_vista.Object, _servicio.Object);
        _vista.Setup(v => v.PedirCodigoCuenta()).Returns("00100001");
        _vista.Setup(v => v.PedirCuentaOrigen()).Returns("00200001");
        _vista.Setup(v => v.PedirCuentaDestino()).Returns("00200002");
        _vista.Setup(v => v.PedirImporte()).Returns("200.00");
        _vista.Setup(v => v.MostrarResultado(It.IsAny<string>(), It.IsAny<IReadOnlyList<string>>()))
            .Callback<string, IReadOnlyList<string>>((mensaje, lineas) => { _mensajeExito = mensaje; _lineas = lineas; });
        _servicio.Setup(s => s.DepositarAsync(It.IsAny<string>(), It.IsAny<string>())).ReturnsAsync(DepositoOk());
        _servicio.Setup(s => s.RetirarAsync(It.IsAny<string>(), It.IsAny<string>())).ReturnsAsync(RetiroOk());
        _servicio.Setup(s => s.TransferirAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ReturnsAsync(TransferenciaOk());
    }

    // ------------------------------------------------------------------ éxito

    [Fact]
    public async Task ElDepositoExitosoMuestraLasLineasDelResultadoConImportesFormateadosYPausa()
    {
        Resultado resultado = await _controlador.DepositarAsync();

        Assert.Equal(Resultado.OperacionTerminada, resultado);
        Assert.Equal("Depósito realizado correctamente", _mensajeExito);
        Assert.Equal(new[]
        {
            "Cuenta: 00100001",
            "Importe: $100.50",
            "Saldo anterior: $6,900.00",
            "Saldo nuevo: $7,000.50",
            "N.º de movimiento: 8"
        }, _lineas);
        _vista.Verify(v => v.MostrarTitulo("Depósito"), Times.Once);
        _vista.Verify(v => v.Mostrar("Procesando…"), Times.Once);
        _vista.Verify(v => v.Pausar(), Times.Once);
        _servicio.Verify(s => s.DepositarAsync("00100001", "200.00"), Times.Once);
    }

    [Fact]
    public async Task ElRetiroExitosoMuestraSuMensajeYLasMismasLineas()
    {
        Resultado resultado = await _controlador.RetirarAsync();

        Assert.Equal(Resultado.OperacionTerminada, resultado);
        Assert.Equal("Retiro realizado correctamente", _mensajeExito);
        Assert.Equal("Saldo nuevo: $6,950.00", _lineas![3]);
        _vista.Verify(v => v.MostrarTitulo("Retiro"), Times.Once);
        _vista.Verify(v => v.Pausar(), Times.Once);
    }

    [Fact]
    public async Task LaTransferenciaExitosaMuestraElImporteUnaVezYLosBloquesDeCadaCuentaYPausa()
    {
        Resultado resultado = await _controlador.TransferirAsync();

        Assert.Equal(Resultado.OperacionTerminada, resultado);
        Assert.Equal("Transferencia realizada correctamente", _mensajeExito);
        Assert.Equal(new[]
        {
            "Importe: $200.00",
            "",
            "Cuenta de origen: 00200001",
            "  Saldo anterior: $7,000.00",
            "  Saldo nuevo: $6,800.00",
            "  N.º de movimiento: 16",
            "",
            "Cuenta de destino: 00200002",
            "  Saldo anterior: $6,800.00",
            "  Saldo nuevo: $7,000.00",
            "  N.º de movimiento: 4"
        }, _lineas);
        Assert.Equal(1, _lineas!.Count(l => l.StartsWith("Importe")));
        _vista.Verify(v => v.Pausar(), Times.Once);
        _servicio.Verify(s => s.TransferirAsync("00200001", "00200002", "200.00"), Times.Once);
    }

    // ------------------------------------------------------------------ campos obligatorios (en orden, el primero vacío se informa)

    [Fact]
    public async Task ElDepositoSinCuentaInformaElCampoYPausaSinLlamarAlServicio()
    {
        _vista.Setup(v => v.PedirCodigoCuenta()).Returns("  ");

        Resultado resultado = await _controlador.DepositarAsync();

        Assert.Equal(Resultado.OperacionTerminada, resultado);
        _vista.Verify(v => v.MostrarError("El campo código de cuenta es obligatorio"), Times.Once);
        _vista.Verify(v => v.Pausar(), Times.Once);
        _vista.Verify(v => v.PedirImporte(), Times.Never);
        _servicio.VerifyNoOtherCalls();
    }

    [Fact]
    public async Task ElRetiroSinImporteInformaElCampo()
    {
        _vista.Setup(v => v.PedirImporte()).Returns("");

        await _controlador.RetirarAsync();

        _vista.Verify(v => v.MostrarError("El campo importe es obligatorio"), Times.Once);
        _servicio.VerifyNoOtherCalls();
    }

    [Fact]
    public async Task LaTransferenciaPideLosCamposEnOrdenYSeDetieneEnElPrimeroVacio()
    {
        _vista.Setup(v => v.PedirCuentaDestino()).Returns("");

        await _controlador.TransferirAsync();

        _vista.Verify(v => v.MostrarError("El campo cuenta de destino es obligatorio"), Times.Once);
        _vista.Verify(v => v.PedirImporte(), Times.Never);
        _servicio.VerifyNoOtherCalls();
    }

    [Fact]
    public async Task LaTransferenciaSinCuentaDeOrigenInformaElCampo()
    {
        _vista.Setup(v => v.PedirCuentaOrigen()).Returns("");

        await _controlador.TransferirAsync();

        _vista.Verify(v => v.MostrarError("El campo cuenta de origen es obligatorio"), Times.Once);
        _vista.Verify(v => v.PedirCuentaDestino(), Times.Never);
    }

    // ------------------------------------------------------------------ errores

    [Fact]
    public async Task UnErrorDeNegocioSeMuestraTalCualConPausaYVuelveAlMenu()
    {
        _servicio.Setup(s => s.RetirarAsync("00100001", "200.00"))
            .ThrowsAsync(new ExcepcionServicio("CTA-004", "Saldo insuficiente"));

        Resultado resultado = await _controlador.RetirarAsync();

        Assert.Equal(Resultado.OperacionTerminada, resultado);
        _vista.Verify(v => v.MostrarError("Saldo insuficiente"), Times.Once);
        _vista.Verify(v => v.Pausar(), Times.Once);
        _vista.Verify(v => v.MostrarResultado(It.IsAny<string>(), It.IsAny<IReadOnlyList<string>>()), Times.Never);
    }

    [Fact]
    public async Task UnaSesionNoValidaDuranteElRetiroSeInformaSinMostrarErrorNiPausa()
    {
        _servicio.Setup(s => s.RetirarAsync(It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new ExcepcionServicio("AUTH-001", "Usuario o clave incorrectos"));

        Resultado resultado = await _controlador.RetirarAsync();

        Assert.Equal(Resultado.SesionInvalida, resultado);
        _vista.Verify(v => v.Pausar(), Times.Never);
        _vista.Verify(v => v.MostrarError(It.IsAny<string>()), Times.Never);
    }

    [Fact]
    public async Task UnServidorNoDisponibleSeMuestraConSuMensajeYPausa()
    {
        _servicio.Setup(s => s.DepositarAsync(It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new ExcepcionServicio(ExcepcionServicio.Red, ExcepcionServicio.MensajeRed));

        await _controlador.DepositarAsync();

        _vista.Verify(v => v.MostrarError("Servidor no disponible, intente más tarde"), Times.Once);
        _vista.Verify(v => v.Pausar(), Times.Once);
    }

    [Fact]
    public async Task UnErrorInesperadoSeInformaConElMensajeGenericoYPausa()
    {
        _servicio.Setup(s => s.TransferirAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new InvalidOperationException("detalle interno"));

        Resultado resultado = await _controlador.TransferirAsync();

        Assert.Equal(Resultado.OperacionTerminada, resultado);
        _vista.Verify(v => v.MostrarError(Textos.ErrorInesperado), Times.Once);
        _vista.Verify(v => v.Pausar(), Times.Once);
    }

    [Fact]
    public async Task ElCierreDeLaEntradaEnLaPausaNoSeTrataComoErrorInesperado()
    {
        // La referencia Java mostraba aquí un «[!] Ocurrió un error inesperado» antes de terminar (defecto, no especificación).
        _vista.Setup(v => v.Pausar()).Throws(new EndOfStreamException());

        await Assert.ThrowsAsync<EndOfStreamException>(() => _controlador.DepositarAsync());

        _vista.Verify(v => v.MostrarError(It.IsAny<string>()), Times.Never);
    }
}
