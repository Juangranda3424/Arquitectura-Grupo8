using ec.edu.monster.controlador;

namespace ec.edu.monster.vista;

/// <summary>
/// Pantalla de acceso. Pasiva: el controlador es su <c>BindingContext</c>; solo lleva el foco y oculta el teclado al
/// enviar para que la zona de estado quede visible.
/// </summary>
public partial class LoginVista : ContentView
{
    public LoginVista(AutenticacionControlador controlador)
    {
        InitializeComponent();
        BindingContext = controlador;
        controlador.FocoSolicitado += campo =>
        {
            if (campo == AutenticacionControlador.CampoClave)
            {
                Clave.Enfocar();
            }
            else
            {
                Usuario.Enfocar();
            }
        };
        controlador.PropertyChanged += (_, e) =>
        {
            if (e.PropertyName == nameof(ControladorBase.Ocupado) && controlador.Ocupado)
            {
                Usuario.Desenfocar();
                Clave.Desenfocar();
            }
        };
    }
}
