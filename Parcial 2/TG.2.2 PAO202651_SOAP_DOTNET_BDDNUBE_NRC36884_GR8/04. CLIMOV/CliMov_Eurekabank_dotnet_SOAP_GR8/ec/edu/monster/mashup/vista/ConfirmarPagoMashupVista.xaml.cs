using ec.edu.monster.mashup.controlador;

namespace ec.edu.monster.mashup.vista;

public partial class ConfirmarPagoMashupVista : ContentView
{
    public ConfirmarPagoMashupVista(ConfirmarPagoMashupControlador controlador)
    {
        InitializeComponent();
        BindingContext = controlador;
    }
}
