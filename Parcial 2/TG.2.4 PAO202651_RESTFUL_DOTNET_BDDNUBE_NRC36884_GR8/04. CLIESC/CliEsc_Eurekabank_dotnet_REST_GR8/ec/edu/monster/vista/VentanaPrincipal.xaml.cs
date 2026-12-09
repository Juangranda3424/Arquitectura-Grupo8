using System.Windows;
using System.Windows.Controls;

namespace ec.edu.monster.vista;

/// <summary>
/// Ventana única de la aplicación con dos modos de la identidad Grupo 8: acceso (panel de marca + tarjeta del
/// formulario) y aplicación (barra lateral + encabezado + contenido). Solo coloca la pantalla que le entregan y avisa
/// lo que el usuario pide desde la barra lateral o el botón de tema; no conoce controladores ni servicios.
/// </summary>
public partial class VentanaPrincipal : Window
{
    public VentanaPrincipal()
    {
        InitializeComponent();
        Title = Textos.NombreAplicacion;
        ActualizarTema(Tema.Actual);
        Tema.Cambiado += ActualizarTema;
        Closed += (_, _) => Tema.Cambiado -= ActualizarTema;
    }

    /// <summary>La barra lateral pide ir a una pantalla; quien la escucha decide si se puede y cómo (App).</summary>
    public event Action<Pantalla>? NavegacionSolicitada;

    /// <summary>La barra lateral pide cerrar la sesión; quien la escucha la cierra (App, con el menú).</summary>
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

        TituloEncabezado.Text = TituloDe(pantalla);
        MarcarNavegacion(pantalla);
        ContenidoAplicacion.MaxWidth = pantalla.AnchoContenido();
        // Arriba y a todo el alto, sin desplazamiento externo: la pantalla reparte el alto y solo su tabla se desplaza.
        // Las demás se centran en vertical y solo se desplazan si no caben.
        bool arriba = pantalla.VaArriba();
        ContenidoAplicacion.VerticalAlignment = arriba ? VerticalAlignment.Stretch : VerticalAlignment.Center;
        DesplazamientoAplicacion.VerticalScrollBarVisibility =
            arriba ? ScrollBarVisibility.Disabled : ScrollBarVisibility.Auto;
        ContenidoAplicacion.Content = contenido;
        DesplazamientoAplicacion.ScrollToTop();
    }

    /// <summary>Rótulo del encabezado: el nombre de la pantalla que se está viendo.</summary>
    private static string TituloDe(Pantalla pantalla) => pantalla switch
    {
        Pantalla.Login => Textos.TituloLogin,
        Pantalla.Menu => Textos.TituloMenu,
        Pantalla.Deposito => Textos.TituloDeposito,
        Pantalla.Retiro => Textos.TituloRetiro,
        Pantalla.Transferencia => Textos.TituloTransferencia,
        _ => Textos.TituloMovimientos
    };

    /// <summary>Deja resaltada la opción de la barra lateral que corresponde a la pantalla mostrada.</summary>
    private void MarcarNavegacion(Pantalla pantalla)
    {
        Style normal = (Style)FindResource("NavItem");
        Style activo = (Style)FindResource("NavItemActivo");
        Button[] botones = { NavMenu, NavDeposito, NavRetiro, NavTransferencia, NavMovimientos };
        foreach (Button boton in botones)
        {
            bool esLaActual = boton.CommandParameter is Pantalla destino && destino == pantalla;
            boton.Style = esLaActual ? activo : normal;
        }
    }

    private void AlNavegar(object remitente, RoutedEventArgs e)
    {
        if (remitente is Button { CommandParameter: Pantalla destino })
        {
            NavegacionSolicitada?.Invoke(destino);
        }
    }

    private void AlCerrarSesion(object remitente, RoutedEventArgs e) => CerrarSesionSolicitada?.Invoke();

    /// <summary>Alterna claro/oscuro; el cambio se aplica a toda la aplicación y se recuerda (Tema).</summary>
    private void AlCambiarTema(object remitente, RoutedEventArgs e) => Tema.Alternar();

    /// <summary>Refresca el icono y el rótulo de los dos botones de tema (portada y encabezado).</summary>
    private void ActualizarTema(ModoTema modo)
    {
        bool oscuro = modo == ModoTema.Oscuro;
        Visibility sol = oscuro ? Visibility.Collapsed : Visibility.Visible;
        Visibility luna = oscuro ? Visibility.Visible : Visibility.Collapsed;
        string rotulo = oscuro ? Textos.ModoOscuro : Textos.ModoClaro;

        IconoSol.Visibility = sol;
        IconoLuna.Visibility = luna;
        TextoModo.Text = rotulo;

        IconoSolAcceso.Visibility = sol;
        IconoLunaAcceso.Visibility = luna;
        TextoModoAcceso.Text = rotulo;
    }
}
