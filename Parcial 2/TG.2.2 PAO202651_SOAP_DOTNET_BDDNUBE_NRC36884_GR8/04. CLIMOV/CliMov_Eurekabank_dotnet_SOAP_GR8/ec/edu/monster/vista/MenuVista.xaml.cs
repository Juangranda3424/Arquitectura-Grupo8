using ec.edu.monster.controlador;

namespace ec.edu.monster.vista;

/// <summary>
/// Menú principal. Pasivo: el controlador es su <c>BindingContext</c>; solo reparte las cuatro tarjetas en dos columnas
/// o en una según el ancho de la pantalla (S8).
/// </summary>
public partial class MenuVista : ContentView
{
    /// <summary>A partir de este ancho las operaciones van en dos columnas.</summary>
    private const double AnchoDosColumnas = 620;

    public MenuVista(MenuControlador controlador)
    {
        InitializeComponent();
        BindingContext = controlador;
        SizeChanged += (_, _) => AjustarDisposicion();
    }

    private void AjustarDisposicion()
    {
        bool dosColumnas = Width <= 0 || Width >= AnchoDosColumnas;
        Colocar(TarjetaDeposito, 0, 0, dosColumnas);
        Colocar(TarjetaRetiro, dosColumnas ? 0 : 1, dosColumnas ? 1 : 0, dosColumnas);
        Colocar(TarjetaTransferencia, dosColumnas ? 1 : 2, 0, dosColumnas);
        Colocar(TarjetaMovimientos, dosColumnas ? 1 : 3, dosColumnas ? 1 : 0, dosColumnas);
    }

    private static void Colocar(View tarjeta, int fila, int columna, bool dosColumnas)
    {
        Grid.SetRow(tarjeta, fila);
        Grid.SetColumn(tarjeta, columna);
        Grid.SetColumnSpan(tarjeta, dosColumnas ? 1 : 2);
    }
}
