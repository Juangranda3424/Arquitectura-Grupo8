using ec.edu.monster.mashup.controlador;
using Microsoft.Maui.Controls.Shapes;

namespace ec.edu.monster.mashup.vista;

/// <summary>Panel: un botón grande por módulo, con el ícono sobre el título y la descripción.</summary>
public partial class PanelMashupVista : ContentView
{
    private readonly Action<PantallaMashup> _alElegir;

    public PanelMashupVista(PanelMashupControlador controlador, Action<PantallaMashup> alElegir)
    {
        InitializeComponent();
        _alElegir = alElegir;
        BindingContext = controlador;
        controlador.PropertyChanged += (_, e) =>
        {
            if (e.PropertyName == nameof(PanelMashupControlador.Opciones))
            {
                Dibujar(controlador.Opciones);
            }
        };
        Dibujar(controlador.Opciones);
    }

    private void Dibujar(IReadOnlyList<OpcionMashup> opciones)
    {
        Opciones.Clear();
        foreach (OpcionMashup opcion in opciones)
        {
            var contenido = new VerticalStackLayout { Spacing = 6 };
            contenido.Add(new Image { Source = opcion.Icono, HeightRequest = 32, WidthRequest = 32 });
            contenido.Add(Rotulo(opcion.Titulo, 18, FontAttributes.Bold));
            contenido.Add(Rotulo(opcion.Descripcion, 14, FontAttributes.None));
            var boton = new Border
            {
                BackgroundColor = (Color)Application.Current!.Resources["MPrimario"],
                StrokeThickness = 0,
                StrokeShape = new RoundRectangle { CornerRadius = 8 },
                Padding = 16,
                Content = contenido
            };
            var toque = new TapGestureRecognizer();
            toque.Tapped += (_, _) => _alElegir(opcion.Destino);
            boton.GestureRecognizers.Add(toque);
            SemanticProperties.SetDescription(boton, opcion.Titulo);
            Opciones.Add(boton);
        }
    }

    private static Label Rotulo(string texto, double tamano, FontAttributes atributos) => new()
    {
        Text = texto,
        FontSize = tamano,
        FontAttributes = atributos,
        TextColor = Colors.White,
        HorizontalTextAlignment = TextAlignment.Center
    };
}
