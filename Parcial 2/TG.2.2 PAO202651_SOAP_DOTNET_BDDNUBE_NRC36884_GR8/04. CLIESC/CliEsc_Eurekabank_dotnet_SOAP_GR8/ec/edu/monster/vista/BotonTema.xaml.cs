using System.Windows;
using System.Windows.Controls;

namespace ec.edu.monster.vista;

/// <summary>
/// Botón de modo claro/oscuro (S8). Muestra la acción disponible («Modo oscuro» cuando está en claro) y alterna el tema
/// de toda la aplicación. Se puede usar en varias pantallas a la vez: todas se actualizan con el evento
/// <see cref="Tema.Cambio"/>.
/// </summary>
public partial class BotonTema : UserControl
{
    public BotonTema()
    {
        InitializeComponent();
        Actualizar(Tema.Actual);
        Loaded += (_, _) =>
        {
            Tema.Cambio -= Actualizar;
            Tema.Cambio += Actualizar;
            Actualizar(Tema.Actual);
        };
        Unloaded += (_, _) => Tema.Cambio -= Actualizar;
    }

    private void AlCambiar(object sender, RoutedEventArgs e) => Tema.Alternar();

    private void Actualizar(ModoTema modo)
    {
        bool oscuro = modo == ModoTema.Oscuro;
        Icono.Text = oscuro ? "\u2600" : "\u263E";
        Etiqueta.Text = oscuro ? Textos.TemaClaro : Textos.TemaOscuro;
        ToolTip = Textos.AyudaTema;
    }
}
