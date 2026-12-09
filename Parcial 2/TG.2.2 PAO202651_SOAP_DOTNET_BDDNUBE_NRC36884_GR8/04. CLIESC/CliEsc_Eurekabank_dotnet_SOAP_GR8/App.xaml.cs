using System.Windows;
using System.Windows.Controls;
using ec.edu.monster.controlador;
using ec.edu.monster.modelo;
using ec.edu.monster.servicios;
using ec.edu.monster.vista;
using ec.edu.monster.ws;

namespace ec.edu.monster;

/// <summary>
/// Punto de arranque y de composición: crea la sesión (una sola), los clientes de los tres servicios, los servicios, los
/// controladores y las vistas, y decide la navegación entre pantallas (los controladores avisan qué ocurrió; aquí se
/// decide a dónde ir). También recupera el tema claro/oscuro que el usuario eligió la última vez.
/// </summary>
public partial class App : Application
{
    private VentanaPrincipal _ventana = null!;
    private Sesion _sesion = null!;
    private readonly Dictionary<Pantalla, (UserControl Vista, ControladorBase Controlador)> _pantallas = new();

    protected override void OnStartup(StartupEventArgs e)
    {
        base.OnStartup(e);
        try
        {
            Tema.Iniciar();
            Componer();
            _ventana.Show();
        }
        catch (Exception)
        {
            MessageBox.Show(Textos.ErrorInesperado, Textos.NombreAplicacion, MessageBoxButton.OK, MessageBoxImage.Error);
            Shutdown(1);
        }
    }

    private void Componer()
    {
        var sesion = new Sesion();
        _sesion = sesion;
        var autenticacion = new AutenticacionServicio(AutenticacionClienteWS.Crear(), sesion);
        var cuentas = new CuentaServicio(TransaccionClienteWS.Crear(), sesion);
        var movimientos = new MovimientoServicio(ReporteClienteWS.Crear(), sesion);

        _ventana = new VentanaPrincipal();

        // Navegación
        void AlMenu() => Ir(Pantalla.Menu);
        void AlSesionNoValida()
        {
            autenticacion.CerrarSesion();
            Ir(Pantalla.Login);
            _pantallas[Pantalla.Login].Controlador.MostrarError(Textos.SesionNoValida);
        }

        var login = new AutenticacionControlador(autenticacion, AlMenu);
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

        // Barra lateral de la ventana: navegar y cerrar sesión reutilizan los controladores de siempre.
        _ventana.NavegacionSolicitada += Ir;
        _ventana.CerrarSesionSolicitada += () => menu.CerrarSesionCommand.Execute(null);

        Ir(Pantalla.Login);
    }

    /// <summary>Deja limpia la pantalla pedida (su controlador) y la muestra en el modo que le corresponde.</summary>
    private void Ir(Pantalla pantalla)
    {
        (UserControl vista, ControladorBase controlador) = _pantallas[pantalla];
        _ventana.ActualizarEmpleado(_sesion.EstaActiva ? $"{_sesion.Nombre} {_sesion.Paterno}" : null);
        controlador.AlMostrar();
        _ventana.Mostrar(pantalla, vista);
    }
}
