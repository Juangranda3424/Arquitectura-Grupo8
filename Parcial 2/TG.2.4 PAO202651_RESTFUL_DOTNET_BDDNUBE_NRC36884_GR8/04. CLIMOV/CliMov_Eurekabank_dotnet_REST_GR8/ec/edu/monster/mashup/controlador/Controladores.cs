using System.Windows.Input;
using ec.edu.monster.controlador;
using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;
using ec.edu.monster.mashup.vista;

namespace ec.edu.monster.mashup.controlador;

/// <summary>Acceso del Mashup. Todo error se muestra con su mensaje; la clave se limpia.</summary>
public class LoginMashupControlador : ControladorBase
{
    private readonly MashupServicio _servicio;
    private readonly Action _alAutenticar;
    private string _usuario = "";
    private string _clave = "";

    public LoginMashupControlador(MashupServicio servicio, Action alAutenticar, Action alVolverAlSoa)
    {
        _servicio = servicio;
        _alAutenticar = alAutenticar;
        IniciarSesionCommand = new Comando(() => _ = IniciarSesionAsync());
        SoaCommand = new Comando(alVolverAlSoa);
    }

    public ICommand IniciarSesionCommand { get; }

    public ICommand SoaCommand { get; }

    public string Usuario
    {
        get => _usuario;
        set => Asignar(ref _usuario, value ?? "");
    }

    public string Clave
    {
        get => _clave;
        set => Asignar(ref _clave, value ?? "");
    }

    public async Task IniciarSesionAsync()
    {
        if (Ocupado)
        {
            return;
        }
        string usuario = Usuario.Trim();
        string clave = Clave;
        if (Vacio(usuario) || Vacio(clave))
        {
            MostrarError(TextosMashup.CamposVacios);
            return;
        }
        await EjecutarAsync(TextosMashup.IniciandoSesion, () => _servicio.IniciarSesionAsync(usuario, clave), _ =>
        {
            Usuario = "";
            Clave = "";
            _alAutenticar();
        });
    }

    protected override void Manejar(ExcepcionServicio e)
    {
        Clave = "";
        MostrarError(e.Message);
    }

    public override void AlMostrar()
    {
        base.AlMostrar();
        Clave = "";
    }
}

public record OpcionMashup(PantallaMashup Destino, string Titulo, string Descripcion, string Icono);

/// <summary>Panel principal: saluda y ofrece los módulos del rol que ya tienen pantalla.</summary>
public class PanelMashupControlador(MashupServicio servicio) : ControladorBase
{
    private string _saludo = "";
    private IReadOnlyList<OpcionMashup> _opciones = [];

    public string Saludo
    {
        get => _saludo;
        private set => Asignar(ref _saludo, value);
    }

    public IReadOnlyList<OpcionMashup> Opciones
    {
        get => _opciones;
        private set => Asignar(ref _opciones, value);
    }

    public override void AlMostrar()
    {
        base.AlMostrar();
        Saludo = TextosMashup.Bienvenida(servicio.Sesion.Usuario?.Nombre, servicio.Sesion.EsAdmin);
        var opciones = new List<OpcionMashup>();
        if (!servicio.Sesion.EsAdmin)
        {
            opciones.Add(new(PantallaMashup.Cuentas, TextosMashup.TituloCuentas, TextosMashup.DescripcionCuentas,
                "mb_wallet.png"));
            opciones.Add(new(PantallaMashup.Movimientos, TextosMashup.TituloMovimientos,
                TextosMashup.DescripcionMovimientos, "mb_arrow_left_right.png"));
            opciones.Add(new(PantallaMashup.Conversion, TextosMashup.TituloConversion,
                TextosMashup.DescripcionConversion, "mb_coins.png"));
            opciones.Add(new(PantallaMashup.PagoQr, TextosMashup.TituloPagoQr, TextosMashup.DescripcionPagoQr,
                "mb_qr_code.png"));
            opciones.Add(new(PantallaMashup.HistorialPagos, TextosMashup.TituloHistorialPagos,
                TextosMashup.DescripcionHistorialPagos, "mb_history.png"));
        }
        else
        {
            opciones.Add(new(PantallaMashup.Comercios, TextosMashup.TituloComercios, TextosMashup.DescripcionComercios,
                "mb_store.png"));
        }
        opciones.Add(new(PantallaMashup.Agencias, TextosMashup.TituloAgencias, TextosMashup.DescripcionAgencias,
            "mb_map_pin.png"));
        opciones.Add(new(PantallaMashup.Perfil, TextosMashup.OpcionPerfil, TextosMashup.DescripcionPerfil,
            "mb_user.png"));
        Opciones = opciones;
    }
}

/// <summary>Mi perfil: se consulta cada vez que se muestra la pantalla.</summary>
public class PerfilMashupControlador(MashupServicio servicio, Action alSesionNoValida)
    : ControladorBase(alSesionNoValida)
{
    private PerfilCliente? _perfil;

    public PerfilCliente? Perfil
    {
        get => _perfil;
        private set
        {
            if (Asignar(ref _perfil, value))
            {
                OnPropertyChanged(nameof(HayDatos));
                OnPropertyChanged(nameof(Telefono));
            }
        }
    }

    public bool HayDatos => Perfil is not null;

    public string Telefono =>
        string.IsNullOrWhiteSpace(Perfil?.Telefono) ? TextosMashup.NoRegistrado : Perfil.Telefono;

    public Task CargarAsync() =>
        EjecutarAsync(TextosMashup.Consultando, servicio.PerfilAsync, perfil => Perfil = perfil);

    protected override void OcultarResultado() => Perfil = null;
}
