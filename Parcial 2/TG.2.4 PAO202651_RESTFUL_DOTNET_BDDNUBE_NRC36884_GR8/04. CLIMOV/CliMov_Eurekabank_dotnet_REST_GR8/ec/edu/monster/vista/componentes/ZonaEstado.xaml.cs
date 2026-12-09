using System.ComponentModel;
using ec.edu.monster.controlador;

namespace ec.edu.monster.vista;

/// <summary>
/// Zona de estado (S8). Se enlaza al controlador de la pantalla (su <c>BindingContext</c>): muestra de uno en uno el
/// indicador de ocupado, un error o un éxito, según <see cref="ControladorBase.Estado"/>. Los colores se resuelven con
/// el tema que se está viendo.
/// </summary>
public partial class ZonaEstado : ContentView
{
    private ControladorBase? _controlador;

    public ZonaEstado()
    {
        InitializeComponent();
        Loaded += (_, _) => Tema.Cambio += PintarBarra;
        Unloaded += (_, _) => Tema.Cambio -= PintarBarra;
    }

    protected override void OnBindingContextChanged()
    {
        base.OnBindingContextChanged();
        if (_controlador is not null)
        {
            _controlador.PropertyChanged -= AlCambiar;
        }
        _controlador = BindingContext as ControladorBase;
        if (_controlador is not null)
        {
            _controlador.PropertyChanged += AlCambiar;
        }
        Actualizar();
    }

    private void AlCambiar(object? sender, PropertyChangedEventArgs e)
    {
        if (e.PropertyName == nameof(ControladorBase.Estado))
        {
            Actualizar();
        }
    }

    private void Actualizar()
    {
        EstadoZona estado = _controlador?.Estado ?? EstadoZona.Ninguno;
        PanelOcupado.IsVisible = estado == EstadoZona.Ocupado;
        PanelMensaje.IsVisible = estado is EstadoZona.Error or EstadoZona.Exito;
        IsVisible = estado != EstadoZona.Ninguno;
        PintarBarra();
    }

    private void PintarBarra() =>
        Barra.Color = Tema.Color(_controlador?.Estado == EstadoZona.Error ? "Error" : "Exito");
}
