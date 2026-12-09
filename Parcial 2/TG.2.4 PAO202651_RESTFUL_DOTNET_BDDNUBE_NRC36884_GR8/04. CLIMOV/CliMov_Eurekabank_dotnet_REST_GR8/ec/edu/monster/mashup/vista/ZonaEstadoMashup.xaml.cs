using System.ComponentModel;
using ec.edu.monster.controlador;
using ec.edu.monster.vista;

namespace ec.edu.monster.mashup.vista;

/// <summary>Aviso del Mashup (S8): ocupado, error o éxito del controlador enlazado, con los colores del tema.</summary>
public partial class ZonaEstadoMashup : ContentView
{
    private ControladorBase? _controlador;

    public ZonaEstadoMashup()
    {
        InitializeComponent();
        IsVisible = false;
        Loaded += (_, _) => Tema.Cambio += Pintar;
        Unloaded += (_, _) => Tema.Cambio -= Pintar;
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
        IsVisible = estado != EstadoZona.Ninguno;
        Pintar();
    }

    private void Pintar()
    {
        EstadoZona estado = _controlador?.Estado ?? EstadoZona.Ninguno;
        Panel.Stroke = Tema.Color(estado switch
        {
            EstadoZona.Error => "Error",
            EstadoZona.Exito => "Exito",
            _ => "Borde"
        });
    }
}
