namespace ec.edu.monster.mashup.vista;

/// <summary>Página que aloja las pantallas del Mashup. Sin lógica: avisa lo que se tocó.</summary>
public partial class PaginaMashup : ContentPage
{
    private PantallaMashup _actual;

    public PaginaMashup()
    {
        InitializeComponent();
    }

    public event Action? VolverSolicitado;
    public event Action? CierreSolicitado;
    public event Action? SalidaSolicitada;

    public void Mostrar(PantallaMashup pantalla, View vista)
    {
        _actual = pantalla;
        Barra.IsVisible = pantalla != PantallaMashup.Login;
        BotonVolver.IsVisible = pantalla is not (PantallaMashup.Login or PantallaMashup.Panel
            or PantallaMashup.ConfirmarPago);
        bool fija = pantalla == PantallaMashup.Agencias;
        Fijo.IsVisible = fija;
        Desplazamiento.IsVisible = !fija;
        Contenedor.Content = fija ? null : vista;
        ContenedorFijo.Content = fija ? vista : null;
        Desplazamiento.ScrollToAsync(0, 0, false);
    }

    protected override void OnAppearing()
    {
        base.OnAppearing();
        IconosDeEstadoOscuros(true);
    }

    protected override void OnDisappearing()
    {
        base.OnDisappearing();
        IconosDeEstadoOscuros(false);
    }

    /// <summary>Sobre el fondo claro los íconos de las barras del sistema van oscuros; la ventanilla los usa claros.</summary>
    private static void IconosDeEstadoOscuros(bool oscuros)
    {
#if ANDROID
        var ventana = Platform.CurrentActivity?.Window;
        if (ventana is not null)
        {
            var barras = AndroidX.Core.View.WindowCompat.GetInsetsController(ventana, ventana.DecorView);
            barras.AppearanceLightStatusBars = oscuros;
            barras.AppearanceLightNavigationBars = oscuros;
        }
#endif
    }

    public void SubirAlInicio() => Desplazamiento.ScrollToAsync(0, 0, true);

    /// <summary>Botón «atrás» de Android: del acceso vuelve a la ventanilla y de un módulo al panel.</summary>
    protected override bool OnBackButtonPressed()
    {
        if (_actual == PantallaMashup.Login)
        {
            SalidaSolicitada?.Invoke();
            return true;
        }
        if (_actual == PantallaMashup.Panel)
        {
            return base.OnBackButtonPressed();
        }
        VolverSolicitado?.Invoke();
        return true;
    }

    private void AlTocarMarca(object? sender, EventArgs e) => VolverSolicitado?.Invoke();

    private void AlCerrarSesion(object? sender, EventArgs e) => CierreSolicitado?.Invoke();
}
