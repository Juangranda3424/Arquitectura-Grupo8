using System.ComponentModel;
using System.Windows;
using System.Windows.Controls;
using ec.edu.monster.controlador;

namespace ec.edu.monster.vista;

/// <summary>
/// Pantalla de acceso. Pasiva: el controlador es su DataContext. Lo único que hace aquí es lo que XAML no enlaza: pasar
/// la clave del <c>PasswordBox</c> al controlador (y vaciarla cuando él la limpia) y llevar el foco.
/// </summary>
public partial class LoginVista : UserControl
{
    private readonly AutenticacionControlador _controlador;

    public LoginVista(AutenticacionControlador controlador)
    {
        InitializeComponent();
        _controlador = controlador;
        DataContext = controlador;
        controlador.PropertyChanged += AlCambiarControlador;
        controlador.FocoSolicitado += PedirFoco;
        Loaded += (_, _) => Usuario.Focus();
    }

    private void AlCambiarClave(object sender, RoutedEventArgs e) => _controlador.Clave = Clave.Password;

    private void AlCambiarControlador(object? sender, PropertyChangedEventArgs e)
    {
        if (e.PropertyName == nameof(AutenticacionControlador.Clave) && _controlador.Clave.Length == 0
            && Clave.Password.Length != 0)
        {
            Clave.Clear();
        }
    }

    private void PedirFoco(string campo)
    {
        if (campo == AutenticacionControlador.CampoClave)
        {
            Clave.Focus();
        }
        else
        {
            Usuario.Focus();
        }
    }
}
