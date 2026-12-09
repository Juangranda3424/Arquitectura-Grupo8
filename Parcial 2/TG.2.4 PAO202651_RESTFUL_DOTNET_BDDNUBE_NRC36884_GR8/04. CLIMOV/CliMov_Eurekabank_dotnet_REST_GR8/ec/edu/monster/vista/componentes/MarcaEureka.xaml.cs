namespace ec.edu.monster.vista;

/// <summary>Marca del Grupo 8: monograma, nombre y subtítulo (S8).</summary>
public partial class MarcaEureka : ContentView
{
    public static readonly BindableProperty SubtituloProperty = BindableProperty.Create(nameof(Subtitulo),
        typeof(string), typeof(MarcaEureka), Textos.SubtituloGrupo);

    public MarcaEureka()
    {
        InitializeComponent();
    }

    public string Subtitulo
    {
        get => (string)GetValue(SubtituloProperty);
        set => SetValue(SubtituloProperty, value);
    }
}
