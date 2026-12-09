using ec.edu.monster.vista;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Las vistas contra una consola simulada: se comprueba el texto exacto que ve el usuario (Anexo A de COMPARTIR_CLIENTE.md).</summary>
[Collection(ColeccionConsola.Nombre)]
public class VistaPruebas
{
    private const string Opcion = "  > Opción: ";

    private const string PortadaPanel = """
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

    private const string InicioPanel = """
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

    private const string SesionPanel = """
        + Sesión activa ------------------------+
        | ¡Hola de nuevo Carlos Alberto Romero! |
        | EUREKABANK · GRUPO 8 · Tema: oscuro   |
        +---------------------------------------+
        """;

    private const string MenuPanel = """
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

    private const string TablaMovimientos = """
        +-----+------------+------+-----------+-----------+---------------+
        | N.º | Fecha      | Tipo | Acción    |   Importe | Empleado      |
        +-----+------------+------+-----------+-----------+---------------+
        | 8   | 15/01/2026 | DEP  |  Ingreso  |   $100.00 | Carlos Romero |
        | 16  | 16/01/2026 | RET  |  Salida   | $7,000.00 | Carlos Romero |
        +-----+------------+------+-----------+-----------+---------------+
        """;

    private const string TablaMinima = """
        +----+-----+
        | A  | B   |
        +----+-----+
        | x  | yyy |
        | zz | w   |
        +----+-----+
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

    [Fact]
    public void PedirEscribeElIndicadorYDevuelveLaEntradaRecortada()
    {
        using var consola = new ConsolaFalsa("  cromero  ");

        string valor = new AutenticacionVista().PedirUsuario();

        Assert.Equal("cromero", valor);
        Assert.Equal("  > Usuario: ", consola.Salida);
    }

    [Fact]
    public void ElCierreDeLaEntradaLanzaFinDeFlujoEnLugarDeGirarEnUnMenu()
    {
        using var consola = new ConsolaFalsa();

        Assert.Throws<EndOfStreamException>(() => new AutenticacionVista().PedirUsuario());
        Assert.Throws<EndOfStreamException>(() => new AutenticacionVista().ElegirInicio());
    }

    [Fact]
    public void MostrarTituloDibujaLaBarraIndigoYElTitulo()
    {
        using var consola = new ConsolaFalsa();

        new AutenticacionVista().MostrarTitulo("Menú principal");

        Assert.Equal("\n| Menú principal\n", consola.Salida);
    }

    [Fact]
    public void LaPantallaDeInicioOfreceIniciarSesionCambiarDeTemaYSalirConElCeroAlFinal()
    {
        using var consola = new ConsolaFalsa("1");

        int indice = new AutenticacionVista().ElegirInicio();

        Assert.Equal(0, indice);
        Assert.Equal(InicioPanel + "\n" + Opcion, consola.Salida);
    }

    [Fact]
    public void LaPantallaDeInicioMuestraLaIdentidadDelGrupo8()
    {
        using var consola = new ConsolaFalsa("0");

        new AutenticacionVista().ElegirInicio();

        Assert.Contains(Textos.Cabecera, consola.Salida);
        Assert.Contains("Grupo 8 · Arquitectura de Software", consola.Salida);
        Assert.Contains("Kevin Asmal · Josué Guallichico · Juan Granda", consola.Salida);
        Assert.Contains("Cliente de consola · REST · .NET", consola.Salida);
    }

    [Fact]
    public void ElCeroDelInicioEsSalir()
    {
        using var consola = new ConsolaFalsa("0");

        Assert.Equal(-1, new AutenticacionVista().ElegirInicio());
    }

    [Fact]
    public void LaOpcionDeTemaCambiaElTemaSinSalirDelInicioYLoGuarda()
    {
        using var consola = new ConsolaFalsa("2", "0");

        int indice = new AutenticacionVista().ElegirInicio();

        Assert.Equal(-1, indice);
        Assert.Equal(Tema.Claro, Assert.Single(consola.TemasGuardados));
        Assert.Contains("  [OK] Tema: claro\n", consola.Salida);
        Assert.Contains("Tema: claro", consola.Salida);
        Assert.Equal(2, Ocurrencias(consola.Salida, "1. Iniciar sesión"));
        Assert.EndsWith(Opcion, consola.Salida);
    }

    [Fact]
    public void UnaOpcionInvalidaSeInformaYSeVuelveAPedir()
    {
        using var consola = new ConsolaFalsa("x", "7", "", "1");

        int indice = new AutenticacionVista().ElegirInicio();

        Assert.Equal(0, indice);
        Assert.Equal(InicioPanel + "\n" + Opcion
            + "  [!] Opción inválida\n" + Opcion
            + "  [!] Opción inválida\n" + Opcion
            + "  [!] Opción inválida\n" + Opcion, consola.Salida);
    }

