using ec.edu.monster.controlador;

namespace ec.edu.monster.vista;

/// <summary>Depósito y retiro. Pasiva: el controlador es su <c>BindingContext</c>; solo lleva el foco y oculta el teclado.</summary>
public partial class CuentaVista : ContentView
{
    public CuentaVista(CuentaControlador controlador)
    {
        InitializeComponent();
        BindingContext = controlador;
        controlador.FocoSolicitado += campo =>
        {
            if (campo == CuentaControlador.CampoImporte)
            {
                Importe.Enfocar();
            }
            else
            {
                Cuenta.Enfocar();
            }
        };
        controlador.PropertyChanged += (_, e) =>
        {
            if (e.PropertyName == nameof(ControladorBase.Ocupado) && controlador.Ocupado)
            {
                Cuenta.Desenfocar();
                Importe.Desenfocar();
            }
        };
    }
}
