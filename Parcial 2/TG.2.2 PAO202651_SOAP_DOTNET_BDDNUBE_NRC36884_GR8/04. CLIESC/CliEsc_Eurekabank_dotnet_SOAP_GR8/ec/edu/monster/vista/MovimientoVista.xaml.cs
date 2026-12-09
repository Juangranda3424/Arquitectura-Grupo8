using System.Windows.Controls;
using ec.edu.monster.controlador;

namespace ec.edu.monster.vista;

/// <summary>Consultar movimientos. Pasiva: el controlador es su DataContext; solo lleva el foco.</summary>
public partial class MovimientoVista : UserControl
{
    public MovimientoVista(MovimientoControlador controlador)
    {
        InitializeComponent();
        DataContext = controlador;
        controlador.FocoSolicitado += _ => Cuenta.Focus();
        Loaded += (_, _) => Cuenta.Focus();
    }
}
