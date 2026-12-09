using ec.edu.monster.controlador;
using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.servicios;
using ec.edu.monster.vista;
using Moq;
using Xunit;
using static ec.edu.monster.pruebas.RespuestasFalsas;

namespace ec.edu.monster.pruebas;

public class MovimientoControladorPruebas
{
    private readonly Mock<MovimientoVista> _vista = new();
    private readonly Mock<MovimientoServicio> _servicio = new(null!, null!);
    private readonly MovimientoControlador _controlador;
    private readonly RespuestaMovimientosDto _respuesta = Ok(new RespuestaMovimientosDto());
    private string? _encabezado;
    private string? _cantidad;
    private string[]? _columnas;
    private IReadOnlyList<string[]>? _filas;
    private int _columnaDerecha;

    public MovimientoControladorPruebas()
    {
        _controlador = new MovimientoControlador(_vista.Object, _servicio.Object);
        _vista.Setup(v => v.PedirCodigoCuenta()).Returns("00200001");
        _vista.Setup(v => v.MostrarMovimientos(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string[]>(),
                It.IsAny<IReadOnlyList<string[]>>(), It.IsAny<int>()))
            .Callback<string, string, string[], IReadOnlyList<string[]>, int>((encabezado, cantidad, columnas, filas, derecha) =>
            {
                _encabezado = encabezado;
                _cantidad = cantidad;
                _columnas = columnas;
                _filas = filas;
                _columnaDerecha = derecha;
            });
        _servicio.Setup(s => s.ConsultarAsync(It.IsAny<string>())).ReturnsAsync(() => _respuesta);
    }

    [Fact]
    public async Task UnaCuentaSinMovimientosMuestraElMensajeYNoDibujaLaTabla()
    {
        Resultado resultado = await _controlador.ConsultarAsync();

        Assert.Equal(Resultado.OperacionTerminada, resultado);
        _vista.Verify(v => v.Mostrar("La cuenta no tiene movimientos."), Times.Once);
        Assert.Null(_filas);
        _vista.Verify(v => v.Pausar(), Times.Once);
    }

    [Fact]
    public async Task LosMovimientosSeMuestranConFechaYAccionLegiblesRespetandoElOrdenRecibido()
    {
        _respuesta.Movimientos.Add(MovimientoConFecha("16", "2022-03-15", "SALIDA", "00200002"));
        _respuesta.Movimientos.Add(MovimientoConFecha("15", "2022-03-03", "INGRESO", null));

        await _controlador.ConsultarAsync();

        Assert.Equal("Movimientos de la cuenta 00200001", _encabezado);
        Assert.Equal("2 movimiento(s)", _cantidad);
        Assert.Equal("Cuenta de referencia", _columnas![^1]);
        Assert.Equal(4, _columnaDerecha);
        Assert.Equal(new[] { "16", "15/03/2022", "Transferencia", "Salida", "$200.00", "Romero Carlos Alberto", "00200002" }, _filas![0]);
        Assert.Equal(new[] { "15", "03/03/2022", "Transferencia", "Ingreso", "$200.00", "Romero Carlos Alberto", "" }, _filas[1]);
        _vista.Verify(v => v.Mostrar("Consultando…"), Times.Once);
        _vista.Verify(v => v.Pausar(), Times.Once);
    }

    [Fact]
    public async Task SiNingunMovimientoTieneCuentaDeReferenciaLaColumnaNoSeMuestra()
    {
        _respuesta.Movimientos.Add(MovimientoConFecha("8", "2026-10-26", "INGRESO", null));

        await _controlador.ConsultarAsync();

        Assert.Equal(new[] { "N.º", "Fecha", "Tipo", "Acción", "Importe", "Empleado" }, _columnas);
        Assert.Equal(6, _filas![0].Length);
    }

    [Fact]
    public async Task SinCuentaInformaElCampoYPausaSinLlamarAlServicio()
    {
        _vista.Setup(v => v.PedirCodigoCuenta()).Returns("");

        Resultado resultado = await _controlador.ConsultarAsync();

        Assert.Equal(Resultado.OperacionTerminada, resultado);
        _vista.Verify(v => v.MostrarError("El campo código de cuenta es obligatorio"), Times.Once);
        _vista.Verify(v => v.Pausar(), Times.Once);
        _servicio.VerifyNoOtherCalls();
    }

    [Fact]
    public async Task UnaCuentaInexistenteSeMuestraConElMensajeDelServidorYPausa()
    {
        _servicio.Setup(s => s.ConsultarAsync("00200001")).ThrowsAsync(new ExcepcionServicio("CTA-001", "La cuenta no existe"));

        Resultado resultado = await _controlador.ConsultarAsync();

        Assert.Equal(Resultado.OperacionTerminada, resultado);
        _vista.Verify(v => v.MostrarError("La cuenta no existe"), Times.Once);
        _vista.Verify(v => v.Pausar(), Times.Once);
        Assert.Null(_filas);
    }

    [Fact]
    public async Task UnaSesionNoValidaSeInformaSinMostrarErrorNiPausa()
    {
        _servicio.Setup(s => s.ConsultarAsync(It.IsAny<string>())).ThrowsAsync(new ExcepcionServicio("AUTH-001", "x"));

        Resultado resultado = await _controlador.ConsultarAsync();

        Assert.Equal(Resultado.SesionInvalida, resultado);
        _vista.Verify(v => v.MostrarError(It.IsAny<string>()), Times.Never);
        _vista.Verify(v => v.Pausar(), Times.Never);
    }

    [Fact]
    public async Task UnErrorInesperadoSeInformaConElMensajeGenerico()
    {
        _servicio.Setup(s => s.ConsultarAsync(It.IsAny<string>())).ThrowsAsync(new InvalidOperationException("x"));

        await _controlador.ConsultarAsync();

        _vista.Verify(v => v.MostrarError(Textos.ErrorInesperado), Times.Once);
    }

    [Fact]
    public async Task ElCierreDeLaEntradaEnLaPausaNoSeTrataComoErrorInesperado()
    {
        _vista.Setup(v => v.Pausar()).Throws(new EndOfStreamException());

        await Assert.ThrowsAsync<EndOfStreamException>(() => _controlador.ConsultarAsync());

        _vista.Verify(v => v.MostrarError(It.IsAny<string>()), Times.Never);
    }

    // ------------------------------------------------------------------ formatos

    [Theory]
    [InlineData("2026-10-26", "26/10/2026")]
    [InlineData("2026-10-26T14:30:00", "26/10/2026")]
    [InlineData("26/10/2026", "26/10/2026")]
    [InlineData("hoy", "hoy")]
    [InlineData("", "")]
    public void LaFechaPasaDeAnioMesDiaADiaMesAnioYUnFormatoDesconocidoQuedaTalCual(string valor, string esperado)
    {
        Assert.Equal(esperado, MovimientoControlador.Fecha(valor));
    }

    [Theory]
    [InlineData("INGRESO", "Ingreso")]
    [InlineData("ingreso", "Ingreso")]
    [InlineData("I", "Ingreso")]
    [InlineData("SALIDA", "Salida")]
    [InlineData("s", "Salida")]
    [InlineData("OTRA", "OTRA")]
    public void LaAccionSeMuestraComoIngresoOSalida(string valor, string esperado)
    {
        Assert.Equal(esperado, MovimientoControlador.Accion(valor));
    }

    private static MovimientoDetalleDto MovimientoConFecha(string numero, string fecha, string accion, string? referencia)
    {
        MovimientoDetalleDto m = Movimiento(numero, fecha, "Transferencia", accion, "200.00", referencia);
        return m;
    }
}
