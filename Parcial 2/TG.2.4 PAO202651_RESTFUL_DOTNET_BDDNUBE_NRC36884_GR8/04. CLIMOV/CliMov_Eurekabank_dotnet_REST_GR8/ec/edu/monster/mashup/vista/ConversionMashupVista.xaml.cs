using ec.edu.monster.mashup.controlador;

namespace ec.edu.monster.mashup.vista;

public partial class ConversionMashupVista : ContentView
{
    public ConversionMashupVista(ConversionMashupControlador controlador)
    {
        InitializeComponent();
        BindingContext = controlador;
    }
}
