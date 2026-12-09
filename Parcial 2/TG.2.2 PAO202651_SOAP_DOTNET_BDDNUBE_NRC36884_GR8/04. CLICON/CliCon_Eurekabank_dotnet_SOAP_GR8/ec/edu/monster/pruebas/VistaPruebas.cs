using ec.edu.monster.vista;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Las vistas contra una consola simulada: se comprueba el texto exacto que ve el usuario (Anexo A de COMPARTIR_CLIENTE.md).</summary>
[Collection(ColeccionConsola.Nombre)]
public class VistaPruebas
{
    private const string Inicio = "\nEurekaBank\n----------\n  1. Iniciar sesión\n  0. Salir\nOpción: ";

    [Fact]
    public void PedirEscribeLaEtiquetaSinSaltoDeLineaYDevuelveLaEntradaRecortada()
    {
        using var consola = new ConsolaFalsa("  cromero  ");

        string valor = new AutenticacionVista().PedirUsuario();

        Assert.Equal("cromero", valor);
        Assert.Equal("Usuario: ", consola.Salida);
    }

    [Fact]
    public void ElCierreDeLaEntradaLanzaFinDeFlujoEnLugarDeGirarEnUnMenu()
    {
        using var consola = new ConsolaFalsa();

        Assert.Throws<EndOfStreamException>(() => new AutenticacionVista().PedirUsuario());
        Assert.Throws<EndOfStreamException>(() => new AutenticacionVista().ElegirInicio());
    }

    [Fact]
    public void MostrarTituloLlevaLineaEnBlancoElTituloYGuionesDelMismoLargo()
    {
        using var consola = new ConsolaFalsa();

        new AutenticacionVista().MostrarTitulo("Menú principal");

        Assert.Equal("\nMenú principal\n--------------\n", consola.Salida);
    }

    [Fact]
    public void LaPantallaDeInicioOfreceIniciarSesionYSalirConElCeroAlFinal()
    {
        using var consola = new ConsolaFalsa("1");

        int indice = new AutenticacionVista().ElegirInicio();

        Assert.Equal(0, indice);
        Assert.Equal(Inicio, consola.Salida);
    }

    [Fact]
    public void ElCeroDelInicioEsSalir()
    {
        using var consola = new ConsolaFalsa("0");

        Assert.Equal(-1, new AutenticacionVista().ElegirInicio());
    }

    [Fact]
    public void UnaOpcionInvalidaSeInformaYSeVuelveAPedir()
    {
        using var consola = new ConsolaFalsa("x", "7", "", "1");

        int indice = new AutenticacionVista().ElegirInicio();

        Assert.Equal(0, indice);
        Assert.Equal(Inicio + "[!] Opción inválida\nOpción: [!] Opción inválida\nOpción: [!] Opción inválida\nOpción: ",
            consola.Salida);
    }

    [Fact]
    public void ElMenuMuestraElSaludoLasCuatroOperacionesYCerrarSesion()
    {
        using var consola = new ConsolaFalsa("3");

        int indice = new MenuVista().ElegirOperacion("¡Hola de nuevo Carlos Alberto Romero!");

        Assert.Equal(2, indice);
        Assert.Equal("\nMenú principal\n--------------\n¡Hola de nuevo Carlos Alberto Romero!\n"
            + "  1. Depósito\n  2. Retiro\n  3. Transferencia\n  4. Consultar movimientos\n  0. Cerrar sesión\nOpción: ",
            consola.Salida);
    }

    [Fact]
    public void PausarEscribeElTextoSinSaltoDeLineaYEsperaEnter()
    {
        using var consola = new ConsolaFalsa("");

        new CuentaVista().Pausar();

        Assert.Equal("Presione Enter para continuar", consola.Salida);
    }

    [Fact]
    public void PausarConLaEntradaCerradaLanzaFinDeFlujo()
    {
        using var consola = new ConsolaFalsa();

        Assert.Throws<EndOfStreamException>(() => new CuentaVista().Pausar());
    }

    [Fact]
    public void ElResultadoLlevaLineaEnBlancoElMensajeLasLineasConDosEspaciosDeSangriaYLineaEnBlanco()
    {
        using var consola = new ConsolaFalsa();

        new CuentaVista().MostrarResultado("Depósito realizado correctamente", ["Cuenta: 00100001", "  Saldo: $1.00", ""]);

        Assert.Equal("\nDepósito realizado correctamente\n  Cuenta: 00100001\n    Saldo: $1.00\n  \n\n", consola.Salida);
    }

    [Fact]
    public void LaTablaAlineaLasColumnasAlContenidoYElImporteALaDerecha()
    {
        using var consola = new ConsolaFalsa();

        new MovimientoVista().MostrarMovimientos("Movimientos de la cuenta X", "2 movimiento(s)",
            ["N.º", "Importe"], [new[] { "8", "$100.00" }, new[] { "16", "$7,000.00" }], 1);

        Assert.Equal("\nMovimientos de la cuenta X\n2 movimiento(s)\n\n"
            + "N.º    Importe\n"
            + "--------------\n"
            + "8      $100.00\n"
            + "16   $7,000.00\n\n",
            consola.Salida);
    }

    [Fact]
    public void LaTablaEliminaLosEspaciosFinalesDeCadaLinea()
    {
        using var consola = new ConsolaFalsa();

        new MovimientoVista().MostrarMovimientos("E", "C", ["A", "B"], [new[] { "x", "yyy" }, new[] { "zz", "w" }], -1);

        Assert.Equal("\nE\nC\n\nA   B\n-----\nx   yyy\nzz  w\n\n", consola.Salida);
    }

    [Fact]
    public void LaPortadaSeImprimeConSuUltimaLineaYUnSoloSaltoFinal()
    {
        using var consola = new ConsolaFalsa();

        new AutenticacionVista().MostrarPortada();

        // La portada en texto plano es el arte ASCII seguido de la identidad del Grupo 8 (S8).
        Assert.Equal(Textos.PortadaConIdentidad + "\n", consola.Salida);
    }

    [Fact]
    public void ElErrorLlevaElPrefijoYLaPrimeraLetraSinCambios()
    {
        using var consola = new ConsolaFalsa();

        new AutenticacionVista().MostrarError("La cuenta no existe");

        Assert.Equal("[!] La cuenta no existe\n", consola.Salida);
    }
}
