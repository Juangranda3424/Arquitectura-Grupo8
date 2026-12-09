using System.Windows;
using System.Windows.Controls;

namespace ec.edu.monster.vista;

/// <summary>
/// Ventana única de la aplicación con dos modos: acceso (panel de marca + tarjeta del formulario) y aplicación (barra
/// lateral de navegación, cabecera con el empleado y el botón de tema, y el contenido). Solo coloca la pantalla que le
/// entregan y avisa de lo que el usuario pide (navegar o cerrar sesión); no conoce controladores ni servicios.
/// </summary>
public partial class VentanaPrincipal : Window
{
    public VentanaPrincipal()
    {
        InitializeComponent();
        Title = Textos.NombreAplicacion;
        ActualizarEmpleado(null);
    }

    /// <summary>El usuario eligió otra pantalla en la barra lateral (la aplicación decide a dónde ir).</summary>
    public event Action<Pantalla>? NavegacionSolicitada;

    /// <summary>El usuario pidió cerrar sesión desde la barra lateral.</summary>
    public event Action? CerrarSesionSolicitada;

    /// <summary>Muestra <paramref name="contenido"/> en el modo que corresponde a <paramref name="pantalla"/>.</summary>
    public void Mostrar(Pantalla pantalla, UIElement contenido)
    {
        bool acceso = pantalla.EsAcceso();
        Acceso.Visibility = acceso ? Visibility.Visible : Visibility.Collapsed;
        Aplicacion.Visibility = acceso ? Visibility.Collapsed : Visibility.Visible;

        if (acceso)
        {
            ContenidoAcceso.Content = contenido;
            DesplazamientoAcceso.ScrollToTop();
            return;
        }

        MarcarNavegacion(pantalla);
        TituloActual.Text = TituloDe(pantalla);
        SubtituloActual.Text = SubtituloDe(pantalla);

        ContenidoAplicacion.MaxWidth = pantalla.AnchoContenido();
        // Arriba y a todo el alto en la tabla de movimientos: la pantalla reparte el alto y solo su tabla se desplaza.
        // Las demás se centran en vertical y solo se desplazan si no caben.
        bool arriba = pantalla.VaArriba();
        ContenidoAplicacion.VerticalAlignment = arriba ? VerticalAlignment.Stretch : VerticalAlignment.Center;
        DesplazamientoAplicacion.VerticalScrollBarVisibility =
            arriba ? ScrollBarVisibility.Disabled : ScrollBarVisibility.Auto;
        ContenidoAplicacion.Content = contenido;
        DesplazamientoAplicacion.ScrollToTop();
    }

    /// <summary>Nombre del empleado en sesión (cabecera). Sin sesión muestra el aviso de sesión no iniciada.</summary>
    public void ActualizarEmpleado(string? nombre)
    {
        bool hay = !string.IsNullOrWhiteSpace(nombre);
        string texto = hay ? nombre!.Trim() : Textos.SinSesion;
        NombreEmpleado.Text = texto;
        InicialEmpleado.Text = hay ? texto.Substring(0, 1).ToUpperInvariant() : "E";
    }

    private void AlElegirPantalla(object sender, RoutedEventArgs e)
    {
        if (sender is FrameworkElement { Tag: string nombre } && Enum.TryParse(nombre, out Pantalla pantalla))
        {
            NavegacionSolicitada?.Invoke(pantalla);
        }
    }

    private void AlCerrarSesion(object sender, RoutedEventArgs e) => CerrarSesionSolicitada?.Invoke();

    private void MarcarNavegacion(Pantalla pantalla)
    {
        NavegacionMenu.IsChecked = pantalla == Pantalla.Menu;
        NavegacionDeposito.IsChecked = pantalla == Pantalla.Deposito;
        NavegacionRetiro.IsChecked = pantalla == Pantalla.Retiro;
        NavegacionTransferencia.IsChecked = pantalla == Pantalla.Transferencia;
        NavegacionMovimientos.IsChecked = pantalla == Pantalla.Movimientos;
    }

    private static string TituloDe(Pantalla pantalla) => pantalla switch
    {
        Pantalla.Menu => Textos.TituloMenu,
        Pantalla.Deposito => Textos.TituloDeposito,
        Pantalla.Retiro => Textos.TituloRetiro,
        Pantalla.Transferencia => Textos.TituloTransferencia,
        Pantalla.Movimientos => Textos.TituloMovimientos,
        _ => Textos.TituloLogin
    };

    private static string SubtituloDe(Pantalla pantalla) => pantalla switch
    {
        Pantalla.Menu => Textos.SubtituloMenu,
        Pantalla.Deposito => Textos.SubtituloDeposito,
        Pantalla.Retiro => Textos.SubtituloRetiro,
        Pantalla.Transferencia => Textos.SubtituloTransferencia,
        Pantalla.Movimientos => Textos.SubtituloMovimientos,
        _ => Textos.SubtituloLogin
    };
}
