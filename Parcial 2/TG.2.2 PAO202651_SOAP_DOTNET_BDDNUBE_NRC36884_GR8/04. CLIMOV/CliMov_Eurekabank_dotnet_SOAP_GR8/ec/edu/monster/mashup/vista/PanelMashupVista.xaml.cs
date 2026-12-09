using ec.edu.monster.mashup.controlador;
using Microsoft.Maui.Controls.Shapes;

namespace ec.edu.monster.mashup.vista;

/// <summary>
/// Panel: una tarjeta por módulo, con el ícono sobre el título y la descripción, sobre el degradado de la marca (S8).
/// </summary>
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
            contenido.Add(new Image { Source = opcion.Icono, HeightRequest = 30, WidthRequest = 30 });
            contenido.Add(Rotulo(opcion.Titulo, 17, FontAttributes.Bold));
            contenido.Add(Rotulo(opcion.Descripcion, 13, FontAttributes.None, 0.92));
            var boton = new Border
            {
                Background = ec.edu.monster.vista.Tema.Degradado,
                StrokeThickness = 0,
                StrokeShape = new RoundRectangle { CornerRadius = 16 },
                Padding = 18,
                Content = contenido,
                Shadow = new Shadow { Brush = new SolidColorBrush(Color.FromArgb("#4F46E5")), Offset = new Point(0, 8), Radius = 20, Opacity = 0.28f }
            };
            var toque = new TapGestureRecognizer();
            toque.Tapped += (_, _) => _alElegir(opcion.Destino);
            boton.GestureRecognizers.Add(toque);
            SemanticProperties.SetDescription(boton, opcion.Titulo);
            Opciones.Add(boton);
        }
    }

    private static Label Rotulo(string texto, double tamano, FontAttributes atributos, double opacidad = 1) => new()
    {
        Text = texto,
        FontSize = tamano,
        FontAttributes = atributos,
        TextColor = Colors.White,
        Opacity = opacidad,
        HorizontalTextAlignment = TextAlignment.Center
    };
}
