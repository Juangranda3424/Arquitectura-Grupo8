namespace ec.edu.monster.vista;

/// <summary>Un movimiento como tarjeta compacta, apilada con las demás (CLIENT_STYLES_DOTNET.md §5.13, §7.1).</summary>
public partial class TarjetaFila : Border
{
    public TarjetaFila()
    {
        InitializeComponent();
    }

    protected override void OnBindingContextChanged()
    {
        base.OnBindingContextChanged();
        bool hayReferencia = BindingContext is FilaMovimiento { CuentaReferencia: { } r } && !string.IsNullOrWhiteSpace(r);
        EtiquetaReferencia.IsVisible = hayReferencia;
        ValorReferencia.IsVisible = hayReferencia;
    }
}
