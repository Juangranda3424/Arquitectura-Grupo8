using System.Windows.Input;
using ec.edu.monster.controlador;
using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;
using ec.edu.monster.mashup.vista;

namespace ec.edu.monster.mashup.controlador;

/// <summary>Mis cuentas: se consultan al mostrar la pantalla.</summary>
public class CuentasMashupControlador : ControladorBase
{
    private readonly MashupServicio _servicio;
    private IReadOnlyList<CuentaDto> _cuentas = [];
    private bool _sinCuentas;

    public CuentasMashupControlador(MashupServicio servicio, Action<string> alVerMovimientos, Action alSesionNoValida)
        : base(alSesionNoValida)
    {
        _servicio = servicio;
        VerMovimientosCommand = new Comando(parametro =>
        {
            if (parametro is CuentaDto cuenta)
            {
                alVerMovimientos(cuenta.Id);
            }
        });
    }

    public ICommand VerMovimientosCommand { get; }

    public IReadOnlyList<CuentaDto> Cuentas
    {
        get => _cuentas;
        private set => Asignar(ref _cuentas, value);
    }

    public bool SinCuentas
    {
        get => _sinCuentas;
        private set => Asignar(ref _sinCuentas, value);
    }

    public Task CargarAsync() => EjecutarAsync(TextosMashup.Consultando, _servicio.CuentasAsync, cuentas =>
    {
        Cuentas = cuentas;
        SinCuentas = cuentas.Count == 0;
    });

    public override void AlMostrar()
    {
        base.AlMostrar();
        Cuentas = [];
        SinCuentas = false;
    }
}

/// <summary>Cuentas, cuenta consultada e historial: se publican juntos.</summary>
public record ConsultaMovimientos(IReadOnlyList<CuentaDto> Cuentas, CuentaDto? Cuenta,
    IReadOnlyList<MovimientoDto> Movimientos, bool Inexistente)
{
    public static readonly ConsultaMovimientos Vacia = new([], null, [], false);
}

/// <summary>Movimientos de una cuenta y registro de depósitos y retiros.</summary>
public class MovimientosMashupControlador : ControladorBase
{
    private readonly MashupServicio _servicio;
    private ConsultaMovimientos _datos = ConsultaMovimientos.Vacia;
    private CuentaDto? _elegida;
    private OperacionDto? _resultado;
    private bool _cargado;
    private int _tipo;
    private string _valor = "";

    public MovimientosMashupControlador(MashupServicio servicio, Action alSesionNoValida) : base(alSesionNoValida)
    {
        _servicio = servicio;
        ConsultarCommand = new Comando(() => _ = ConsultarAsync(Elegida?.Id));
        RegistrarCommand = new Comando(() => _ = RegistrarAsync());
    }

    public ICommand ConsultarCommand { get; }
    public ICommand RegistrarCommand { get; }

    public IReadOnlyList<string> Tipos { get; } = [TextosMashup.Deposito, TextosMashup.Retiro];

    public IReadOnlyList<CuentaDto> Cuentas => _datos.Cuentas;
    public CuentaDto? Cuenta => _datos.Cuenta;
    public IReadOnlyList<MovimientoDto> Movimientos => _datos.Movimientos;
    public bool Cargado => _cargado;
    public bool SinCuentas => _cargado && Cuentas.Count == 0;
    public bool HayCuentas => Cuentas.Count > 0;
    public bool HayCuenta => Cuenta is not null;
    public bool PuedeOperar => Cuenta?.Activa == true;
    public bool Inactiva => Cuenta?.Activa == false;
    public bool SinMovimientos => HayCuenta && Movimientos.Count == 0;

    /// <summary>La cuenta marcada en la lista desplegable (todavía puede no estar consultada).</summary>
    public CuentaDto? Elegida
    {
        get => _elegida;
        set => Asignar(ref _elegida, value);
    }

    /// <summary>0 depósito, 1 retiro.</summary>
    public int Tipo
    {
        get => _tipo;
        set => Asignar(ref _tipo, value);
    }

    public string Valor
    {
        get => _valor;
        set => Asignar(ref _valor, value ?? "");
    }

