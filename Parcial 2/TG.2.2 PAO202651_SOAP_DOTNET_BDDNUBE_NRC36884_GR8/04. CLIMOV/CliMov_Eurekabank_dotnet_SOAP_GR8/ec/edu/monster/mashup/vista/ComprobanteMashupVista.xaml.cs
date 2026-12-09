using ec.edu.monster.mashup.controlador;

namespace ec.edu.monster.mashup.vista;

public partial class ComprobanteMashupVista : ContentView
{
    public ComprobanteMashupVista(ComprobanteMashupControlador controlador)
    {
        InitializeComponent();
        BindingContext = controlador;
    }
}
