using ec.edu.monster.controlador;
using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.servicios;
using Moq;
using Xunit;
using static ec.edu.monster.pruebas.RespuestasFalsas;

namespace ec.edu.monster.pruebas;

public class MovimientoControladorPruebas
{
    private readonly Mock<MovimientoServicio> _servicio = new(null!, null!);
    private readonly MovimientoControlador _controlador;
    private int _sesionesNoValidas;

    public MovimientoControladorPruebas()
    {
        _controlador = new MovimientoControlador(_servicio.Object, () => { }, () => _sesionesNoValidas++);
    }

    private static RespuestaMovimientosDto Respuesta(params MovimientoDetalleDto[] movimientos)
    {
        var r = Ok(new RespuestaMovimientosDto());
        r.Movimientos.AddRange(movimientos);
        return r;
    }

    [Fact]
    public async Task MuestraLasFilasEnElOrdenDelServidorConFormatoDePresentacion()
    {
        _servicio.Setup(s => s.ConsultarAsync("00200001")).ReturnsAsync(Respuesta(
            Movimiento("3", "2026-10-26", "Retiro", "SALIDA", "50.00", null),
            Movimiento("2", "2026-10-26", "Depósito", "INGRESO", "1100.5", null)));
        _controlador.Cuenta = "00200001";

        await _controlador.ConsultarAsync();

        Assert.True(_controlador.HayResultado);
        Assert.Equal("Movimientos de la cuenta 00200001", _controlador.TituloResultado);
        Assert.Equal("2 movimiento(s)", _controlador.Cantidad);
        Assert.False(_controlador.TieneReferencia);
        Assert.Equal(["3", "2"], _controlador.Filas.Select(f => f.NumeroTexto));
        Assert.Equal("26/10/2026", _controlador.Filas[0].FechaTexto);
        Assert.Equal("Salida", _controlador.Filas[0].AccionTexto);
        Assert.Equal("Ingreso", _controlador.Filas[1].AccionTexto);
        Assert.Equal("$1,100.50", _controlador.Filas[1].ImporteTexto);
        Assert.Equal(EstadoZona.Ninguno, _controlador.Estado);
    }

    [Fact]
    public async Task LaColumnaDeReferenciaAparecesoloSiAlgunMovimientoLaTiene()
    {
        _servicio.Setup(s => s.ConsultarAsync(It.IsAny<string>())).ReturnsAsync(Respuesta(
            Movimiento("1", "2026-10-26", "Transferencia", "SALIDA", "10", "00200002"),
            Movimiento("2", "2026-10-26", "Depósito", "INGRESO", "10", null)));
        _controlador.Cuenta = "00200001";

        await _controlador.ConsultarAsync();

        Assert.True(_controlador.TieneReferencia);
        Assert.Equal("00200002", _controlador.Filas[0].CuentaReferenciaTexto);
        Assert.Equal("", _controlador.Filas[1].CuentaReferenciaTexto);
    }

    [Fact]
    public async Task SinMovimientosSeInformaSinTablaYNoEsUnError()
    {
        _servicio.Setup(s => s.ConsultarAsync(It.IsAny<string>())).ReturnsAsync(Respuesta());
        _controlador.Cuenta = "00300001";

        await _controlador.ConsultarAsync();

        Assert.False(_controlador.HayResultado);
        Assert.Empty(_controlador.Filas);
        Assert.Equal(EstadoZona.Exito, _controlador.Estado);
        Assert.Equal("La cuenta no tiene movimientos.", _controlador.Mensaje);
    }

    [Fact]
    public async Task ConLaCuentaVaciaInformaElCampoYNoLlamaAlServidor()
    {
        var focos = new List<string>();
        _controlador.FocoSolicitado += focos.Add;

        await _controlador.ConsultarAsync();

        Assert.Equal("El campo código de cuenta es obligatorio", _controlador.Mensaje);
        Assert.True(_controlador.CuentaInvalida);
        Assert.Equal([MovimientoControlador.CampoCuenta], focos);
        _servicio.Verify(s => s.ConsultarAsync(It.IsAny<string>()), Times.Never);
    }

    [Fact]
    public async Task UnErrorDeNegocioMuestraSuMensajeSinTabla()
    {
        _servicio.Setup(s => s.ConsultarAsync(It.IsAny<string>()))
            .ThrowsAsync(new ExcepcionServicio("CTA-001", "La cuenta no existe"));
        _controlador.Cuenta = "99999999";

        await _controlador.ConsultarAsync();

        Assert.Equal("La cuenta no existe", _controlador.Mensaje);
        Assert.Equal(EstadoZona.Error, _controlador.Estado);
        Assert.False(_controlador.HayResultado);
        Assert.Equal("99999999", _controlador.Cuenta);
    }

    [Fact]
    public async Task Auth001DuranteLaConsultaAvisaDeSesionNoValida()
    {
        _servicio.Setup(s => s.ConsultarAsync(It.IsAny<string>()))
            .ThrowsAsync(new ExcepcionServicio("AUTH-001", "Credenciales inválidas"));
        _controlador.Cuenta = "00200001";

        await _controlador.ConsultarAsync();

        Assert.Equal(1, _sesionesNoValidas);
        Assert.Null(_controlador.Mensaje);
    }

    [Fact]
    public async Task UnaNuevaConsultaOcultaLaTablaAnterior()
    {
        _servicio.Setup(s => s.ConsultarAsync(It.IsAny<string>())).ReturnsAsync(Respuesta(
            Movimiento("1", "2026-10-26", "Depósito", "INGRESO", "10", null)));
        _controlador.Cuenta = "00200001";
        await _controlador.ConsultarAsync();
        Assert.True(_controlador.HayResultado);

        var pendiente = new TaskCompletionSource<RespuestaMovimientosDto>();
        _servicio.Setup(s => s.ConsultarAsync(It.IsAny<string>())).Returns(pendiente.Task);
        Task segunda = _controlador.ConsultarAsync();

        Assert.False(_controlador.HayResultado);
        Assert.Equal("Consultando…", _controlador.TextoOcupado);

        pendiente.SetResult(Respuesta());
        await segunda;
    }
}