    public OperacionDto? Resultado
    {
        get => _resultado;
        private set
        {
            if (Asignar(ref _resultado, value))
            {
                OnPropertyChanged(nameof(HayResultado));
            }
        }
    }

    public bool HayResultado => Resultado is not null;

    /// <summary>Muestra la cuenta indicada; sin ella, la primera del cliente.</summary>
    public Task ConsultarAsync(string? idCuenta) =>
        EjecutarAsync(TextosMashup.Consultando, () => LeerAsync(idCuenta), Publicar);

    public async Task RegistrarAsync()
    {
        if (Cuenta is not { Activa: true } cuenta)
        {
            return;
        }
        bool deposito = Tipo == 0;
        string valor = Valor;
        await EjecutarAsync(TextosMashup.Procesando, async () =>
        {
            OperacionDto operacion = await _servicio.OperarAsync(cuenta.Id, deposito, valor);
            // La operación ya quedó registrada: si la relectura falla no debe parecer que no se hizo.
            try
            {
                return (operacion, datos: (ConsultaMovimientos?)await LeerAsync(cuenta.Id), error: (string?)null);
            }
            catch (ExcepcionServicio e)
            {
                return (operacion, datos: null, error: e.Message);
            }
        }, r =>
        {
            Valor = "";
            if (r.datos is not null)
            {
                Publicar(r.datos);
            }
            else
            {
                MostrarError(r.error!);
            }
            Resultado = r.operacion;
        });
    }

    private async Task<ConsultaMovimientos> LeerAsync(string? idCuenta)
    {
        List<CuentaDto> cuentas = await _servicio.CuentasAsync();
        CuentaDto? cuenta = idCuenta is null ? cuentas.FirstOrDefault() : cuentas.FirstOrDefault(c => c.Id == idCuenta);
        List<MovimientoDto> movimientos = cuenta is null ? [] : await _servicio.MovimientosAsync(cuenta.Id);
        return new(cuentas, cuenta, movimientos, idCuenta is not null && cuenta is null);
    }

    private void Publicar(ConsultaMovimientos datos)
    {
        _datos = datos;
        _cargado = true;
        Refrescar();
        Elegida = datos.Cuenta ?? datos.Cuentas.FirstOrDefault();
        if (datos.Inexistente)
        {
            MostrarError(TextosMashup.CuentaNoExiste);
        }
    }

    private void Refrescar()
    {
        foreach (string propiedad in new[]
                 {
                     nameof(Cuentas), nameof(Cuenta), nameof(Movimientos), nameof(Cargado), nameof(SinCuentas),
                     nameof(HayCuentas), nameof(HayCuenta), nameof(PuedeOperar), nameof(Inactiva),
                     nameof(SinMovimientos)
                 })
        {
            OnPropertyChanged(propiedad);
        }
    }

    protected override void OcultarResultado() => Resultado = null;

    public override void AlMostrar()
    {
        base.AlMostrar();
        _datos = ConsultaMovimientos.Vacia;
        _cargado = false;
        Elegida = null;
        Tipo = 0;
        Valor = "";
        Refrescar();
    }
}

/// <summary>Conversión monetaria: solo consulta, nunca cambia saldos.</summary>
public class ConversionMashupControlador : ControladorBase
{
    private readonly MashupServicio _servicio;
    private IReadOnlyList<CuentaDto> _cuentas = [];
    private CuentaDto? _cuenta;
    private CuentaDto? _consultada;
    private ConversionDto? _conversion;
    private string _destinoCuenta = "EUR";
    private string _importe = "";
    private string _origen = "USD";
    private string _destino = "EUR";

    public ConversionMashupControlador(MashupServicio servicio, Action alSesionNoValida) : base(alSesionNoValida)
    {
        _servicio = servicio;
        ConvertirCuentaCommand = new Comando(() => _ = ConvertirCuentaAsync());
        ConvertirImporteCommand = new Comando(() => _ = ConvertirImporteAsync());
    }

    public ICommand ConvertirCuentaCommand { get; }
    public ICommand ConvertirImporteCommand { get; }

