using System.Windows.Input;
using ec.edu.monster.servicios;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>
/// Transferencia. Valida vacíos en el orden de la pantalla (origen, destino, importe), llama sin bloquear la interfaz y
/// muestra el éxito con las dos tarjetas: el origen como salida y el destino como ingreso.
/// </summary>
public class TransferenciaControlador : ControladorBase
{
    public const string CampoOrigen = "Origen";
    public const string CampoDestino = "Destino";
    public const string CampoImporte = "Importe";

    private static readonly IReadOnlyList<DatosMovimiento> SinTarjetas = [];

    private readonly CuentaServicio _servicio;
    private readonly Action _alCancelar;
    private string _origen = "";
    private string _destino = "";
    private string _importe = "";
    private bool _origenInvalido;
    private bool _destinoInvalido;
    private bool _importeInvalido;
    private IReadOnlyList<DatosMovimiento> _tarjetas = SinTarjetas;

    public TransferenciaControlador(CuentaServicio servicio, Action alCancelar, Action alSesionNoValida)
        : base(alSesionNoValida)
    {
        _servicio = servicio;
        _alCancelar = alCancelar;
        AceptarCommand = new Comando(() => _ = AceptarAsync());
        CancelarCommand = new Comando(Cancelar);
    }

    public ICommand AceptarCommand { get; }

    public ICommand CancelarCommand { get; }

    public string Origen
    {
        get => _origen;
        set => Asignar(ref _origen, value ?? "");
    }

    public string Destino
    {
        get => _destino;
        set => Asignar(ref _destino, value ?? "");
    }

    public string Importe
    {
        get => _importe;
        set => Asignar(ref _importe, value ?? "");
    }

    public bool OrigenInvalido
    {
        get => _origenInvalido;
        private set => Asignar(ref _origenInvalido, value);
    }

    public bool DestinoInvalido
    {
        get => _destinoInvalido;
        private set => Asignar(ref _destinoInvalido, value);
    }

    public bool ImporteInvalido
    {
        get => _importeInvalido;
        private set => Asignar(ref _importeInvalido, value);
    }

    /// <summary>Las tarjetas de origen y destino, en ese orden (vacía si no hay resultado que mostrar).</summary>
    public IReadOnlyList<DatosMovimiento> Tarjetas
    {
        get => _tarjetas;
        private set => Asignar(ref _tarjetas, value);
    }

    private void Cancelar()
    {
        if (!Ocupado)
        {
            _alCancelar();
        }
    }

    public async Task AceptarAsync()
    {
        if (Ocupado)
        {
            return;
        }
        LimpiarMarcas();
        string origen = Origen.Trim();
        string destino = Destino.Trim();
        string importe = Importe.Trim();
        if (Vacio(origen))
        {
            OrigenInvalido = true;
            MostrarError(Textos.CampoObligatorio(Textos.CuentaOrigen));
            PedirFoco(CampoOrigen);
            return;
        }
        if (Vacio(destino))
        {
            DestinoInvalido = true;
            MostrarError(Textos.CampoObligatorio(Textos.CuentaDestino));
            PedirFoco(CampoDestino);
            return;
        }
        if (Vacio(importe))
        {
            ImporteInvalido = true;
            MostrarError(Textos.CampoObligatorio(Textos.Importe));
            PedirFoco(CampoImporte);
            return;
        }
        await EjecutarAsync(Textos.Procesando, () => _servicio.TransferirAsync(origen, destino, importe), r =>
        {
            MostrarExito(Textos.ExitoTransferencia);
            Tarjetas =
            [
                new DatosMovimiento(Textos.CuentaOrigen, false, r.Importe, r.SaldoAnteriorOrigen, r.SaldoNuevoOrigen,
                    r.CuentaOrigen, r.NumeroMovimientoOrigen),
                new DatosMovimiento(Textos.CuentaDestino, true, r.Importe, r.SaldoAnteriorDestino, r.SaldoNuevoDestino,
                    r.CuentaDestino, r.NumeroMovimientoDestino)
            ];
            Origen = "";
            Destino = "";
            Importe = "";
        });
    }

    protected override void LimpiarMarcas()
    {
        OrigenInvalido = false;
        DestinoInvalido = false;
        ImporteInvalido = false;
    }

    protected override void OcultarResultado() => Tarjetas = SinTarjetas;

    public override void AlMostrar()
    {
        base.AlMostrar();
        Origen = "";
        Destino = "";
        Importe = "";
    }
}
