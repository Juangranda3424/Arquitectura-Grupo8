using ec.edu.monster.mashup.db;
using ec.edu.monster.mashup.excepciones;
using ec.edu.monster.mashup.integracion;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;
using Microsoft.Extensions.Logging.Abstractions;
using Moq;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Pagos QR, comercios y conversión del Mashup, sin base de datos ni red.</summary>
public class MashupPagoPruebas
{
    private const string Token = "0f8b6c1e-2a4d-4f7b-9c3e-5d1a8b2c4e6f";

    private sealed class SinBase : ITransaccionalMashup
    {
        public T Ejecutar<T>(Func<MashupDbContext, T> operacion) => operacion(null!);
    }

    private readonly Mock<ICodigoQRRepositorio> _codigos = new();
    private readonly Mock<ICuentaMashupRepositorio> _cuentas = new();
    private readonly Mock<IMovimientoMashupRepositorio> _movimientos = new();
    private readonly Mock<IPagoRepositorio> _pagos = new();
    private readonly Cuenta _origen = new() { IdCuenta = 1, IdCliente = 7, Saldo = 100m, Moneda = "USD", Estado = "ACTIVA" };
    private readonly Cuenta _destino = new() { IdCuenta = 5, IdCliente = 9, Saldo = 0m, Moneda = "USD", Estado = "ACTIVA" };
    private readonly CodigoQR _codigo = new()
    {
        IdQR = 3, Token = Token, Estado = "ACTIVO",
        Establecimiento = new Establecimiento
            { IdEstablecimiento = 2, Nombre = "Tienda", Estado = "ACTIVO", IdCuentaReceptora = 5 }
    };

    public MashupPagoPruebas()
    {
        _codigos.Setup(r => r.BuscarPorToken(It.IsAny<MashupDbContext>(), Token)).Returns(_codigo);
        _cuentas.Setup(r => r.BuscarParaActualizar(It.IsAny<MashupDbContext>(), 1)).Returns(_origen);
        _cuentas.Setup(r => r.BuscarParaActualizar(It.IsAny<MashupDbContext>(), 5)).Returns(_destino);
    }

    private PagoServicio Pagos() => new(_codigos.Object, _cuentas.Object, _movimientos.Object, _pagos.Object,
        new SinBase(), TimeProvider.System);

    private void PagoPrevio(decimal importe) =>
        _pagos.Setup(r => r.BuscarPorClave(It.IsAny<MashupDbContext>(), "k")).Returns(new Pago
            { Referencia = "EB-previo", IdCliente = 7, IdCuentaOrigen = 1, Importe = importe });

    [Fact]
    public void PagarMueveElImporteEntreLasDosCuentas()
    {
        string referencia = Pagos().Pagar(7, 1, Token, 40m, "k");

        Assert.StartsWith("EB-", referencia);
        Assert.Equal(60m, _origen.Saldo);
        Assert.Equal(40m, _destino.Saldo);
        _pagos.Verify(r => r.Guardar(It.IsAny<MashupDbContext>(), It.Is<Pago>(p => p.ClaveIdempotencia == "k")));
        _movimientos.Verify(r => r.Guardar(It.IsAny<MashupDbContext>(), It.IsAny<Movimiento>()), Times.Exactly(2));
    }

    [Fact]
    public void RepetirLaSolicitudNoCobraOtraVez()
    {
        PagoPrevio(40m);

        Assert.Equal("EB-previo", Pagos().Pagar(7, 1, Token, 40m, "k"));
        Assert.Equal(100m, _origen.Saldo);
    }

    [Fact]
    public void ReutilizarLaClaveConOtroImporteEsConflicto()
    {
        PagoPrevio(40m);

        var error = Assert.Throws<ExcepcionNegocio>(() => Pagos().Pagar(7, 1, Token, 41m, "k"));

        Assert.Equal(TipoError.Conflicto, error.Tipo);
    }

    [Fact]
    public void SinSaldoNoSePaga()
    {
        var error = Assert.Throws<ExcepcionNegocio>(() => Pagos().Pagar(7, 1, Token, 101m, "k"));

        Assert.Equal(CuentaMashupServicio.SaldoInsuficiente, error.Message);
        _pagos.Verify(r => r.Guardar(It.IsAny<MashupDbContext>(), It.IsAny<Pago>()), Times.Never);
    }

    [Fact]
    public void UnCodigoExpiradoNoSirve()
    {
        _codigo.FechaExpiracion = DateTime.Now.AddMinutes(-1);

        var error = Assert.Throws<ExcepcionNegocio>(() => Pagos().Identificar(Token));

        Assert.Equal(PagoServicio.QrExpirado, error.Message);
    }

    [Fact]
    public void ElTokenSeAceptaConElPrefijoDelQr() =>
        Assert.Equal(Token, PagoServicio.LeerToken(" EUREKABANK|PAY|" + Token.ToUpperInvariant() + " "));

    [Fact]
    public void UnTextoAjenoNoEsUnToken() =>
        Assert.Throws<ExcepcionNegocio>(() => PagoServicio.LeerToken("https://ejemplo.test"));

    [Theory]
    [InlineData("12345", "a@b.ec", "", EstablecimientoServicio.RucInvalido)]
    [InlineData("1790000000001", "sin-arroba", "", EstablecimientoServicio.CorreoInvalido)]
    [InlineData("1790000000001", "a@b.ec", "12", EstablecimientoServicio.TelefonoInvalido)]
    public void ComercioConDatosMalEscritosSeRechaza(string ruc, string correo, string telefono, string mensaje)
    {
        var servicio = new EstablecimientoServicio(new Mock<IEstablecimientoRepositorio>().Object, _codigos.Object,
            new SinBase(), TimeProvider.System);

        var error = Assert.Throws<ExcepcionNegocio>(() =>
            servicio.Registrar(new SolicitudComercio("Tienda", ruc, "Centro", telefono, correo)));

        Assert.Equal(mensaje, error.Message);
    }

    [Fact]
    public void LaConversionRedondeaADosDecimales()
    {
        var proveedor = new Mock<IProveedorTasas>();
        proveedor.Setup(p => p.ObtenerTasa("USD", "EUR"))
            .Returns(new TasaCambio("USD", "EUR", 0.125m, new DateOnly(2026, 12, 3)));

        var conversion = new ConversionServicio(proveedor.Object, NullLogger<ConversionServicio>.Instance)
            .Convertir(1m, "USD", "EUR");

        Assert.Equal(0.13m, conversion.Resultado);
    }

    [Theory]
    [InlineData(true, TipoError.Validacion)]
    [InlineData(false, TipoError.ServicioExterno)]
    public void ElFalloDelProveedorSeTraduce(bool monedaNoAdmitida, TipoError esperado)
    {
        var proveedor = new Mock<IProveedorTasas>();
        proveedor.Setup(p => p.ObtenerTasa("USD", "XXX")).Throws(new ExcepcionProveedor("x", monedaNoAdmitida));

        var error = Assert.Throws<ExcepcionNegocio>(() =>
            new ConversionServicio(proveedor.Object, NullLogger<ConversionServicio>.Instance)
                .Convertir(1m, "USD", "XXX"));

        Assert.Equal(esperado, error.Tipo);
    }
}
