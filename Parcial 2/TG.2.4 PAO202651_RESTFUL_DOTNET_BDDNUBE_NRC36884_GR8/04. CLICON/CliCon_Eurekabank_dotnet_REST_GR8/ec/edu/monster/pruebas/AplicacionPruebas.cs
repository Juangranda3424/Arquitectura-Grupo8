using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.vista;
using ec.edu.monster.api;
using Moq;
using Xunit;
using static ec.edu.monster.pruebas.RespuestasFalsas;

namespace ec.edu.monster.pruebas;

/// <summary>
/// Recorrido completo de la navegación (inicio → menú → operación → menú) con la consola simulada y los clientes del
/// servidor sustituidos con Moq: se compara la transcripción con la del Anexo A de COMPARTIR_CLIENTE.md, ya con la
/// identidad del Grupo 8 y la interfaz de recuadros (S8) en texto plano.
/// No sustituye la comparación con la consola Java contra servidores reales (MIGRACION_CLIENTE.md 6.1).
/// </summary>
[Collection(ColeccionConsola.Nombre)]
public class AplicacionPruebas
{
    private const string Opcion = "  > Opción: ";

    private const string Portada = """
        + EUREKABANK · GRUPO 8 -------------------------------------+
        | +--------+                                                |
        | |  ####  |                                                |
        | |  #     |                                                |
        | |  ###   |                                                |
        | |  #     |                                                |
        | |  ####  |                                                |
        | +--------+                                                |
        |                                                           |
        | Grupo 8 · Arquitectura de Software                        |
        | Kevin Asmal · Josué Guallichico · Juan Granda             |
        | Cliente de consola · REST · .NET                          |
        |                                                           |
        | Tema: oscuro                                              |
        | Colores: EUREKA_COLOR=1 los activa y NO_COLOR=1 los apaga |
        +-----------------------------------------------------------+
        """;

    private const string Inicio = """
        + EUREKABANK · GRUPO 8 ---------------------------+
        | Grupo 8 · Arquitectura de Software              |
        | Kevin Asmal · Josué Guallichico · Juan Granda   |
        | Cliente de consola · REST · .NET                |
        | EurekaBank · Tema: oscuro                       |
        |                                                 |
        | 1. Iniciar sesión                               |
        | 2. Cambiar tema (claro/oscuro)                  |
        | 0. Salir                                        |
        |                                                 |
        | Escriba el número de la opción y presione Enter |
        +-------------------------------------------------+
        """;

    private const string Menu = """
        + Sesión activa ------------------------+
        | ¡Hola de nuevo Carlos Alberto Romero! |
        | EUREKABANK · GRUPO 8 · Tema: oscuro   |
        +---------------------------------------+
        + Menú principal ---------------------------------+
        | 1. Depósito                                     |
        | 2. Retiro                                       |
        | 3. Transferencia                                |
        | 4. Consultar movimientos                        |
        | 5. Cambiar tema (claro/oscuro)                  |
        | 0. Cerrar sesión                                |
        |                                                 |
        | Escriba el número de la opción y presione Enter |
        +-------------------------------------------------+
        """;

    private const string FichaDeposito = """
        + [OK] Depósito realizado correctamente +
        | Cuenta              00100001          |
        | Importe             $100.50           |
        | Saldo anterior      $6,900.00         |
        | Saldo nuevo         $7,000.50         |
        | N.º de movimiento   8                 |
        +---------------------------------------+
        """;

    private const string Formulario = "\n| Inicio de sesión\n  Ingrese su usuario y clave de empleado\n";

    /// <summary>Portada de arranque tal como la imprime la consola (una línea por renglón).</summary>
    private static string PortadaImpreso => Portada + "\n";

    private static string InicioImpreso => Inicio + "\n" + Opcion;

    private static string MenuImpreso => Menu + "\n" + Opcion;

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

