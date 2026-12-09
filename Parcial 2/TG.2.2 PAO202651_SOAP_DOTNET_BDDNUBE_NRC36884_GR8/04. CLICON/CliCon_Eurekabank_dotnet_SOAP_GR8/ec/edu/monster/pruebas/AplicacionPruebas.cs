using System.Text.RegularExpressions;
using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.vista;
using ec.edu.monster.ws;
using Moq;
using Xunit;
using static ec.edu.monster.pruebas.RespuestasFalsas;

namespace ec.edu.monster.pruebas;

/// <summary>
/// Recorrido completo de la navegación (inicio → menú → operación → menú) con la consola simulada y los clientes del
/// servidor sustituidos con Moq: se compara la transcripción con la del Anexo A de COMPARTIR_CLIENTE.md.
/// No sustituye la comparación con la consola Java contra servidores reales (MIGRACION_CLIENTE.md 6.1).
/// </summary>
[Collection(ColeccionConsola.Nombre)]
public class AplicacionPruebas
{
    private const string Inicio = "\nEurekaBank\n----------\n  1. Iniciar sesión\n  0. Salir\nOpción: ";
    private const string Formulario = "\nInicio de sesión\n----------------\n";
    private const string Menu = "\nMenú principal\n--------------\n¡Hola de nuevo Carlos Alberto Romero!\n"
        + "  1. Depósito\n  2. Retiro\n  3. Transferencia\n  4. Consultar movimientos\n  0. Cerrar sesión\nOpción: ";

    private static string Portada => Textos.PortadaConIdentidad + "\n";

    private readonly Mock<IAutenticacionCliente> _autenticacion = new();
    private readonly Mock<ITransaccionCliente> _transaccion = new();
    private readonly Mock<IReporteCliente> _reporte = new();

    public AplicacionPruebas()
    {
        _autenticacion.Setup(c => c.LoginAsync("cromero", "chicho")).ReturnsAsync(LoginOk());
        _autenticacion.Setup(c => c.LoginAsync("cromero", "mal")).ReturnsAsync(
            Error(new RespuestaLoginDto(), "AUTH-001", "Usuario o clave incorrectos"));
        _reporte.Setup(c => c.ObtenerMovimientosAsync(It.IsAny<string>(), "cromero", "chicho"))
            .ReturnsAsync(Ok(new RespuestaMovimientosDto()));
    }

    private Task Ejecutar() => Aplicacion.EjecutarAsync(_autenticacion.Object, _transaccion.Object, _reporte.Object);

    [Fact]
    public async Task SalirDesdeElInicioTerminaSinErrorDespuesDeLaPortada()
    {
        using var consola = new ConsolaFalsa("0");

        await Ejecutar();

        Assert.Equal(Portada + Inicio, consola.Salida);
        Assert.Equal("", consola.Error);
    }

    [Fact]
    public async Task UnLoginFallidoMuestraElErrorSinPausaYVuelveAlInicio()
    {
        using var consola = new ConsolaFalsa("1", "cromero", "mal", "0");

        await Ejecutar();

        Assert.Equal(Portada + Inicio + Formulario + "Usuario: Clave: Iniciando sesión…\n"
            + "[!] Usuario o clave incorrectos\n" + Inicio, consola.Salida);
    }

    [Fact]
    public async Task UnUsuarioVacioSeInformaSinLlamarAlServidorYVuelveAlInicio()
    {
        using var consola = new ConsolaFalsa("1", "", "0");

        await Ejecutar();

        Assert.Equal(Portada + Inicio + Formulario + "Usuario: [!] El campo usuario es obligatorio\n" + Inicio, consola.Salida);
        _autenticacion.VerifyNoOtherCalls();
    }

    [Fact]
    public async Task LoginMovimientosSinDatosCerrarSesionYSalir()
    {
        using var consola = new ConsolaFalsa("1", "cromero", "chicho", "4", "00200001", "", "0", "0");

        await Ejecutar();

        Assert.Equal(Portada + Inicio + Formulario + "Usuario: Clave: Iniciando sesión…\n"
            + Menu
            + "\nConsultar movimientos\n---------------------\n"
            + "Código de cuenta: Consultando…\nLa cuenta no tiene movimientos.\n"
            + "Presione Enter para continuar"
            + Menu
            + "Sesión cerrada\n"
            + Inicio, consola.Salida);
        _reporte.Verify(c => c.ObtenerMovimientosAsync("00200001", "cromero", "chicho"), Times.Once);
    }

