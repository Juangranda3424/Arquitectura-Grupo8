using System.Windows;
using ec.edu.monster.controlador;
using ec.edu.monster.modelo;
using ec.edu.monster.servicios;
using ec.edu.monster.vista;
using Moq;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>
/// Humo de la interfaz: construye la aplicación (recursos de <c>estilos/</c>: tema claro/oscuro y controles), la ventana
/// y las seis vistas con sus controladores, sin red. Los errores de XAML (un recurso de otro tipo, una clave que no
/// existe) solo aparecen al cargar y el compilador no los ve; esta prueba los detecta. No comprueba el aspecto: eso se
/// mira a mano.
/// </summary>
public class VistasPruebas
{
    [Fact]
    public void LaVentanaYLasSeisVistasSeConstruyenSinErroresDeXaml()
    {
        Exception? error = null;
        var hilo = new Thread(() =>
        {
            try
            {
                var app = new App();
                app.InitializeComponent();   // carga estilos/temaClaro.xaml y estilos/controles.xaml

                var sesion = new Sesion();
                var autenticacion = new Mock<AutenticacionServicio>(null!, sesion).Object;
                var cuentas = new Mock<CuentaServicio>(null!, sesion).Object;
                var movimientos = new Mock<MovimientoServicio>(null!, sesion).Object;
                Action nada = () => { };

                var ventana = new VentanaPrincipal();
                var login = new AutenticacionControlador(autenticacion, nada);
                var menu = new MenuControlador(sesion, autenticacion, _ => { }, nada);
                var deposito = new CuentaControlador(TipoCuenta.Deposito, cuentas, nada, nada);
                var transferencia = new TransferenciaControlador(cuentas, nada, nada);
                var consulta = new MovimientoControlador(movimientos, nada, nada);

                ventana.Mostrar(Pantalla.Login, new LoginVista(login));
                ventana.Mostrar(Pantalla.Menu, new MenuVista(menu));
                ventana.Mostrar(Pantalla.Deposito, new CuentaVista(deposito));
                ventana.Mostrar(Pantalla.Retiro,
                    new CuentaVista(new CuentaControlador(TipoCuenta.Retiro, cuentas, nada, nada)));
                ventana.Mostrar(Pantalla.Transferencia, new TransferenciaVista(transferencia));
                ventana.Mostrar(Pantalla.Movimientos, new MovimientoVista(consulta));

                // Fuerza el cálculo de disposición de lo que muestra cada plantilla (zona de estado, tarjetas, tabla).
                deposito.MostrarError("error");
                consulta.MostrarExito("éxito");
                ventana.Measure(new Size(1100, 720));
                ventana.Arrange(new Rect(0, 0, 1100, 720));
                ventana.UpdateLayout();
            }
            catch (Exception e)
            {
                error = e;
            }
        });
        hilo.SetApartmentState(ApartmentState.STA);
        hilo.Start();
        hilo.Join();

        Assert.True(error is null, error?.ToString());
    }
}
