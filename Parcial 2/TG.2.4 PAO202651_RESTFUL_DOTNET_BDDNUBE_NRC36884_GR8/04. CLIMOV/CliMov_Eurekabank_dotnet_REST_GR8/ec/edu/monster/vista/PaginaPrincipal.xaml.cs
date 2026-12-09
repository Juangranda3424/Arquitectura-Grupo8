namespace ec.edu.monster.vista;

/// <summary>
/// Página que aloja la pantalla actual (S8). No tiene lógica de negocio: coloca la vista pedida, resalta la pantalla en
/// la barra lateral (fija en pantalla ancha, cajón en la angosta), cambia el tema claro/oscuro y centra en vertical las
/// pantallas cortas (la lista de movimientos va arriba).
/// </summary>
public partial class PaginaPrincipal : ContentPage
{
    /// <summary>A partir de este ancho la barra lateral queda fija; por debajo se abre como cajón.</summary>
    private const double AnchoMinimoBarra = 900;

    private Pantalla _pantalla = Pantalla.Login;
    private bool _ancha = true;

    public PaginaPrincipal()
    {
        InitializeComponent();
        Desplazamiento.SizeChanged += (_, _) => AjustarAlto();
        SizeChanged += (_, _) => AjustarDisposicion();
        BarraAncha.NavegacionSolicitada += Elegir;
        BarraCajon.NavegacionSolicitada += Elegir;
        BarraAncha.MashupSolicitado += AbrirMashup;
        BarraCajon.MashupSolicitado += AbrirMashup;
        BarraAncha.CerrarSesionSolicitada += CerrarSesion;
        BarraCajon.CerrarSesionSolicitada += CerrarSesion;
    }

    /// <summary>Se eligió otra pantalla en la navegación lateral.</summary>
    public event Action<Pantalla>? NavegacionSolicitada;

    /// <summary>Se eligió el módulo Mashup en la navegación lateral.</summary>
    public event Action? MashupSolicitado;

    /// <summary>Se eligió «Cerrar sesión» en la navegación lateral.</summary>
    public event Action? CerrarSesionSolicitada;

    protected override void OnAppearing()
    {
        base.OnAppearing();
        Tema.Cambio += ActualizarTema;
        ActualizarTema();
    }

    protected override void OnDisappearing()
    {
        base.OnDisappearing();
        Tema.Cambio -= ActualizarTema;
    }

    public void Mostrar(Pantalla pantalla, View vista)
    {
        _pantalla = pantalla;
        Contenedor.VerticalOptions = pantalla.VaArriba() ? LayoutOptions.Start : LayoutOptions.Center;
        Contenedor.Content = vista;
        TituloPantalla.Text = Titulo(pantalla);
        BarraAncha.Marcar(pantalla);
        BarraCajon.Marcar(pantalla);
        CerrarCajon();
        AjustarDisposicion();
        Desplazamiento.ScrollToAsync(0, 0, false);
    }

    private static string Titulo(Pantalla pantalla) => pantalla switch
    {
        Pantalla.Menu => Textos.TituloMenu,
        Pantalla.Deposito => Textos.TituloDeposito,
        Pantalla.Retiro => Textos.TituloRetiro,
        Pantalla.Transferencia => Textos.TituloTransferencia,
        Pantalla.Movimientos => Textos.TituloMovimientos,
        _ => Textos.TituloLogin
    };

    /// <summary>La navegación solo existe con sesión abierta: en el acceso no hay barra lateral.</summary>
    private void AjustarDisposicion()
    {
        if (Width > 0)
        {
            _ancha = Width >= AnchoMinimoBarra;
        }
        bool acceso = _pantalla.EsAcceso();
        BarraAncha.IsVisible = _ancha && !acceso;
        BotonCajon.IsVisible = !_ancha && !acceso;
        if (_ancha)
        {
            CerrarCajon();
        }
        Marco.Padding = _ancha ? new Thickness(28, 24) : new Thickness(16, 14);
    }

    private void AjustarAlto()
    {
        if (Desplazamiento.Height > 0)
        {
            Marco.MinimumHeightRequest = Desplazamiento.Height;
        }
    }

    private void ActualizarTema() => BotonTema.Text = Tema.EsOscuro ? "☀" : "☾";

    private void AlCambiarTema(object? sender, EventArgs e)
    {
        Tema.Alternar();
        ActualizarTema();
    }

    private void AlAbrirCajon(object? sender, EventArgs e) => CapaCajon.IsVisible = true;

    private void AlCerrarCajon(object? sender, EventArgs e) => CerrarCajon();

    private void CerrarCajon() => CapaCajon.IsVisible = false;

    private void Elegir(Pantalla pantalla)
    {
        CerrarCajon();
        NavegacionSolicitada?.Invoke(pantalla);
    }

    private void AbrirMashup()
    {
        CerrarCajon();
        MashupSolicitado?.Invoke();
    }

    private void CerrarSesion()
    {
        CerrarCajon();
        CerrarSesionSolicitada?.Invoke();
    }
}
