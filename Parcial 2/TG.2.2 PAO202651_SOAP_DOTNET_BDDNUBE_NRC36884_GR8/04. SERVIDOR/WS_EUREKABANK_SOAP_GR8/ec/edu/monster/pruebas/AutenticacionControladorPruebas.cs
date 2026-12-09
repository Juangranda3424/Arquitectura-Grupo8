using ec.edu.monster.controlador;
using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.modelo;
using ec.edu.monster.servicios;
using Moq;
using Xunit;

namespace ec.edu.monster.pruebas;

public class AutenticacionControladorPruebas
{
    private static readonly Empleado Empleado = new("0001", "Romero", "Castillo",
        "Carlos Alberto", "Trujillo", "Calle 1", "cromero");

    private readonly Mock<AutenticacionServicio> _servicio = new(null!, null!);
    private readonly AutenticacionControlador _controlador;

    public AutenticacionControladorPruebas()
    {
        _controlador = new AutenticacionControlador(_servicio.Object);
    }

    [Fact]
    public void UnLoginValidoDelegaEnElServicioConLosValoresRecortados()
    {
        _servicio.Setup(s => s.Login("cromero", "chicho")).Returns(Empleado);

        Resultado<Empleado> resultado = _controlador.Login("  cromero ", " chicho  ");

        Assert.Equal(EstadoResultado.OK, resultado.Estado);
        Assert.Equal(Empleado, resultado.Datos);
    }

    [Fact]
    public void UnUsuarioVacioSeRechazaSinLlamarAlServicio()
    {
        Resultado<Empleado> resultado = _controlador.Login("   ", "chicho");

        Assert.Equal("DATA-001", resultado.Codigo);
        Assert.Equal("El campo usuario es obligatorio", resultado.Mensaje);
        _servicio.VerifyNoOtherCalls();
    }

    [Fact]
    public void UnaClaveNulaSeRechazaSinLlamarAlServicio()
    {
        Resultado<Empleado> resultado = _controlador.Login("cromero", null);

        Assert.Equal("DATA-001", resultado.Codigo);
        Assert.Equal("El campo clave es obligatorio", resultado.Mensaje);
        _servicio.VerifyNoOtherCalls();
    }

    [Fact]
    public void UnaClaveMasLargaDeLoPermitidoSeRechazaSinLlamarAlServicio()
    {
        Resultado<Empleado> resultado = _controlador.Login("cromero", "1234567890123456");

        Assert.Equal("DATA-001", resultado.Codigo);
        _servicio.VerifyNoOtherCalls();
    }

    [Fact]
    public void LasCredencialesInvalidasDelServicioSeConviertenEnResultadoDeError()
    {
        _servicio.Setup(s => s.Login("cromero", "mal")).Throws(new ExcepcionMonster(CodigoError.AUTH_001));

        Resultado<Empleado> resultado = _controlador.Login("cromero", "mal");

        Assert.Equal(EstadoResultado.ERROR, resultado.Estado);
        Assert.Equal("AUTH-001", resultado.Codigo);
        _servicio.Verify(s => s.Login("cromero", "mal"), Times.Once);
    }
}
