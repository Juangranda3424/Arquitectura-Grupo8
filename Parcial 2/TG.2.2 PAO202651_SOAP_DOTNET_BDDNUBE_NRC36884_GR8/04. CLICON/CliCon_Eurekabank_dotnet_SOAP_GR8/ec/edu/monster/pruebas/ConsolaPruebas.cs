using System.Text.RegularExpressions;
using ec.edu.monster.vista;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>
/// Interfaz de consola de la identidad compartida S8: portada con el monograma y la marca del Grupo 8, recuadros de
/// ancho uniforme, menús numerados, tabla enmarcada, ficha de resultado en verde y mensajes semánticos. Las
/// transcripciones del modo de texto plano siguen fijadas en <see cref="VistaPruebas"/> y <see cref="AplicacionPruebas"/>.
/// </summary>
[Collection(ColeccionConsola.Nombre)]
public class ConsolaPruebas
{
    private const string InicioPlano = "\nEurekaBank\n----------\n  1. Iniciar sesión\n  0. Salir\nOpción: ";

    private static string SinAnsi(string texto) => Regex.Replace(texto, "\u001b\\[[0-9;]*m", "");

    private static string[] Lineas(string texto) => texto.TrimEnd('\n').Split('\n');

    [Fact]
    public void LaPortadaEnColorLlevaElMonogramaLaMarcaYLaIdentidadDelGrupo()
    {
        using var consola = new ConsolaFalsa(true);
        Consola.FijarTema(Tema.Oscuro);

        new AutenticacionVista().MostrarPortada();

        string texto = SinAnsi(consola.Salida);
        Assert.Contains("▟▀▀▀▀▀▀▙", texto);
        Assert.Contains(Textos.MarcaCabecera, texto);
        Assert.Contains(Textos.Subtitulo, texto);
        Assert.Contains("Kevin Asmal", texto);
        Assert.Contains("Juan Granda", texto);
        Assert.Contains("Tema: oscuro", texto);
        Assert.Contains("Escriba /tema", texto);
        Assert.DoesNotContain("_____", texto);
        Assert.Contains("\u001b[38;2;", consola.Salida);
    }

    [Fact]
    public void LasCajasTienenTodasSusLineasDelMismoAncho()
    {
        using var consola = new ConsolaFalsa(true);

        Consola.Panel("Menú principal", new List<Consola.Celda>
        {
            Consola.Celda.De("1. Depósito"),
            Consola.Celda.Con("0. Cerrar sesión", Consola.Codigo(RolColor.Apagado)),
            Consola.Celda.De("")
        });

        string[] lineas = Lineas(SinAnsi(consola.Salida));
        Assert.Equal(5, lineas.Length);
        Assert.All(lineas, linea => Assert.Equal(lineas[0].Length, linea.Length));
        Assert.StartsWith("╭ Menú principal ─", lineas[0]);
        Assert.EndsWith("╮", lineas[0]);
        Assert.StartsWith("╰", lineas[^1]);
        Assert.EndsWith("╯", lineas[^1]);
    }

    [Fact]
    public void ElMenuEnColorNumeraLasOpcionesYConservaLasCuatroOperaciones()
    {
        using var consola = new ConsolaFalsa(true, "3");

        int indice = new MenuVista().ElegirOperacion("¡Hola de nuevo Carlos Alberto Romero!");

        Assert.Equal(2, indice);
        string texto = SinAnsi(consola.Salida);
        Assert.Contains("Menú principal", texto);
        Assert.Contains(Textos.SesionActiva, texto);
        Assert.Contains("¡Hola de nuevo Carlos Alberto Romero!", texto);
        Assert.Contains("1. Depósito", texto);
        Assert.Contains("2. Retiro", texto);
        Assert.Contains("3. Transferencia", texto);
        Assert.Contains("4. Consultar movimientos", texto);
        Assert.Contains("5. " + Textos.OpcionTema, texto);
        Assert.Contains("0. Cerrar sesión", texto);
        Assert.Contains("Escriba el número", texto);
    }

