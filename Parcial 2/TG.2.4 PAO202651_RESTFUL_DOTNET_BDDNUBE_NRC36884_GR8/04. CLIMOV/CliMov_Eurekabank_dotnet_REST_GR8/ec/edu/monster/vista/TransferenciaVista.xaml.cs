using ec.edu.monster.controlador;

namespace ec.edu.monster.vista;

/// <summary>Transferencia. Pasiva: el controlador es su <c>BindingContext</c>; solo lleva el foco y oculta el teclado.</summary>
public partial class TransferenciaVista : ContentView
{
    public TransferenciaVista(TransferenciaControlador controlador)
    {
        InitializeComponent();
        BindingContext = controlador;
        controlador.FocoSolicitado += campo =>
        {
            switch (campo)
            {
                case TransferenciaControlador.CampoDestino:
                    Destino.Enfocar();
                    break;
                case TransferenciaControlador.CampoImporte:
                    Importe.Enfocar();
                    break;
                default:
                    Origen.Enfocar();
                    break;
            }
        };
        controlador.PropertyChanged += (_, e) =>
        {
            if (e.PropertyName == nameof(ControladorBase.Ocupado) && controlador.Ocupado)
            {
                Origen.Desenfocar();
                Destino.Desenfocar();
                Importe.Desenfocar();
            }
        };
    }
}
