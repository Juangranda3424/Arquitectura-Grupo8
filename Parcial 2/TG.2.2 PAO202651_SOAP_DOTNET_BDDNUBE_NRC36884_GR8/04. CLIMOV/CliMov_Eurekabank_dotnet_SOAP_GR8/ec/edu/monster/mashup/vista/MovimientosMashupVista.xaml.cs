using ec.edu.monster.mashup.controlador;

namespace ec.edu.monster.mashup.vista;

public partial class MovimientosMashupVista : ContentView
{
    public MovimientosMashupVista(MovimientosMashupControlador controlador)
    {
        InitializeComponent();
        BindingContext = controlador;
    }
}
