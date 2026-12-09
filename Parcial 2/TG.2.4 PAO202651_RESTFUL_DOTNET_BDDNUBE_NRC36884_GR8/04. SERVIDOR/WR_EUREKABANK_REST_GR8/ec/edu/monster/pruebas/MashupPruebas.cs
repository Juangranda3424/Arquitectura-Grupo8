using System.Text.Json;
using ec.edu.monster.api;
using ec.edu.monster.mashup.api;
using ec.edu.monster.mashup.controlador;
using ec.edu.monster.mashup.db;
using ec.edu.monster.mashup.excepciones;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;
using Moq;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Acceso y banca del Mashup, sin base de datos.</summary>
public class MashupPruebas
{
    private sealed class Reloj : TimeProvider
    {
        public DateTimeOffset Ahora = new(2026, 12, 3, 10, 0, 0, TimeSpan.Zero);
        public override DateTimeOffset GetUtcNow() => Ahora;
    }

    private sealed class SinBase : ITransaccionalMashup
    {
        public T Ejecutar<T>(Func<MashupDbContext, T> operacion) => operacion(null!);
    }

    private readonly Reloj _reloj = new();
    private readonly Mock<IUsuarioMashupRepositorio> _usuarios = new();
    private readonly Mock<IClienteMashupRepositorio> _clientes = new();
    private readonly Mock<ICuentaMashupRepositorio> _cuentas = new();
    private readonly Mock<IMovimientoMashupRepositorio> _movimientos = new();
    private readonly Cuenta _cuenta = new()
        { IdCuenta = 1, IdCliente = 7, NumeroCuenta = "22000012345", Saldo = 2500m, Moneda = "USD", Estado = "ACTIVA" };

    public MashupPruebas()
    {
        _cuentas.Setup(r => r.BuscarParaActualizar(It.IsAny<MashupDbContext>(), 1)).Returns(_cuenta);
        _cuentas.Setup(r => r.ListarPorCliente(7)).Returns([_cuenta]);
        Registrar("jperez", UsuarioSesion.RolCliente, activo: true);
        Registrar("admin", UsuarioSesion.RolAdmin, activo: true);
        Registrar("baja", UsuarioSesion.RolCliente, activo: false);
    }

    private void Registrar(string nombre, string rol, bool activo) =>
        _usuarios.Setup(r => r.BuscarPorUsername(nombre)).Returns(new Usuario
        {
            IdCliente = 7, Username = nombre, Rol = rol, Activo = activo,
            PasswordHash = BCrypt.Net.BCrypt.HashPassword("Clave123*", 4),
            Cliente = new Cliente { Nombre = "Juan", Apellido = "Pérez" }
        });

    private AutenticacionMashupServicio Autenticacion() => new(_usuarios.Object, new ControlIntentos(_reloj));

    private CuentaMashupServicio Cuentas() => new(_cuentas.Object, _movimientos.Object, new SinBase(), _reloj);

    private MashupControlador Controlador() =>
        // Estas pruebas solo ejercitan el acceso y las cuentas.
        new(Autenticacion(), new ClienteMashupServicio(_clientes.Object), Cuentas(),
            null!, null!, null!, null!, null!, null!);

    private static Acceso De(string usuario) => new(usuario, "Clave123*", "local");

    [Theory]
    [InlineData("jperez", "mala")]
    [InlineData("nadie", "Clave123*")]
    [InlineData("baja", "Clave123*")]
    public void CredencialesNoValidasDanElMismoMensaje(string usuario, string clave)
    {
        var error = Assert.Throws<ExcepcionNegocio>(() => Autenticacion().Autenticar(usuario, clave, "local"));

        Assert.Equal(TipoError.Autenticacion, error.Tipo);
        Assert.Equal(AutenticacionMashupServicio.CredencialesInvalidas, error.Message);
    }

