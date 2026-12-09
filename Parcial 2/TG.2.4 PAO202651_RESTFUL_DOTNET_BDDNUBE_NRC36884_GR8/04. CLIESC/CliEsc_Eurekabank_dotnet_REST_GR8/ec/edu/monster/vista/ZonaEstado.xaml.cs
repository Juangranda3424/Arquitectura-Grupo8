using System.Windows;
using System.Windows.Controls;
using System.Windows.Media;

namespace ec.edu.monster.vista;

/// <summary>
/// Zona de estado de una pantalla (indicador de ocupado, error o éxito) de la identidad Grupo 8. El fondo de su panel
/// de mensaje lo fija la pantalla con <see cref="Fondo"/> (normalmente <c>Superficie2</c>); el color del estado —verde
/// para el éxito, rojo para el error— viene del tema y cambia solo.
/// </summary>
public partial class ZonaEstado : UserControl
{
    public static readonly DependencyProperty FondoProperty = DependencyProperty.Register(
        nameof(Fondo), typeof(Brush), typeof(ZonaEstado), new PropertyMetadata(null));

    public ZonaEstado()
    {
        InitializeComponent();
    }

    /// <summary>Fondo del panel de mensaje que elige la pantalla; el borde, la barra y el icono siguen al tema.</summary>
    public Brush? Fondo
    {
        get => (Brush?)GetValue(FondoProperty);
        set => SetValue(FondoProperty, value);
    }
}
