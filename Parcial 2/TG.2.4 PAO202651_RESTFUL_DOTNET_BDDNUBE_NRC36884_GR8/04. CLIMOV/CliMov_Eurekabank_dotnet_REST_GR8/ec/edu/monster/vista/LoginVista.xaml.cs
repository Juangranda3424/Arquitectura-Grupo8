using ec.edu.monster.controlador;

namespace ec.edu.monster.vista;

/// <summary>
/// Pantalla de acceso. Pasiva: el controlador es su <c>BindingContext</c>; solo lleva el foco, oculta el teclado al
/// enviar (para que la zona de estado quede visible) y reparte el panel de marca y el formulario según el ancho (S8).
/// </summary>
public partial class LoginVista : ContentView
{
    /// <summary>A partir de este ancho el acceso va en dos columnas.</summary>
    private const double AnchoPartido = 780;

    public LoginVista(AutenticacionControlador controlador)
    {
        InitializeComponent();
        BindingContext = controlador;
        controlador.FocoSolicitado += campo =>
        {
            if (campo == AutenticacionControlador.CampoClave)
            {
                Clave.Enfocar();
            }
            else
            {
                Usuario.Enfocar();
            }
        };
        controlador.PropertyChanged += (_, e) =>
        {
            if (e.PropertyName == nameof(ControladorBase.Ocupado) && controlador.Ocupado)
            {
                Usuario.Desenfocar();
                Clave.Desenfocar();
            }
        };
        SizeChanged += (_, _) => AjustarDisposicion();
    }

    /// <summary>Dos columnas (marca · formulario) en pantalla ancha; una sola, marca arriba, en la angosta.</summary>
    private void AjustarDisposicion()
    {
        bool partido = Width <= 0 || Width >= AnchoPartido;
        if (partido)
        {
            Grid.SetRow(PanelMarca, 0);
            Grid.SetColumn(PanelMarca, 0);
            Grid.SetRowSpan(PanelMarca, 2);
            Grid.SetColumnSpan(PanelMarca, 1);
            Grid.SetRow(PanelFormulario, 0);
            Grid.SetColumn(PanelFormulario, 1);
            Grid.SetRowSpan(PanelFormulario, 2);
            Grid.SetColumnSpan(PanelFormulario, 1);
            PanelMarca.Padding = new Thickness(32);
            PanelFormulario.Margin = new Thickness(0);
            PanelFormulario.VerticalOptions = LayoutOptions.Center;
            return;
        }
        Grid.SetRow(PanelMarca, 0);
        Grid.SetColumn(PanelMarca, 0);
        Grid.SetRowSpan(PanelMarca, 1);
        Grid.SetColumnSpan(PanelMarca, 2);
        Grid.SetRow(PanelFormulario, 1);
        Grid.SetColumn(PanelFormulario, 0);
        Grid.SetRowSpan(PanelFormulario, 1);
        Grid.SetColumnSpan(PanelFormulario, 2);
        PanelMarca.Padding = new Thickness(20);
        PanelFormulario.Margin = new Thickness(0);
        PanelFormulario.VerticalOptions = LayoutOptions.Start;
    }
}
