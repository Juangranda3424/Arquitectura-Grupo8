namespace ec.edu.monster.vista;

/// <summary>
/// Barra lateral de la ventanilla (S8): marca del Grupo 8, navegación entre las pantallas y cierre de sesión. No
/// conoce los controladores: avisa qué se tocó y la página decide.
/// </summary>
public partial class BarraNavegacion : ContentView
{
    public BarraNavegacion()
    {
        InitializeComponent();
    }

    /// <summary>Se tocó una pantalla de la navegación.</summary>
    public event Action<Pantalla>? NavegacionSolicitada;

    /// <summary>Se tocó el módulo Mashup.</summary>
    public event Action? MashupSolicitado;

    /// <summary>Se tocó «Cerrar sesión».</summary>
    public event Action? CerrarSesionSolicitada;

    /// <summary>Resalta la pantalla que se está viendo.</summary>
    public void Marcar(Pantalla pantalla)
    {
        Marcar(BotonInicio, pantalla == Pantalla.Menu);
        Marcar(BotonDeposito, pantalla == Pantalla.Deposito);
        Marcar(BotonRetiro, pantalla == Pantalla.Retiro);
        Marcar(BotonTransferencia, pantalla == Pantalla.Transferencia);
        Marcar(BotonMovimientos, pantalla == Pantalla.Movimientos);
        Marcar(BotonMashup, false);
    }

    private static void Marcar(Button boton, bool activo)
    {
        string clave = activo ? "ItemNavegacionActivo" : "ItemNavegacion";
        boton.Style = (Style)Application.Current!.Resources[clave];
    }

    private void AlElegirInicio(object? sender, EventArgs e) => NavegacionSolicitada?.Invoke(Pantalla.Menu);

    private void AlElegirDeposito(object? sender, EventArgs e) => NavegacionSolicitada?.Invoke(Pantalla.Deposito);

    private void AlElegirRetiro(object? sender, EventArgs e) => NavegacionSolicitada?.Invoke(Pantalla.Retiro);

    private void AlElegirTransferencia(object? sender, EventArgs e) =>
        NavegacionSolicitada?.Invoke(Pantalla.Transferencia);

    private void AlElegirMovimientos(object? sender, EventArgs e) =>
        NavegacionSolicitada?.Invoke(Pantalla.Movimientos);

    private void AlElegirMashup(object? sender, EventArgs e) => MashupSolicitado?.Invoke();

    private void AlCerrarSesion(object? sender, EventArgs e) => CerrarSesionSolicitada?.Invoke();
}