    public IReadOnlyList<string> Monedas { get; } =
        ["USD", "EUR", "GBP", "JPY", "CHF", "CAD", "MXN", "COP", "PEN", "BRL", "CNY"];

    public IReadOnlyList<CuentaDto> Cuentas
    {
        get => _cuentas;
        private set
        {
            if (Asignar(ref _cuentas, value))
            {
                OnPropertyChanged(nameof(HayCuentas));
            }
        }
    }

    public bool HayCuentas => Cuentas.Count > 0;

    public CuentaDto? Cuenta
    {
        get => _cuenta;
        set => Asignar(ref _cuenta, value);
    }

    public string DestinoCuenta
    {
        get => _destinoCuenta;
        set => Asignar(ref _destinoCuenta, value ?? _destinoCuenta);
    }

    public string Importe
    {
        get => _importe;
        set => Asignar(ref _importe, value ?? "");
    }

    public string Origen
    {
        get => _origen;
        set => Asignar(ref _origen, value ?? _origen);
    }

    public string Destino
    {
        get => _destino;
        set => Asignar(ref _destino, value ?? _destino);
    }

    public ConversionDto? Conversion => _conversion;
    public bool HayPanel => _consultada is not null || _conversion is not null;
    public bool HayConversion => _conversion is not null;
    public bool HaySaldo => _consultada is not null;
    public string SaldoDe => _consultada is null ? "" : "Saldo de la cuenta " + _consultada.Numero;
    public string Saldo => _consultada?.SaldoCompleto ?? "";
    public string Equivale => _conversion is null ? "" : _conversion.ImporteTexto + " equivale a";
    public string Tasa => _conversion is null ? "" : _conversion.TasaTexto;

    public string PieTasa => _conversion is null ? ""
        : _conversion.FechaTexto is null ? TextosMashup.MismaMoneda : "Tasa de referencia del " + _conversion.FechaTexto;

    public Task CargarAsync() => EjecutarAsync(TextosMashup.Consultando, _servicio.CuentasAsync, cuentas =>
    {
        Cuentas = cuentas;
        Cuenta = cuentas.FirstOrDefault();
    });

    public async Task ConvertirCuentaAsync()
    {
        if (Cuenta is not { } cuenta)
        {
            return;
        }
        string destino = DestinoCuenta;
        await EjecutarAsync(TextosMashup.Consultando, async () =>
        {
            try
            {
                return (conversion: (ConversionDto?)await _servicio.ConvertirCuentaAsync(cuenta.Id, destino),
                    error: (ExcepcionServicio?)null);
            }
            catch (ExcepcionServicio e) when (e.Codigo is not (Auth001 or "PERM-001"))
            {
                // El saldo de la cuenta se muestra aunque la consulta de la tasa falle.
                return (conversion: null, error: e);
            }
        }, r =>
        {
            Mostrar(cuenta, r.conversion);
            if (r.error is not null)
            {
                MostrarError(r.error.Message);
            }
        });
    }

    public Task ConvertirImporteAsync()
    {
        string importe = Importe, origen = Origen, destino = Destino;
        return EjecutarAsync(TextosMashup.Consultando,
            () => _servicio.ConvertirImporteAsync(importe, origen, destino), c => Mostrar(null, c));
    }

    private void Mostrar(CuentaDto? consultada, ConversionDto? conversion)
    {
        _consultada = consultada;
        _conversion = conversion;
        foreach (string propiedad in new[]
                 {
                     nameof(Conversion), nameof(HayPanel), nameof(HayConversion), nameof(HaySaldo), nameof(SaldoDe),
                     nameof(Saldo), nameof(Equivale), nameof(Tasa), nameof(PieTasa)
                 })
        {
            OnPropertyChanged(propiedad);
        }
    }

    protected override void OcultarResultado() => Mostrar(null, null);

    public override void AlMostrar()
    {
        base.AlMostrar();
        Cuentas = [];
        Cuenta = null;
        Importe = "";
        Origen = "USD";
        Destino = "EUR";
        DestinoCuenta = "EUR";
    }
}