    [Fact]
    public void ElComandoTemaAlternaElTemaSinPerderElDatoPedido()
    {
        string carpeta = Path.Combine(Path.GetTempPath(), "eurekabank-tema-" + Guid.NewGuid().ToString("N"));
        Temas.ArchivoForzado = Path.Combine(carpeta, "tema-clicon.txt");
        try
        {
            using var consola = new ConsolaFalsa(true, "/tema", "cromero");
            Consola.FijarTema(Tema.Oscuro);

            string valor = new AutenticacionVista().PedirUsuario();

            Assert.Equal("cromero", valor);
            Assert.Equal(Tema.Claro, Consola.TemaActual);
            Assert.Contains("Tema: claro", SinAnsi(consola.Salida));
            Assert.EndsWith(Textos.Usuario + ": ", SinAnsi(consola.Salida));
        }
        finally
        {
            Temas.ArchivoForzado = null;
            if (Directory.Exists(carpeta))
            {
                Directory.Delete(carpeta, recursive: true);
            }
        }
    }

    [Fact]
    public void ElModoPlanoNoEscribeSecuenciasAnsiYConservaLaTranscripcion()
    {
        using var consola = new ConsolaFalsa("1");

        int indice = new AutenticacionVista().ElegirInicio();

        Assert.Equal(0, indice);
        Assert.Equal(InicioPlano, consola.Salida);
        Assert.DoesNotContain("\u001b[", consola.Salida);
    }

    [Fact]
    public void LaTablaEnColorEnmarcaAlineaYDestacaLaAccion()
    {
        using var consola = new ConsolaFalsa(true);
        Consola.FijarTema(Tema.Oscuro);

        new MovimientoVista().MostrarMovimientos("Movimientos de la cuenta 00200001", "2 movimiento(s)",
            ["N.º", "Fecha", "Acción", "Importe"],
            [new[] { "8", "12/01/2026", "Ingreso", "$100.00" }, new[] { "16", "13/01/2026", "Salida", "$7,000.00" }],
            3);

        string texto = SinAnsi(consola.Salida);
        Assert.Contains("Movimientos de la cuenta 00200001", texto);
        Assert.Contains("2 movimiento(s)", texto);
        Assert.Contains(" Ingreso ", texto);
        Assert.Contains(" Salida ", texto);
        string[] filas = Lineas(texto).Where(linea => linea.StartsWith("│", StringComparison.Ordinal)).ToArray();
        Assert.Equal(3, filas.Length);
        Assert.All(filas, fila => Assert.Equal(filas[0].Length, fila.Length));
        Assert.Contains("\u001b[38;2;16;185;129m", consola.Salida);
        Assert.Contains("\u001b[38;2;239;68;68m", consola.Salida);
    }

    [Fact]
    public void ElResultadoEnColorSeMuestraComoFichaConLasEtiquetasAlineadas()
    {
        using var consola = new ConsolaFalsa(true);
        Consola.FijarTema(Tema.Oscuro);

        new CuentaVista().MostrarResultado("Depósito realizado correctamente",
            ["Cuenta: 00100001", "Importe: $100.50", "  Saldo anterior: $6,900.00", "", "N.º de movimiento: 8"]);

        string texto = SinAnsi(consola.Salida);
        Assert.Contains("Depósito realizado correctamente", texto);
        Assert.Contains("Cuenta:", texto);
        Assert.Contains("Saldo anterior:", texto);
        Assert.Contains("N.º de movimiento:", texto);
        string[] filas = Lineas(texto).Where(linea => linea.StartsWith("│", StringComparison.Ordinal)).ToArray();
        Assert.Equal(5, filas.Length);
        Assert.All(filas, fila => Assert.Equal(filas[0].Length, fila.Length));
    }

    [Fact]
    public void ElErrorEnColorVaSinElPrefijoDeTextoPlanoYConElSimboloDeError()
    {
        using var consola = new ConsolaFalsa(true);

        new AutenticacionVista().MostrarError("La cuenta no existe");

        string texto = SinAnsi(consola.Salida);
        Assert.Contains("La cuenta no existe", texto);
        Assert.Contains("✖", texto);
        Assert.DoesNotContain("[!]", texto);
    }

    [Fact]
    public void LaPausaEnColorEscribeElTextoDelEnterSinSaltoDeLinea()
    {
        using var consola = new ConsolaFalsa(true, "");

        new CuentaVista().Pausar();

        Assert.EndsWith(Textos.PulseEnter + " ", SinAnsi(consola.Salida));
    }
}
