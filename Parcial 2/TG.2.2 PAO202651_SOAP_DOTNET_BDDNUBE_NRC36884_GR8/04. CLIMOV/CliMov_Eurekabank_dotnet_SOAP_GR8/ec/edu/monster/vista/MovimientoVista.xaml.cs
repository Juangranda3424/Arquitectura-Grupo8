using ec.edu.monster.controlador;

namespace ec.edu.monster.vista;

/// <summary>Consultar movimientos. Pasiva: el controlador es su <c>BindingContext</c>; solo lleva el foco y oculta el teclado.</summary>
public partial class MovimientoVista : ContentView
{
    public MovimientoVista(MovimientoControlador controlador)
    {
        InitializeComponent();
        BindingContext = controlador;
        controlador.FocoSolicitado += _ => Cuenta.Enfocar();
        controlador.PropertyChanged += (_, e) =>
        {
            if (e.PropertyName == nameof(ControladorBase.Ocupado) && controlador.Ocupado)
            {
                Cuenta.Desenfocar();
            }
        };
    }
}
