using System.Windows.Controls;
using ec.edu.monster.controlador;

namespace ec.edu.monster.vista;

/// <summary>Menú principal. Pasivo: el controlador es su DataContext; solo lleva el foco al primer botón.</summary>
public partial class MenuVista : UserControl
{
    public MenuVista(MenuControlador controlador)
    {
        InitializeComponent();
        DataContext = controlador;
        Loaded += (_, _) => Deposito.Focus();
    }
}
