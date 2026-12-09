using System.Windows.Controls;
using ec.edu.monster.controlador;

namespace ec.edu.monster.vista;

/// <summary>Transferencia. Pasiva: el controlador es su DataContext; solo lleva el foco.</summary>
public partial class TransferenciaVista : UserControl
{
    public TransferenciaVista(TransferenciaControlador controlador)
    {
        InitializeComponent();
        DataContext = controlador;
        controlador.FocoSolicitado += campo =>
        {
            TextBox destino = campo switch
            {
                TransferenciaControlador.CampoDestino => Destino,
                TransferenciaControlador.CampoImporte => Importe,
                _ => Origen
            };
            destino.Focus();
        };
        Loaded += (_, _) => Origen.Focus();
    }
}
