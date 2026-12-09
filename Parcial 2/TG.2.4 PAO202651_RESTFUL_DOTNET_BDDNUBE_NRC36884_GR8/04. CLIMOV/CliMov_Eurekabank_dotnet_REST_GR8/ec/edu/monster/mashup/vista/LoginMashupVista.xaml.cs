using ec.edu.monster.mashup.controlador;

namespace ec.edu.monster.mashup.vista;

public partial class LoginMashupVista : ContentView
{
    public LoginMashupVista(LoginMashupControlador controlador)
    {
        InitializeComponent();
        BindingContext = controlador;
    }
}
