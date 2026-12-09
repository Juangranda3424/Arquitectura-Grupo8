using ec.edu.monster.controlador;
using ec.edu.monster.excepciones;
using ec.edu.monster.servicios;
using ec.edu.monster.vista;
using Moq;
using Xunit;
using static ec.edu.monster.pruebas.RespuestasFalsas;

namespace ec.edu.monster.pruebas;

public class CuentaControladorPruebas
{
    private readonly Mock<CuentaServicio> _servicio = new(null!, null!);
    private int _cancelados;
    private int _sesionesNoValidas;

    public CuentaControladorPruebas()
    {
        _servicio.Setup(s => s.DepositarAsync(It.IsAny<string>(), It.IsAny<string>())).ReturnsAsync(DepositoOk());
        _servicio.Setup(s => s.RetirarAsync(It.IsAny<string>(), It.IsAny<string>())).ReturnsAsync(RetiroOk());
    }

    private CuentaControlador Crear(TipoCuenta tipo) =>
        new(tipo, _servicio.Object, () => _cancelados++, () => _sesionesNoValidas++);

    [Fact]
    public async Task ElDepositoExitosoMuestraLaTarjetaConSignoMas()
    {
        CuentaControlador c = Crear(TipoCuenta.Deposito);
        c.Cuenta = " 00100001 ";
        c.Importe = "200,00";

        await c.AceptarAsync();

        DatosMovimiento tarjeta = Assert.Single(c.Tarjetas);
        Assert.Equal("Depósito realizado correctamente", tarjeta.Estado);
        Assert.Equal("+$100.50", tarjeta.Monto);
        Assert.Equal("$6,900.00 → $7,000.50", tarjeta.Variacion);
        Assert.Equal("Cuenta 00100001 · Mov. #8", tarjeta.Pie);
        Assert.True(tarjeta.Suma);
        Assert.Equal("", c.Cuenta);
        Assert.Equal("", c.Importe);
        Assert.Equal(EstadoZona.Ninguno, c.Estado);
        _servicio.Verify(s => s.DepositarAsync("00100001", "200,00"), Times.Once);
    }

    [Fact]
    public async Task ElRetiroExitosoMuestraLaTarjetaConSignoMenos()
    {
        CuentaControlador c = Crear(TipoCuenta.Retiro);
        c.Cuenta = "00100001";
        c.Importe = "50";

        await c.AceptarAsync();

        DatosMovimiento tarjeta = Assert.Single(c.Tarjetas);
        Assert.Equal("Retiro realizado correctamente", tarjeta.Estado);
        Assert.Equal("-$50.00", tarjeta.Monto);
        Assert.False(tarjeta.Suma);
        _servicio.Verify(s => s.RetirarAsync("00100001", "50"), Times.Once);
        _servicio.Verify(s => s.DepositarAsync(It.IsAny<string>(), It.IsAny<string>()), Times.Never);
    }

    [Fact]
    public void ElTituloYElBotonDependenDelTipo()
    {
        Assert.Equal("Depósito", Crear(TipoCuenta.Deposito).Titulo);
        Assert.Equal("Depositar", Crear(TipoCuenta.Deposito).TextoBotonPrincipal);
        Assert.Equal("Retiro", Crear(TipoCuenta.Retiro).Titulo);
        Assert.Equal("Retirar", Crear(TipoCuenta.Retiro).TextoBotonPrincipal);
    }

    [Fact]
    public async Task ConAmbosCamposVaciosInformaLaCuentaPrimeroYNoLlamaAlServidor()
    {
        CuentaControlador c = Crear(TipoCuenta.Deposito);
        var focos = new List<string>();
        c.FocoSolicitado += focos.Add;

        await c.AceptarAsync();

        Assert.Equal("El campo código de cuenta es obligatorio", c.Mensaje);
        Assert.True(c.CuentaInvalida);
        Assert.False(c.ImporteInvalido);
        Assert.Equal([CuentaControlador.CampoCuenta], focos);
        _servicio.Verify(s => s.DepositarAsync(It.IsAny<string>(), It.IsAny<string>()), Times.Never);
    }

    [Fact]
    public async Task ConImporteVacioInformaElImporte()
    {
        CuentaControlador c = Crear(TipoCuenta.Retiro);
        c.Cuenta = "00100001";

        await c.AceptarAsync();

        Assert.Equal("El campo importe es obligatorio", c.Mensaje);
        Assert.True(c.ImporteInvalido);
        Assert.False(c.CuentaInvalida);
    }

