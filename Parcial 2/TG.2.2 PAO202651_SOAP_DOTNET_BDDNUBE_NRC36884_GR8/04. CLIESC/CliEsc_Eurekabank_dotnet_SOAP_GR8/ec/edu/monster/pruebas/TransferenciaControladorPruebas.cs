using ec.edu.monster.controlador;
using ec.edu.monster.excepciones;
using ec.edu.monster.servicios;
using Moq;
using Xunit;
using static ec.edu.monster.pruebas.RespuestasFalsas;

namespace ec.edu.monster.pruebas;

public class TransferenciaControladorPruebas
{
    private readonly Mock<CuentaServicio> _servicio = new(null!, null!);
    private readonly TransferenciaControlador _controlador;
    private int _sesionesNoValidas;

    public TransferenciaControladorPruebas()
    {
        _controlador = new TransferenciaControlador(_servicio.Object, () => { }, () => _sesionesNoValidas++);
        _servicio.Setup(s => s.TransferirAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ReturnsAsync(TransferenciaOk());
    }

    [Fact]
    public async Task LaTransferenciaExitosaMuestraElMensajeYLasTarjetasDeOrigenYDestino()
    {
        _controlador.Origen = "00200001";
        _controlador.Destino = "00200002";
        _controlador.Importe = "200.00";

        await _controlador.AceptarAsync();

        Assert.Equal(EstadoZona.Exito, _controlador.Estado);
        Assert.Equal("Transferencia realizada correctamente", _controlador.Mensaje);
        Assert.Equal(2, _controlador.Tarjetas.Count);
        var origen = _controlador.Tarjetas[0];
        var destino = _controlador.Tarjetas[1];
        Assert.Equal("Cuenta de origen", origen.Estado);
        Assert.Equal("-$200.00", origen.Monto);
        Assert.Equal("$7,000.00 → $6,800.00", origen.Variacion);
        Assert.Equal("Cuenta 00200001 · Mov. #16", origen.Pie);
        Assert.Equal("Cuenta de destino", destino.Estado);
        Assert.Equal("+$200.00", destino.Monto);
        Assert.Equal("$6,800.00 → $7,000.00", destino.Variacion);
        Assert.Equal("Cuenta 00200002 · Mov. #4", destino.Pie);
        Assert.Equal("", _controlador.Origen);
        Assert.Equal("", _controlador.Destino);
        Assert.Equal("", _controlador.Importe);
        _servicio.Verify(s => s.TransferirAsync("00200001", "00200002", "200.00"), Times.Once);
    }

    [Theory]
    [InlineData("", "d", "i", "El campo cuenta de origen es obligatorio", TransferenciaControlador.CampoOrigen)]
    [InlineData("o", "", "i", "El campo cuenta de destino es obligatorio", TransferenciaControlador.CampoDestino)]
    [InlineData("o", "d", "", "El campo importe es obligatorio", TransferenciaControlador.CampoImporte)]
    public async Task InformaElPrimerCampoVacioEnElOrdenDeLaPantallaYNoLlamaAlServidor(
        string origen, string destino, string importe, string mensaje, string campo)
    {
        var focos = new List<string>();
        _controlador.FocoSolicitado += focos.Add;
        _controlador.Origen = origen;
        _controlador.Destino = destino;
        _controlador.Importe = importe;

        await _controlador.AceptarAsync();

        Assert.Equal(mensaje, _controlador.Mensaje);
        Assert.Equal([campo], focos);
        _servicio.Verify(s => s.TransferirAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()),
            Times.Never);
    }

    [Fact]
    public async Task UnErrorDeNegocioMuestraSuMensajeYConservaLoEscrito()
    {
        _servicio.Setup(s => s.TransferirAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new ExcepcionServicio("CTA-001", "La cuenta no existe"));
        _controlador.Origen = "00200001";
        _controlador.Destino = "99999999";
        _controlador.Importe = "10";

        await _controlador.AceptarAsync();

        Assert.Equal("La cuenta no existe", _controlador.Mensaje);
        Assert.Equal("99999999", _controlador.Destino);
        Assert.Empty(_controlador.Tarjetas);
    }

    [Fact]
    public async Task Auth001DuranteLaOperacionAvisaDeSesionNoValida()
    {
        _servicio.Setup(s => s.TransferirAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new ExcepcionServicio("AUTH-001", "Credenciales inválidas"));
        _controlador.Origen = "a";
        _controlador.Destino = "b";
        _controlador.Importe = "1";

        await _controlador.AceptarAsync();

        Assert.Equal(1, _sesionesNoValidas);
        Assert.Null(_controlador.Mensaje);
    }
}
