using ec.edu.monster.mashup.controlador;

namespace ec.edu.monster.mashup.vista;

public partial class HistorialPagosMashupVista : ContentView
{
    public HistorialPagosMashupVista(HistorialPagosMashupControlador controlador)
    {
        InitializeComponent();
        BindingContext = controlador;
    }
}
