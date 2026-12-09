using System.Windows.Controls;
using ec.edu.monster.controlador;

namespace ec.edu.monster.vista;

/// <summary>Depósito o retiro. Pasiva: el controlador es su DataContext; solo lleva el foco.</summary>
public partial class CuentaVista : UserControl
{
    public CuentaVista(CuentaControlador controlador)
    {
        InitializeComponent();
        DataContext = controlador;
        controlador.FocoSolicitado += campo =>
        {
            if (campo == CuentaControlador.CampoImporte)
            {
                Importe.Focus();
            }
            else
            {
                Cuenta.Focus();
            }
        };
        Loaded += (_, _) => Cuenta.Focus();
    }
}
