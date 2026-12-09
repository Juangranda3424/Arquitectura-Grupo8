using System.Windows.Input;
using ec.edu.monster.dto;
using ec.edu.monster.servicios;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>
/// Consultar movimientos. Una cuenta sin movimientos no es un error: se informa sin tabla. Las filas se muestran en el
/// orden del servidor.
/// </summary>
public class MovimientoControlador : ControladorBase
{
    public const string CampoCuenta = "Cuenta";

    private static readonly IReadOnlyList<FilaMovimiento> SinFilas = [];

    private readonly MovimientoServicio _servicio;
    private readonly Action _alCancelar;
    private string _cuenta = "";
    private bool _cuentaInvalida;
    private bool _hayResultado;
    private string _tituloResultado = "";
    private string _cantidad = "";
    private bool _tieneReferencia;
    private IReadOnlyList<FilaMovimiento> _filas = SinFilas;

    public MovimientoControlador(MovimientoServicio servicio, Action alCancelar, Action alSesionNoValida)
        : base(alSesionNoValida)
    {
        _servicio = servicio;
        _alCancelar = alCancelar;
        ConsultarCommand = new Comando(() => _ = ConsultarAsync());
        CancelarCommand = new Comando(Cancelar);
    }

    public ICommand ConsultarCommand { get; }

    public ICommand CancelarCommand { get; }

    public string Cuenta
    {
        get => _cuenta;
        set => Asignar(ref _cuenta, value ?? "");
    }

    public bool CuentaInvalida
    {
        get => _cuentaInvalida;
        private set => Asignar(ref _cuentaInvalida, value);
    }

    /// <summary>Hay una consulta con movimientos que mostrar (cabecera y tabla).</summary>
    public bool HayResultado
    {
        get => _hayResultado;
        private set => Asignar(ref _hayResultado, value);
    }

    /// <summary><c>Movimientos de la cuenta {cuenta}</c>.</summary>
    public string TituloResultado
    {
        get => _tituloResultado;
        private set => Asignar(ref _tituloResultado, value);
    }

    /// <summary><c>{n} movimiento(s)</c>.</summary>
    public string Cantidad
    {
        get => _cantidad;
        private set => Asignar(ref _cantidad, value);
    }

    /// <summary>La columna «Cuenta de referencia» solo aparece si algún movimiento la tiene.</summary>
    public bool TieneReferencia
    {
        get => _tieneReferencia;
        private set => Asignar(ref _tieneReferencia, value);
    }

    public IReadOnlyList<FilaMovimiento> Filas
    {
        get => _filas;
        private set => Asignar(ref _filas, value);
    }

    private void Cancelar()
    {
        if (!Ocupado)
        {
            _alCancelar();
        }
    }

    public async Task ConsultarAsync()
    {
        if (Ocupado)
        {
            return;
        }
        LimpiarMarcas();
        string cuenta = Cuenta.Trim();
        if (Vacio(cuenta))
        {
            CuentaInvalida = true;
            MostrarError(Textos.CampoObligatorio(Textos.CodigoCuenta));
            PedirFoco(CampoCuenta);
            return;
        }
        await EjecutarAsync(Textos.Consultando, () => _servicio.ConsultarAsync(cuenta), r => Mostrar(cuenta, r));
    }

    private void Mostrar(string cuenta, RespuestaMovimientosDto respuesta)
    {
        List<FilaMovimiento> filas = respuesta.Movimientos
            .Select(m => new FilaMovimiento(m.NumeroMovimiento, m.Fecha, m.TipoMovimiento, m.Accion, m.Importe,
                m.EmpleadoNombre, m.CuentaReferencia))
            .ToList();
        if (filas.Count == 0)
        {
            MostrarExito(Textos.SinMovimientos);
            return;
        }
        TieneReferencia = filas.Any(f => !string.IsNullOrWhiteSpace(f.CuentaReferencia));
        TituloResultado = Textos.MovimientosDe(cuenta);
        Cantidad = Textos.CantidadMovimientos(filas.Count);
        Filas = filas;
        HayResultado = true;
    }

    protected override void LimpiarMarcas() => CuentaInvalida = false;

    protected override void OcultarResultado()
    {
        HayResultado = false;
        Filas = SinFilas;
    }

    public override void AlMostrar()
    {
        base.AlMostrar();
        Cuenta = "";
    }
}