    [Fact]
    public async Task UnaOpcionInvalidaDelMenuSeInformaYSeVuelveAPedir()
    {
        using var consola = new ConsolaFalsa("1", "cromero", "chicho", "9", "0", "0");

        await Ejecutar();

        Assert.Contains(Menu + "[!] Opción inválida\nOpción: Sesión cerrada\n", consola.Salida);
    }

    [Fact]
    public async Task UnaSesionNoValidaDuranteUnaOperacionVuelveAlInicioSinErrorNiPausa()
    {
        _transaccion.Setup(c => c.RealizarRetiroAsync("00100001", "10", "cromero", "chicho")).ReturnsAsync(
            Error(new RespuestaRetiroDto(), "AUTH-001", "Usuario o clave incorrectos"));
        using var consola = new ConsolaFalsa("1", "cromero", "chicho", "2", "00100001", "10", "0");

        await Ejecutar();

        Assert.Equal(Portada + Inicio + Formulario + "Usuario: Clave: Iniciando sesión…\n"
            + Menu
            + "\nRetiro\n------\n"
            + "Código de cuenta: Importe: Procesando…\n"
            + "[!] Su sesión ya no es válida, inicie sesión nuevamente\n"
            + Inicio, consola.Salida);
    }

    [Fact]
    public async Task UnDepositoExitosoMuestraElResultadoLaPausaYVuelveAlMenu()
    {
        _transaccion.Setup(c => c.RealizarDepositoAsync("00100001", "100.5", "cromero", "chicho")).ReturnsAsync(DepositoOk());
        using var consola = new ConsolaFalsa("1", "cromero", "chicho", "1", "00100001", "100,5", "", "0", "0");

        await Ejecutar();

        Assert.Contains("Código de cuenta: Importe: Procesando…\n"
            + "\nDepósito realizado correctamente\n"
            + "  Cuenta: 00100001\n"
            + "  Importe: $100.50\n"
            + "  Saldo anterior: $6,900.00\n"
            + "  Saldo nuevo: $7,000.50\n"
            + "  N.º de movimiento: 8\n"
            + "\n"
            + "Presione Enter para continuar", consola.Salida);
        _transaccion.Verify(c => c.RealizarDepositoAsync("00100001", "100.5", "cromero", "chicho"), Times.Once);
    }

    [Fact]
    public async Task UnServidorCaidoSeInformaConSuMensajeYLaPausaVuelveAlMenu()
    {
        _reporte.Setup(c => c.ObtenerMovimientosAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new ExcepcionServicio(ExcepcionServicio.Red, ExcepcionServicio.MensajeRed));
        using var consola = new ConsolaFalsa("1", "cromero", "chicho", "4", "00200001", "", "0", "0");

        await Ejecutar();

        Assert.Contains("Código de cuenta: Consultando…\n[!] Servidor no disponible, intente más tarde\n"
            + "Presione Enter para continuar" + Menu, consola.Salida);
    }

    [Fact]
    public async Task ElCierreDeLaEntradaTerminaElProgramaSinMostrarNingunErrorNiTraza()
    {
        using var consola = new ConsolaFalsa("1", "cromero");

        await Assert.ThrowsAsync<EndOfStreamException>(Ejecutar);

        Assert.Equal("", consola.Error);
        Assert.DoesNotContain("[!]", consola.Salida);
    }

    [Fact]
    public async Task ElCierreDeLaEntradaEnLaPausaTambienTerminaSinMostrarErrores()
    {
        // Sin el Enter final del guion: la referencia Java mostraba aquí «[!] Ocurrió un error inesperado» antes de terminar.
        using var consola = new ConsolaFalsa("1", "cromero", "chicho", "4", "00200001");

        await Assert.ThrowsAsync<EndOfStreamException>(Ejecutar);

        Assert.DoesNotContain("[!]", consola.Salida);
        Assert.EndsWith("Presione Enter para continuar", consola.Salida);
    }

    [Fact]
    public async Task ElRecorridoCompletoConLaInterfazEnColorTerminaSinErrores()
    {
        using var consola = new ConsolaFalsa(true, "1", "cromero", "chicho", "0", "0");

        await Ejecutar();

        string texto = Regex.Replace(consola.Salida, "\u001b\\[[0-9;]*m", "");
        Assert.Contains(Textos.MarcaCabecera, texto);
        Assert.Contains(Textos.Subtitulo, texto);
        Assert.Contains("Menú principal", texto);
        Assert.Contains("Sesión cerrada", texto);
        Assert.Equal("", consola.Error);
    }
}
