using System.Windows.Input;
using ec.edu.monster.servicios;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>Cuál de las dos operaciones sobre una cuenta atiende la pantalla.</summary>
public enum TipoCuenta
{
    Deposito,
    Retiro
}

/// <summary>
/// Depósito y retiro (una instancia por pantalla; <see cref="Tipo"/> dice cuál). Valida vacíos en el orden de la
/// pantalla, llama sin bloquear la interfaz y muestra la tarjeta del movimiento; si falla, conserva lo escrito.
/// </summary>
public class CuentaControlador : ControladorBase
{
    public const string CampoCuenta = "Cuenta";
    public const string CampoImporte = "Importe";

    private static readonly IReadOnlyList<DatosMovimiento> SinTarjetas = [];

    private readonly CuentaServicio _servicio;
    private readonly Action _alCancelar;
    private string _cuenta = "";
    private string _importe = "";
    private bool _cuentaInvalida;
    private bool _importeInvalido;
    private IReadOnlyList<DatosMovimiento> _tarjetas = SinTarjetas;

    public CuentaControlador(TipoCuenta tipo, CuentaServicio servicio, Action alCancelar, Action alSesionNoValida)
        : base(alSesionNoValida)
    {
        Tipo = tipo;
        _servicio = servicio;
        _alCancelar = alCancelar;
        AceptarCommand = new Comando(() => _ = AceptarAsync());
        CancelarCommand = new Comando(Cancelar);
    }

    public TipoCuenta Tipo { get; }

    public string Titulo => Tipo == TipoCuenta.Deposito ? Textos.TituloDeposito : Textos.TituloRetiro;

    public string TextoBotonPrincipal => Tipo == TipoCuenta.Deposito ? Textos.Depositar : Textos.Retirar;

    public ICommand AceptarCommand { get; }

    public ICommand CancelarCommand { get; }

    public string Cuenta
    {
        get => _cuenta;
        set => Asignar(ref _cuenta, value ?? "");
    }

    public string Importe
    {
        get => _importe;
        set => Asignar(ref _importe, value ?? "");
    }

    public bool CuentaInvalida
    {
        get => _cuentaInvalida;
        private set => Asignar(ref _cuentaInvalida, value);
    }

    public bool ImporteInvalido
    {
        get => _importeInvalido;
        private set => Asignar(ref _importeInvalido, value);
    }

    /// <summary>La tarjeta del movimiento realizado (vacía si no hay resultado que mostrar).</summary>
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
        string cuenta = Cuenta.Trim();
        string importe = Importe.Trim();
        if (Vacio(cuenta))
        {
            CuentaInvalida = true;
            MostrarError(Textos.CampoObligatorio(Textos.CodigoCuenta));
            PedirFoco(CampoCuenta);
            return;
        }
        if (Vacio(importe))
        {
            ImporteInvalido = true;
            MostrarError(Textos.CampoObligatorio(Textos.Importe));
            PedirFoco(CampoImporte);
            return;
        }
        if (Tipo == TipoCuenta.Deposito)
        {
            await EjecutarAsync(Textos.Procesando, () => _servicio.DepositarAsync(cuenta, importe), r =>
                MostrarMovimiento(new DatosMovimiento(Textos.ExitoDeposito, true, r.Importe, r.SaldoAnterior,
                    r.SaldoNuevo, r.CodigoCuenta, r.NumeroMovimiento)));
        }
        else
        {
            await EjecutarAsync(Textos.Procesando, () => _servicio.RetirarAsync(cuenta, importe), r =>
                MostrarMovimiento(new DatosMovimiento(Textos.ExitoRetiro, false, r.Importe, r.SaldoAnterior,
                    r.SaldoNuevo, r.CodigoCuenta, r.NumeroMovimiento)));
        }
    }

    /// <summary>Muestra la tarjeta del movimiento realizado y deja los campos vacíos para la siguiente operación.</summary>
    private void MostrarMovimiento(DatosMovimiento datos)
    {
        Tarjetas = [datos];
        Cuenta = "";
        Importe = "";
    }

    protected override void LimpiarMarcas()
    {
        CuentaInvalida = false;
        ImporteInvalido = false;
    }

    protected override void OcultarResultado() => Tarjetas = SinTarjetas;

    public override void AlMostrar()
    {
        base.AlMostrar();
        Cuenta = "";
        Importe = "";
    }
}
