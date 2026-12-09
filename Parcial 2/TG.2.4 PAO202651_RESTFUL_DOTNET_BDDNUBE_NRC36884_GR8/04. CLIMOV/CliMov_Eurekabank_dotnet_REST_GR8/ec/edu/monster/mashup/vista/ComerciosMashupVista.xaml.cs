using ec.edu.monster.mashup.controlador;

namespace ec.edu.monster.mashup.vista;

public partial class ComerciosMashupVista : ContentView
{
    public ComerciosMashupVista(ComerciosMashupControlador controlador)
    {
        InitializeComponent();
        BindingContext = controlador;
    }
}
