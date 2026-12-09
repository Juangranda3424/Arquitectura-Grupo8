using System.Windows.Input;
using ec.edu.monster.controlador;
using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;
using ec.edu.monster.mashup.vista;

namespace ec.edu.monster.mashup.controlador;

/// <summary>Lectura del código QR: leer nunca paga, solo comprueba la forma y pasa a la confirmación.</summary>
public class PagoQrMashupControlador : ControladorBase
{
    private readonly Action<string> _alConfirmar;
    private string _codigo = "";

    public PagoQrMashupControlador(Action<string> alConfirmar)
    {
        _alConfirmar = alConfirmar;
        BuscarCommand = new Comando(() => Leer(Codigo));
    }

    public ICommand BuscarCommand { get; }

    public string Codigo
    {
        get => _codigo;
        set => Asignar(ref _codigo, value ?? "");
    }

    /// <summary>Recibe el contenido completo del QR o solo su token.</summary>
    public void Leer(string? texto)
    {
        string? token = TokenQr.Leer(texto);
        if (token is null)
        {
            MostrarError(TokenQr.Invalido);
        }
        else
        {
            _alConfirmar(token);
        }
    }

    public override void AlMostrar()
    {
        base.AlMostrar();
        Codigo = "";
    }
}

/// <summary>
/// Confirmación del pago. La clave de idempotencia se genera una vez al abrir y se conserva: reintentar el envío no
/// puede cobrar dos veces.
/// </summary>
public class ConfirmarPagoMashupControlador : ControladorBase
{
    private readonly MashupServicio _servicio;
    private readonly Action<string> _alPagado;
    private readonly Action<string> _alRechazado;
    private DatosComercioDto? _comercio;
    private IReadOnlyList<CuentaDto> _cuentas = [];
    private CuentaDto? _cuenta;
    private string _importe = "";
    private string _token = "";
    private string _solicitud = "";

    public ConfirmarPagoMashupControlador(MashupServicio servicio, Action<string> alPagado, Action<string> alRechazado,
        Action alCancelar, Action alSesionNoValida) : base(alSesionNoValida)
    {
        _servicio = servicio;
        _alPagado = alPagado;
        _alRechazado = alRechazado;
        ConfirmarCommand = new Comando(() => _ = PagarAsync());
        CancelarCommand = new Comando(alCancelar);
    }

    public ICommand ConfirmarCommand { get; }
    public ICommand CancelarCommand { get; }

    public DatosComercioDto? Comercio => _comercio;
    public IReadOnlyList<CuentaDto> Cuentas => _cuentas;
    public bool HayComercio => _comercio is not null;
    public bool PuedePagar => HayComercio && _cuentas.Count > 0;
    public bool SinCuentas => HayComercio && _cuentas.Count == 0;

    public CuentaDto? Cuenta
    {
        get => _cuenta;
        set => Asignar(ref _cuenta, value);
    }

    public string Importe
    {
        get => _importe;
        set => Asignar(ref _importe, value ?? "");
    }

    /// <summary>Identifica el comercio y carga las cuentas activas. Un código rechazado vuelve a la lectura.</summary>
    public async Task AbrirAsync(string token)
    {
        string? rechazo = null;
        await EjecutarAsync(TextosMashup.Consultando, async () =>
        {
            try
            {
                DatosComercioDto comercio = await _servicio.IdentificarComercioAsync(token);
                List<CuentaDto> activas = (await _servicio.CuentasAsync()).Where(c => c.Activa).ToList();
                return (datos: ((DatosComercioDto, List<CuentaDto>)?)(comercio, activas), error: (string?)null);
            }
            catch (ExcepcionServicio e) when (e.Codigo != Auth001)
            {
                return (datos: null, error: e.Message);
            }
        }, r =>
        {
            if (r.datos is var (comercio, activas))
            {
                _token = token;
                _solicitud = Guid.NewGuid().ToString();
                Publicar(comercio, activas);
            }
            else
            {
                rechazo = r.error;
            }
        });
        if (rechazo is not null)
        {
            _alRechazado(rechazo);
        }
    }

    public async Task PagarAsync()
    {
        if (!PuedePagar || Cuenta is not { } cuenta)
        {
            return;
        }
        string importe = Importe;
        await EjecutarAsync(TextosMashup.Procesando,
            () => _servicio.PagarAsync(cuenta.Id, _token, importe, _solicitud),
            pago => _alPagado(pago.Referencia));
    }

    private void Publicar(DatosComercioDto? comercio, IReadOnlyList<CuentaDto> cuentas)
    {
        _comercio = comercio;
        _cuentas = cuentas;
        foreach (string propiedad in new[]
                 { nameof(Comercio), nameof(Cuentas), nameof(HayComercio), nameof(PuedePagar), nameof(SinCuentas) })
        {
            OnPropertyChanged(propiedad);
        }
        Cuenta = cuentas.FirstOrDefault();
    }

    public override void AlMostrar()
    {
        base.AlMostrar();
        Importe = "";
        _token = "";
        _solicitud = "";
        Publicar(null, []);
    }
}

/// <summary>Comprobante: se arma solo con lo que guarda el servidor.</summary>
public class ComprobanteMashupControlador : ControladorBase
{
    private readonly MashupServicio _servicio;
    private PagoDto? _pago;

    public ComprobanteMashupControlador(MashupServicio servicio, Action alVerHistorial, Action alSesionNoValida)
        : base(alSesionNoValida)
    {
        _servicio = servicio;
        HistorialCommand = new Comando(alVerHistorial);
    }

    public ICommand HistorialCommand { get; }

    public PagoDto? Pago
    {
        get => _pago;
        private set
        {
            if (Asignar(ref _pago, value))
            {
                OnPropertyChanged(nameof(HayPago));
            }
        }
    }

    public bool HayPago => Pago is not null;

    public Task CargarAsync(string referencia) => EjecutarAsync(TextosMashup.Consultando,
        () => _servicio.ComprobanteAsync(referencia), pago => Pago = pago);

    public override void AlMostrar()
    {
        base.AlMostrar();
        Pago = null;
    }
}

/// <summary>Historial de pagos con QR del cliente.</summary>
public class HistorialPagosMashupControlador : ControladorBase
{
    private readonly MashupServicio _servicio;
    private IReadOnlyList<PagoDto> _pagos = [];
    private bool _sinPagos;

    public HistorialPagosMashupControlador(MashupServicio servicio, Action<string> alVer, Action alSesionNoValida)
        : base(alSesionNoValida)
    {
        _servicio = servicio;
        VerCommand = new Comando(parametro =>
        {
            if (parametro is PagoDto pago)
            {
                alVer(pago.Referencia);
            }
        });
    }

    public ICommand VerCommand { get; }

    public IReadOnlyList<PagoDto> Pagos
    {
        get => _pagos;
        private set => Asignar(ref _pagos, value);
    }

    public bool SinPagos
    {
        get => _sinPagos;
        private set => Asignar(ref _sinPagos, value);
    }

    public Task CargarAsync() => EjecutarAsync(TextosMashup.Consultando, _servicio.HistorialPagosAsync, pagos =>
    {
        Pagos = pagos;
        SinPagos = pagos.Count == 0;
    });

    public override void AlMostrar()
    {
        base.AlMostrar();
        Pagos = [];
        SinPagos = false;
    }
}
