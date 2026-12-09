using ec.edu.monster.controlador;
using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.servicios;
using Moq;
using Xunit;

namespace ec.edu.monster.pruebas;

public class CuentaControladorPruebas
{
    private static readonly OperacionCuentaRespuesta Operacion = new(
        "00100001", 100.50m, 6900.00m, 7000.50m, 8);

    private readonly Mock<CuentaServicio> _servicio = new(null!, null!, null!, null!);
    private readonly CuentaControlador _controlador;

    public CuentaControladorPruebas()
    {
        _controlador = new CuentaControlador(_servicio.Object);
    }

    // ------------------------------------------------------------------ depósito

    [Fact]
    public void DepositarConvierteElImporteYDelegaConLosValoresRecortados()
    {
        _servicio.Setup(s => s.Depositar("00100001", 100.50m, "cromero", "chicho")).Returns(Operacion);

        Resultado<OperacionCuentaRespuesta> resultado =
            _controlador.Depositar(" 00100001 ", " 100.50 ", " cromero ", " chicho ");

        Assert.Equal(EstadoResultado.OK, resultado.Estado);
        Assert.Equal(Operacion, resultado.Datos);
    }

    [Theory]
    [InlineData("-5")]
    [InlineData("0")]
    [InlineData("10,5")]
    [InlineData("abc")]
    [InlineData("10.999")]
    [InlineData("12345678901")]
    [InlineData("")]
    public void DepositarRechazaUnImporteInvalidoSinLlamarAlServicio(string importe)
    {
        Resultado<OperacionCuentaRespuesta> resultado =
            _controlador.Depositar("00100001", importe, "cromero", "chicho");

        Assert.Equal("DATA-001", resultado.Codigo);
        _servicio.VerifyNoOtherCalls();
    }

    [Theory]
    [InlineData("123")]
    [InlineData("0010000A")]
    [InlineData("001000012")]
    [InlineData("")]
    public void DepositarRechazaUnCodigoDeCuentaInvalidoSinLlamarAlServicio(string cuenta)
    {
        Resultado<OperacionCuentaRespuesta> resultado =
            _controlador.Depositar(cuenta, "100", "cromero", "chicho");

        Assert.Equal("DATA-001", resultado.Codigo);
        _servicio.VerifyNoOtherCalls();
    }

    [Fact]
    public void DepositarRechazaLasCredencialesDeEmpleadoVaciasSinLlamarAlServicio()
    {
        Assert.Equal("DATA-001", _controlador.Depositar("00100001", "100", "", "chicho").Codigo);
        Assert.Equal("DATA-001", _controlador.Depositar("00100001", "100", "cromero", null).Codigo);
        _servicio.VerifyNoOtherCalls();
    }

    [Fact]
    public void DepositarValidaLosCamposEnElOrdenDelContrato()
    {
        // todos inválidos: se informa solo el primero (código de cuenta, importe, usuario, clave)
        Assert.Equal("El campo código de cuenta es obligatorio",
            _controlador.Depositar("", "", "", "").Mensaje);
        Assert.Equal("El campo importe es obligatorio",
            _controlador.Depositar("00100001", "", "", "").Mensaje);
        Assert.Equal("El campo usuario del empleado es obligatorio",
            _controlador.Depositar("00100001", "100", "", "").Mensaje);
        Assert.Equal("El campo clave del empleado es obligatorio",
            _controlador.Depositar("00100001", "100", "cromero", "").Mensaje);
    }

    // ------------------------------------------------------------------ retiro

    [Fact]
    public void RetirarDelegaConLosValoresConvertidos()
    {
        _servicio.Setup(s => s.Retirar("00100001", 50m, "cromero", "chicho")).Returns(Operacion);

        Resultado<OperacionCuentaRespuesta> resultado =
            _controlador.Retirar("00100001", "50", "cromero", "chicho");

        Assert.Equal(EstadoResultado.OK, resultado.Estado);
    }

    // ------------------------------------------------------------------ transferencia

    [Fact]
    public void TransferirDelegaConLasDosCuentas()
    {
        var respuesta = new TransferenciaRespuesta("00200001", "00200002", 200m,
            7000.00m, 6800.00m, 6800.00m, 7000.00m, 16, 4);
        _servicio.Setup(s => s.Transferir("00200001", "00200002", 200m, "cromero", "chicho")).Returns(respuesta);

        Resultado<TransferenciaRespuesta> resultado =
            _controlador.Transferir("00200001", "00200002", "200", "cromero", "chicho");

        Assert.Equal(respuesta, resultado.Datos);
    }

    [Fact]
    public void TransferirRechazaUnaCuentaDestinoInvalidaSinLlamarAlServicio()
    {
        Resultado<TransferenciaRespuesta> resultado =
            _controlador.Transferir("00200001", "abc", "200", "cromero", "chicho");

        Assert.Equal("DATA-001", resultado.Codigo);
        Assert.Equal("El campo cuenta de destino debe tener exactamente 8 dígitos", resultado.Mensaje);
        _servicio.VerifyNoOtherCalls();
    }

    [Fact]
    public void TransferirRechazaUnaCuentaOrigenInvalidaConElNombreDeSuCampo()
    {
        Resultado<TransferenciaRespuesta> resultado =
            _controlador.Transferir("abc", "00200002", "200", "cromero", "chicho");

        Assert.Equal("El campo cuenta de origen debe tener exactamente 8 dígitos", resultado.Mensaje);
    }

    // ------------------------------------------------------------------ errores del servicio

    [Fact]
    public void UnaExcepcionDeNegocioDelServicioSeConvierteEnResultadoDeError()
    {
        _servicio.Setup(s => s.Retirar("00100001", 99999999m, "cromero", "chicho"))
            .Throws(new ExcepcionMonster(CodigoError.CTA_004));

        Resultado<OperacionCuentaRespuesta> resultado =
            _controlador.Retirar("00100001", "99999999", "cromero", "chicho");

        Assert.Equal("CTA-004", resultado.Codigo);
        Assert.Equal(CodigoError.CTA_004.Mensaje, resultado.Mensaje);
        _servicio.Verify(s => s.Retirar("00100001", 99999999m, "cromero", "chicho"), Times.Once);
    }

    [Fact]
    public void UnErrorTecnicoDelServicioSeConvierteEnErr500SinDetalles()
    {
        _servicio.Setup(s => s.Depositar("00100001", 100m, "cromero", "chicho"))
            .Throws(new InvalidOperationException("Fallo de conexión en localhost,1433"));

        Resultado<OperacionCuentaRespuesta> resultado =
            _controlador.Depositar("00100001", "100", "cromero", "chicho");

        Assert.Equal("ERR-500", resultado.Codigo);
        Assert.Equal(CodigoError.ERR_500.Mensaje, resultado.Mensaje);
    }
}
