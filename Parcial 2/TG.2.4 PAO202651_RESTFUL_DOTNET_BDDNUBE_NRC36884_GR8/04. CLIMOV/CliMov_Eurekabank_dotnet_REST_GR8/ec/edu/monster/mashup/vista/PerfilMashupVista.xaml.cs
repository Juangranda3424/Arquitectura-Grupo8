using ec.edu.monster.mashup.controlador;

namespace ec.edu.monster.mashup.vista;

public partial class PerfilMashupVista : ContentView
{
    public PerfilMashupVista(PerfilMashupControlador controlador)
    {
        InitializeComponent();
        BindingContext = controlador;
    }
}