    [Fact]
    public void ElMenuMuestraLaTarjetaDelEmpleadoLasCuatroOperacionesElTemaYCerrarSesion()
    {
        using var consola = new ConsolaFalsa("3");

        int indice = new MenuVista().ElegirOperacion("¡Hola de nuevo Carlos Alberto Romero!");

        Assert.Equal(2, indice);
        Assert.Equal(SesionPanel + "\n" + MenuPanel + "\n" + Opcion, consola.Salida);
    }

    [Fact]
    public void ElMenuCambiaElTemaYVuelveADibujarLaPantallaSinElegirOperacion()
    {
        using var consola = new ConsolaFalsa("5", "1");

        int indice = new MenuVista().ElegirOperacion("¡Hola de nuevo Carlos Alberto Romero!");

        Assert.Equal(0, indice);
        Assert.Equal(Tema.Claro, Assert.Single(consola.TemasGuardados));
        Assert.Contains("  [OK] Tema: claro\n", consola.Salida);
        Assert.Contains(SesionPanel, consola.Salida);
        Assert.Equal(2, Ocurrencias(consola.Salida, "1. Depósito"));
        Assert.EndsWith(MenuPanel + "\n" + Opcion, consola.Salida);
    }

    [Fact]
    public void PausarEscribeElIndicadorYElTextoSinSaltoDeLineaYEsperaEnter()
    {
        using var consola = new ConsolaFalsa("");

        new CuentaVista().Pausar();

        Assert.Equal("  > Presione Enter para continuar ", consola.Salida);
    }

    [Fact]
    public void PausarConLaEntradaCerradaLanzaFinDeFlujo()
    {
        using var consola = new ConsolaFalsa();

        Assert.Throws<EndOfStreamException>(() => new CuentaVista().Pausar());
    }

    [Fact]
    public void ElResultadoEsUnaFichaVerdeConLasEtiquetasAlineadas()
    {
        using var consola = new ConsolaFalsa();

        new CuentaVista().MostrarResultado("Depósito realizado correctamente",
            ["Cuenta: 00100001", "Importe: $100.50", "Saldo anterior: $6,900.00", "Saldo nuevo: $7,000.50",
                "N.º de movimiento: 8"]);

        Assert.Equal("\n" + FichaDeposito + "\n", consola.Salida);
    }

    [Fact]
    public void LaTablaAlineaLasColumnasAlContenidoYElImporteALaDerecha()
    {
        using var consola = new ConsolaFalsa();

        new MovimientoVista().MostrarMovimientos("Movimientos de la cuenta X", "2 movimiento(s)",
            ["N.º", "Fecha", "Tipo", "Acción", "Importe", "Empleado"],
            [
                new[] { "8", "15/01/2026", "DEP", "Ingreso", "$100.00", "Carlos Romero" },
                new[] { "16", "16/01/2026", "RET", "Salida", "$7,000.00", "Carlos Romero" }
            ], 4);

        Assert.Equal("\n| Movimientos de la cuenta X\n  2 movimiento(s)\n" + TablaMovimientos + "\n\n",
            consola.Salida);
    }

    [Fact]
    public void LaTablaNoDejaEspaciosFinalesDeCadaLineaYAdmiteFilasCortas()
    {
        using var consola = new ConsolaFalsa();

        new MovimientoVista().MostrarMovimientos("E", "C", ["A", "B"], [new[] { "x", "yyy" }, new[] { "zz", "w" }],
            -1);

        Assert.Equal("\n| E\n  C\n" + TablaMinima + "\n\n", consola.Salida);
        foreach (string linea in consola.Salida.Split('\n'))
        {
            Assert.Equal(linea.TrimEnd(), linea);
        }
    }

    [Fact]
    public void LaPortadaDibujaElMonogramaYLaIdentidadDelGrupo8()
    {
        using var consola = new ConsolaFalsa();

        new AutenticacionVista().MostrarPortada();

        Assert.Equal(PortadaPanel + "\n", consola.Salida);
        Assert.Contains("EUREKABANK · GRUPO 8", consola.Salida);
        Assert.Contains("Kevin Asmal · Josué Guallichico · Juan Granda", consola.Salida);
        Assert.Contains("Tema: oscuro", consola.Salida);
    }

    [Fact]
    public void ElErrorLlevaElPrefijoQueLoDistingueDelContenido()
    {
        using var consola = new ConsolaFalsa();

        new AutenticacionVista().MostrarError("La cuenta no existe");

        Assert.Equal("  [!] La cuenta no existe\n", consola.Salida);
    }

    [Fact]
    public void LaInterfazEnTextoPlanoNoEscribeSecuenciasDeColor()
    {
        using var consola = new ConsolaFalsa("0");

        new AutenticacionVista().MostrarPortada();
        new AutenticacionVista().MostrarTitulo("Menú principal");
        new AutenticacionVista().MostrarError("fallo");

        Assert.DoesNotContain('\u001B', consola.Salida);
    }

    private static int Ocurrencias(string texto, string buscado)
    {
        int total = 0;
        for (int i = texto.IndexOf(buscado, StringComparison.Ordinal); i >= 0;
             i = texto.IndexOf(buscado, i + buscado.Length, StringComparison.Ordinal))
        {
            total++;
        }
        return total;
    }
}
