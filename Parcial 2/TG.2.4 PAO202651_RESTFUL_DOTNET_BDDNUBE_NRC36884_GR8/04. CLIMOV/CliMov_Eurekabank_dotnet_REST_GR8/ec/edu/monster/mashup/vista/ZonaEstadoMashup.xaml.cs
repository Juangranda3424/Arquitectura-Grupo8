using System.ComponentModel;
using ec.edu.monster.controlador;

namespace ec.edu.monster.mashup.vista;

/// <summary>Zona de estado en la presentación clara: ocupado, error o éxito del controlador enlazado.</summary>
public partial class ZonaEstadoMashup : ContentView
{
    private ControladorBase? _controlador;

    public ZonaEstadoMashup()
    {
        InitializeComponent();
        IsVisible = false;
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
        bool ocupado = estado == EstadoZona.Ocupado;
        Indicador.IsVisible = ocupado;
        Indicador.IsRunning = ocupado;
        Texto.Text = ocupado ? _controlador?.TextoOcupado : _controlador?.Mensaje;
        string color = estado switch
        {
            EstadoZona.Error => "MError",
            EstadoZona.Exito => "MExito",
            _ => "MBorde"
        };
        Panel.Stroke = (Color)Application.Current!.Resources[color];
        IsVisible = estado != EstadoZona.Ninguno;
    }
}