        Assert.Equal(PortadaImpreso + InicioImpreso, consola.Salida);
        Assert.Equal("", consola.Error);
    }

    [Fact]
    public async Task UnLoginFallidoMuestraElErrorSinPausaYVuelveAlInicio()
    {
        using var consola = new ConsolaFalsa("1", "cromero", "mal", "0");

        await Ejecutar();

        Assert.Equal(PortadaImpreso + InicioImpreso + Formulario + "  > Usuario:   > Clave:   Iniciando sesión…\n"
            + "  [!] Usuario o clave incorrectos\n" + InicioImpreso, consola.Salida);
    }

    [Fact]
    public async Task UnUsuarioVacioSeInformaSinLlamarAlServidorYVuelveAlInicio()
    {
        using var consola = new ConsolaFalsa("1", "", "0");

        await Ejecutar();

        Assert.Equal(PortadaImpreso + InicioImpreso + Formulario
            + "  > Usuario:   [!] El campo usuario es obligatorio\n" + InicioImpreso, consola.Salida);
        _autenticacion.VerifyNoOtherCalls();
    }

    [Fact]
    public async Task LoginMovimientosSinDatosCerrarSesionYSalir()
    {
        using var consola = new ConsolaFalsa("1", "cromero", "chicho", "4", "00200001", "", "0", "0");

        await Ejecutar();

        Assert.Equal(PortadaImpreso + InicioImpreso + Formulario + "  > Usuario:   > Clave:   Iniciando sesión…\n"
            + MenuImpreso
            + "\n| Consultar movimientos\n"
            + "  > Código de cuenta:   Consultando…\n  La cuenta no tiene movimientos.\n"
            + "  > Presione Enter para continuar "
            + MenuImpreso
            + "  Sesión cerrada\n"
            + InicioImpreso, consola.Salida);
        _reporte.Verify(c => c.ObtenerMovimientosAsync("00200001", "cromero", "chicho"), Times.Once);
    }

    [Fact]
    public async Task UnaOpcionInvalidaDelMenuSeInformaYSeVuelveAPedir()
    {
        using var consola = new ConsolaFalsa("1", "cromero", "chicho", "9", "0", "0");

        await Ejecutar();

        Assert.Contains(MenuImpreso + "  [!] Opción inválida\n" + Opcion + "  Sesión cerrada\n", consola.Salida);
    }

    [Fact]
    public async Task UnaSesionNoValidaDuranteUnaOperacionVuelveAlInicioSinErrorNiPausa()
    {
        _transaccion.Setup(c => c.RealizarRetiroAsync("00100001", "10", "cromero", "chicho")).ReturnsAsync(
            Error(new RespuestaRetiroDto(), "AUTH-001", "Usuario o clave incorrectos"));
        using var consola = new ConsolaFalsa("1", "cromero", "chicho", "2", "00100001", "10", "0");

        await Ejecutar();

        Assert.Equal(PortadaImpreso + InicioImpreso + Formulario + "  > Usuario:   > Clave:   Iniciando sesión…\n"
            + MenuImpreso
            + "\n| Retiro\n"
            + "  > Código de cuenta:   > Importe:   Procesando…\n"
            + "  [!] Su sesión ya no es válida, inicie sesión nuevamente\n"
            + InicioImpreso, consola.Salida);
    }

    [Fact]
    public async Task UnDepositoExitosoMuestraLaFichaDelResultadoLaPausaYVuelveAlMenu()
    {
        _transaccion.Setup(c => c.RealizarDepositoAsync("00100001", "100.5", "cromero", "chicho"))
            .ReturnsAsync(DepositoOk());
        using var consola = new ConsolaFalsa("1", "cromero", "chicho", "1", "00100001", "100,5", "", "0", "0");

        await Ejecutar();

        Assert.Contains("  > Código de cuenta:   > Importe:   Procesando…\n"
            + "\n" + FichaDeposito + "\n"
            + "  > Presione Enter para continuar " + MenuImpreso, consola.Salida);
        _transaccion.Verify(c => c.RealizarDepositoAsync("00100001", "100.5", "cromero", "chicho"), Times.Once);
    }

    [Fact]
    public async Task UnServidorCaidoSeInformaConSuMensajeYLaPausaVuelveAlMenu()
    {
        _reporte.Setup(c => c.ObtenerMovimientosAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new ExcepcionServicio(ExcepcionServicio.Red, ExcepcionServicio.MensajeRed));
        using var consola = new ConsolaFalsa("1", "cromero", "chicho", "4", "00200001", "", "0", "0");

        await Ejecutar();

        Assert.Contains("  > Código de cuenta:   Consultando…\n  [!] Servidor no disponible, intente más tarde\n"
            + "  > Presione Enter para continuar " + MenuImpreso, consola.Salida);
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
        Assert.EndsWith("  > Presione Enter para continuar ", consola.Salida);
    }
}
