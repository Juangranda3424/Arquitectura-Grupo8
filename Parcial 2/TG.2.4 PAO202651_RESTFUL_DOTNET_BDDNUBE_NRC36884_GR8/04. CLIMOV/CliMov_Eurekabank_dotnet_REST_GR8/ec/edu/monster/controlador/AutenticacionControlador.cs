using System.Windows.Input;
using ec.edu.monster.excepciones;
using ec.edu.monster.servicios;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>
/// Pantalla de acceso. Valida usuario y clave vacíos antes de llamar. En el login <c>AUTH-001</c> es una credencial
/// inválida (se muestra su mensaje), no una sesión caducada. No sabe a dónde se va después: avisa con
/// <c>alAutenticar</c>.
/// </summary>
public class AutenticacionControlador : ControladorBase
{
    public const string CampoUsuario = "Usuario";
    public const string CampoClave = "Clave";

    private readonly AutenticacionServicio _servicio;
    private readonly Action _alAutenticar;
    private string _usuario = "";
    private string _clave = "";
    private bool _usuarioInvalido;
    private bool _claveInvalida;

    public AutenticacionControlador(AutenticacionServicio servicio, Action alAutenticar,
        Action? alAbrirMashup = null)
    {
        MashupCommand = new Comando(() => alAbrirMashup?.Invoke());
        _servicio = servicio;
        _alAutenticar = alAutenticar;
        IniciarSesionCommand = new Comando(() => _ = IniciarSesionAsync());
    }

    public ICommand IniciarSesionCommand { get; }

    public ICommand MashupCommand { get; }

    public string Usuario
    {
        get => _usuario;
        set => Asignar(ref _usuario, value ?? "");
    }

    /// <summary>La vista la actualiza desde el <c>PasswordBox</c>; nunca se muestra ni se enlaza de vuelta.</summary>
    public string Clave
    {
        get => _clave;
        set => Asignar(ref _clave, value ?? "");
    }

    public bool UsuarioInvalido
    {
        get => _usuarioInvalido;
        private set => Asignar(ref _usuarioInvalido, value);
    }

    public bool ClaveInvalida
    {
        get => _claveInvalida;
        private set => Asignar(ref _claveInvalida, value);
    }

    public async Task IniciarSesionAsync()
    {
        if (Ocupado)
        {
            return;
        }
        LimpiarMarcas();
        string usuario = Usuario.Trim();
        string clave = Clave;
        if (Vacio(usuario))
        {
            UsuarioInvalido = true;
            MostrarError(Textos.CampoObligatorio(Textos.Usuario));
            PedirFoco(CampoUsuario);
            return;
        }
        if (Vacio(clave))
        {
            ClaveInvalida = true;
            MostrarError(Textos.CampoObligatorio(Textos.Clave));
            PedirFoco(CampoClave);
            return;
        }
        await EjecutarAsync(Textos.IniciandoSesion, () => _servicio.IniciarSesionAsync(usuario, clave), _ =>
        {
            Clave = "";
            _alAutenticar();
        });
    }

    /// <summary>Todo error del login se muestra con su mensaje; la clave se limpia y el usuario se conserva.</summary>
    protected override void Manejar(ExcepcionServicio e)
    {
        Clave = "";
        MostrarError(e.Message);
        PedirFoco(CampoUsuario);
    }

    protected override void LimpiarMarcas()
    {
        UsuarioInvalido = false;
        ClaveInvalida = false;
    }

    public override void AlMostrar()
    {
        base.AlMostrar();
        Clave = "";
    }
}
