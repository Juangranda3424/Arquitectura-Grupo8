using ec.edu.monster.controlador;

namespace ec.edu.monster.vista;

/// <summary>Menú principal. Pasivo: el controlador es su <c>BindingContext</c>.</summary>
public partial class MenuVista : ContentView
{
    public MenuVista(MenuControlador controlador)
    {
        InitializeComponent();
        BindingContext = controlador;
    }
}
