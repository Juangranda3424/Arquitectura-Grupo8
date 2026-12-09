using ec.edu.monster.mashup.controlador;

namespace ec.edu.monster.mashup.vista;

public partial class CuentasMashupVista : ContentView
{
    public CuentasMashupVista(CuentasMashupControlador controlador)
    {
        InitializeComponent();
        BindingContext = controlador;
    }
}
