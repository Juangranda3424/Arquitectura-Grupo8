using ec.edu.monster.controlador;
using ec.edu.monster.mashup;
using ec.edu.monster.modelo;
using ec.edu.monster.servicios;
using ec.edu.monster.vista;
using ec.edu.monster.api;

namespace CliMov_Eurekabank_dotnet_REST_GR8
{
    /// <summary>
    /// Punto de arranque y de composición: crea la sesión (una sola), los clientes de los tres servicios, los servicios,
    /// los controladores y las vistas, y decide la navegación (los controladores avisan qué ocurrió; aquí se decide a
    /// dónde ir).
    /// </summary>
    public partial class App : Application
    {
        private PaginaPrincipal _pagina = null!;
        private Action _abrirMashup = () => { };
        private readonly Dictionary<Pantalla, (View Vista, ControladorBase Controlador)> _pantallas = new();

        public App()
        {
            InitializeComponent();
            // Tema claro u oscuro (S8): se aplica la preferencia guardada en el equipo; sin preferencia se sigue el tema
            // del sistema. Al cambiar, se avisa a las vistas que fijaron algún color por código.
            Tema.AplicarPreferencia();
            RequestedThemeChanged += (_, _) => Tema.Notificar();
        }

        protected override Window CreateWindow(IActivationState? activationState)
        {
            _pagina = new PaginaPrincipal();
            Componer();
            var ventana = new Window(_pagina);
            // El Mashup tiene su propia página y su propia sesión; el Mashup sigue el tema elegido (S8).
            var mashup = new ModuloMashup(pagina => ventana.Page = pagina, () => ventana.Page = _pagina);
            _abrirMashup = mashup.Abrir;
            return ventana;
        }

        private void Componer()
        {
            var sesion = new Sesion();
            var autenticacion = new AutenticacionServicio(AutenticacionClienteApi.Crear(), sesion);
            var cuentas = new CuentaServicio(TransaccionClienteApi.Crear(), sesion);
            var movimientos = new MovimientoServicio(ReporteClienteApi.Crear(), sesion);

            void AlMenu() => Ir(Pantalla.Menu);
            void AlSesionNoValida()
            {
                autenticacion.CerrarSesion();
                Ir(Pantalla.Login);
                _pantallas[Pantalla.Login].Controlador.MostrarError(Textos.SesionNoValida);
            }

            var login = new AutenticacionControlador(autenticacion, AlMenu, () => _abrirMashup());
            var menu = new MenuControlador(sesion, autenticacion,
                operacion => Ir(operacion switch
                {
                    Operacion.Deposito => Pantalla.Deposito,
                    Operacion.Retiro => Pantalla.Retiro,
                    Operacion.Transferencia => Pantalla.Transferencia,
                    _ => Pantalla.Movimientos
                }),
                () => Ir(Pantalla.Login));
            var deposito = new CuentaControlador(TipoCuenta.Deposito, cuentas, AlMenu, AlSesionNoValida);
            var retiro = new CuentaControlador(TipoCuenta.Retiro, cuentas, AlMenu, AlSesionNoValida);
            var transferencia = new TransferenciaControlador(cuentas, AlMenu, AlSesionNoValida);
            var consulta = new MovimientoControlador(movimientos, AlMenu, AlSesionNoValida);

            _pantallas[Pantalla.Login] = (new LoginVista(login), login);
            _pantallas[Pantalla.Menu] = (new MenuVista(menu), menu);
            _pantallas[Pantalla.Deposito] = (new CuentaVista(deposito), deposito);
            _pantallas[Pantalla.Retiro] = (new CuentaVista(retiro), retiro);
            _pantallas[Pantalla.Transferencia] = (new TransferenciaVista(transferencia), transferencia);
            _pantallas[Pantalla.Movimientos] = (new MovimientoVista(consulta), consulta);

            // Navegación de la barra lateral (S8): es la misma que ofrecen el menú y el acceso, y el cierre de sesión
            // usa el comando del menú para no duplicar la lógica de la sesión.
            _pagina.NavegacionSolicitada += Ir;
            _pagina.MashupSolicitado += () => _abrirMashup();
            _pagina.CerrarSesionSolicitada += () => menu.CerrarSesionCommand.Execute(null);

            Ir(Pantalla.Login);
        }

        /// <summary>Deja limpia la pantalla pedida (su controlador) y la muestra.</summary>
        private void Ir(Pantalla pantalla)
        {
            (View vista, ControladorBase controlador) = _pantallas[pantalla];
            controlador.AlMostrar();
            _pagina.Mostrar(pantalla, vista);
        }
    }
}