    [Fact]
    public void CincoFallosBloqueanCincoMinutos()
    {
        var servicio = Autenticacion();
        for (int i = 0; i < 5; i++)
        {
            Assert.Throws<ExcepcionNegocio>(() => servicio.Autenticar("jperez", "mala", "local"));
        }

        var error = Assert.Throws<ExcepcionNegocio>(() => servicio.Autenticar("jperez", "Clave123*", "local"));
        Assert.Equal(TipoError.Bloqueo, error.Tipo);

        _reloj.Ahora += ControlIntentos.Bloqueo;
        Assert.Equal("Juan Pérez", servicio.Autenticar("jperez", "Clave123*", "local").Nombre);
    }

    [Fact]
    public void DepositarSumaElValorYRegistraElMovimiento()
    {
        var resultado = Cuentas().Depositar(7, 1, 500m);

        Assert.Equal(3000m, resultado.SaldoNuevo);
        Assert.Equal(3000m, _cuenta.Saldo);
        _movimientos.Verify(r => r.Guardar(It.IsAny<MashupDbContext>(),
            It.Is<Movimiento>(m => m.Tipo == "DEPOSITO" && m.SaldoResultante == 3000m)));
    }

    [Theory]
    [InlineData(7, 5000, "ACTIVA", CuentaMashupServicio.SaldoInsuficiente)]
    [InlineData(7, 10, "INACTIVA", CuentaMashupServicio.CuentaInactiva)]
    [InlineData(8, 10, "ACTIVA", CuentaMashupServicio.CuentaInexistente)]
    [InlineData(7, 0, "ACTIVA", CuentaMashupServicio.ValorNoPositivo)]
    public void RetiroRechazadoNoCambiaElSaldo(long cliente, int valor, string estado, string mensaje)
    {
        _cuenta.Estado = estado;

        var error = Assert.Throws<ExcepcionNegocio>(() => Cuentas().Retirar(cliente, 1, valor));

        Assert.Equal(mensaje, error.Message);
        Assert.Equal(2500m, _cuenta.Saldo);
        _movimientos.Verify(r => r.Guardar(It.IsAny<MashupDbContext>(), It.IsAny<Movimiento>()), Times.Never);
    }

    [Theory]
    [InlineData(null)]
    [InlineData("1,50")]
    [InlineData("1.234")]
    [InlineData("abc")]
    public void ValorMalEscritoSeRechaza(string? texto) =>
        Assert.Throws<ExcepcionNegocio>(() => CuentaMashupServicio.LeerValor(texto));

    [Fact]
    public void ElAdministradorNoPuedeVerCuentas()
    {
        var respuesta = RespuestasMashup.De(Controlador().Cuentas(De("admin")));

        Assert.Equal(403, respuesta.Http);
        Assert.Equal("PERM-001", respuesta.Cuerpo.Codigo);
    }

    [Fact]
    public void LasCuentasViajanEnLaEnvolturaConImportesComoTexto()
    {
        var respuesta = RespuestasMashup.De(Controlador().Cuentas(De("jperez")));

        using var json = JsonDocument.Parse(respuesta.Json());
        Assert.Equal("OK", json.RootElement.GetProperty("estado").GetString());
        var cuenta = json.RootElement.GetProperty("datos")[0];
        Assert.Equal("1", cuenta.GetProperty("id").GetString());
        Assert.Equal("2500.00", cuenta.GetProperty("saldo").GetString());
    }

    [Theory]
    [InlineData(TipoError.Validacion, 400)]
    [InlineData(TipoError.Bloqueo, 401)]
    [InlineData(TipoError.NoEncontrado, 404)]
    [InlineData(TipoError.Conflicto, 409)]
    [InlineData(TipoError.Operacion, 422)]
    [InlineData(TipoError.ServicioExterno, 502)]
    public void CadaTipoDeErrorTieneSuCodigoHttp(TipoError tipo, int http) =>
        Assert.Equal(http, CodigoHttp.DeCategoria(MashupControlador.Traducir(new ExcepcionNegocio(tipo, "x")).Categoria));
}
