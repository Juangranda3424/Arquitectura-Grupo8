using System.Windows;
using System.Windows.Controls;

namespace ec.edu.monster.vista;

/// <summary>
/// Logotipo de la marca: el monograma "E" vectorial sobre el degradado índigo → violeta del tema (grupo 8, §S8).
/// Lo usan la barra lateral y la portada del acceso; el tamaño lo decide quien lo coloca.
/// </summary>
public partial class Logotipo : UserControl
{
    public static readonly DependencyProperty TamanoProperty = DependencyProperty.Register(
        nameof(Tamano), typeof(double), typeof(Logotipo), new PropertyMetadata(44d));

    public Logotipo()
    {
        InitializeComponent();
    }

    /// <summary>Lado del cuadrado del logotipo, en unidades de la ventana.</summary>
    public double Tamano
    {
        get => (double)GetValue(TamanoProperty);
        set => SetValue(TamanoProperty, value);
    }
}