    [Fact]
    public async Task UnErrorDeNegocioMuestraSuMensajeYConservaLoEscrito()
    {
        _servicio.Setup(s => s.RetirarAsync(It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new ExcepcionServicio("SAL-001", "Saldo insuficiente"));
        CuentaControlador c = Crear(TipoCuenta.Retiro);
        c.Cuenta = "00100001";
        c.Importe = "999999";

        await c.AceptarAsync();

        Assert.Equal("Saldo insuficiente", c.Mensaje);
        Assert.Equal(EstadoZona.Error, c.Estado);
        Assert.Equal("00100001", c.Cuenta);
        Assert.Equal("999999", c.Importe);
        Assert.Empty(c.Tarjetas);
        Assert.Equal(0, _sesionesNoValidas);
    }

    [Fact]
    public async Task Auth001DuranteUnaOperacionAvisaDeSesionNoValidaSinMostrarElError()
    {
        _servicio.Setup(s => s.DepositarAsync(It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new ExcepcionServicio("AUTH-001", "Credenciales inválidas"));
        CuentaControlador c = Crear(TipoCuenta.Deposito);
        c.Cuenta = "00100001";
        c.Importe = "10";

        await c.AceptarAsync();

        Assert.Equal(1, _sesionesNoValidas);
        Assert.Null(c.Mensaje);
        Assert.Equal(EstadoZona.Ninguno, c.Estado);
    }

    [Fact]
    public async Task UnaExcepcionInesperadaMuestraElMensajeGenericoSinTraza()
    {
        _servicio.Setup(s => s.DepositarAsync(It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new InvalidOperationException("No hay una sesión iniciada"));
        CuentaControlador c = Crear(TipoCuenta.Deposito);
        c.Cuenta = "00100001";
        c.Importe = "10";

        await c.AceptarAsync();

        Assert.Equal("Ocurrió un error inesperado, intente nuevamente", c.Mensaje);
    }

    [Fact]
    public async Task MientrasEstaOcupadoSeIgnoranLaSegundaAccionYCancelar()
    {
        var pendiente = new TaskCompletionSource<dto.RespuestaDepositoDto>();
        _servicio.Setup(s => s.DepositarAsync(It.IsAny<string>(), It.IsAny<string>())).Returns(pendiente.Task);
        CuentaControlador c = Crear(TipoCuenta.Deposito);
        c.Cuenta = "00100001";
        c.Importe = "10";

        Task primera = c.AceptarAsync();
        Assert.True(c.Ocupado);
        Assert.False(c.NoOcupado);
        Assert.Equal("Procesando…", c.TextoOcupado);
        await c.AceptarAsync();
        c.CancelarCommand.Execute(null);

        pendiente.SetResult(DepositoOk());
        await primera;

        _servicio.Verify(s => s.DepositarAsync(It.IsAny<string>(), It.IsAny<string>()), Times.Once);
        Assert.Equal(0, _cancelados);
        Assert.False(c.Ocupado);
    }

    [Fact]
    public void CancelarSinLlamadaEnCursoAvisaYNoTocaElServidor()
    {
        CuentaControlador c = Crear(TipoCuenta.Deposito);

        c.CancelarCommand.Execute(null);

        Assert.Equal(1, _cancelados);
        _servicio.VerifyNoOtherCalls();
    }

    [Fact]
    public async Task UnaNuevaAccionOcultaLaTarjetaAnterior()
    {
        CuentaControlador c = Crear(TipoCuenta.Deposito);
        c.Cuenta = "00100001";
        c.Importe = "10";
        await c.AceptarAsync();
        Assert.Single(c.Tarjetas);

        await c.AceptarAsync();   // campos vacíos: validación, no hay llamada

        Assert.Single(c.Tarjetas);   // la validación no es una acción nueva contra el servidor
        c.Cuenta = "00100001";
        c.Importe = "10";
        var pendiente = new TaskCompletionSource<dto.RespuestaDepositoDto>();
        _servicio.Setup(s => s.DepositarAsync(It.IsAny<string>(), It.IsAny<string>())).Returns(pendiente.Task);
        Task segunda = c.AceptarAsync();

        Assert.Empty(c.Tarjetas);

        pendiente.SetResult(DepositoOk());
        await segunda;
    }
}
