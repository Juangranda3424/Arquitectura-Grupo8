using ec.edu.monster.controlador;
using ec.edu.monster.modelo;
using ec.edu.monster.servicios;
using ec.edu.monster.vista;
using ec.edu.monster.api;

namespace ec.edu.monster;

/// <summary>
/// Punto de composición: crea los clientes de los servicios, los servicios, las vistas y los controladores, y ejecuta el
/// bucle de navegación (inicio → menú → operación → menú). Es el equivalente del <c>Main</c> de la referencia Java.
/// </summary>
public static class Aplicacion
{
    private enum Pantalla { Inicio, Menu, Fin }

    /// <summary>Con los clientes REST reales (URL base configurada en <see cref="ConfiguracionApi"/>).</summary>
    public static Task EjecutarAsync() =>
        EjecutarAsync(AutenticacionClienteApi.Crear(), TransaccionClienteApi.Crear(), ReporteClienteApi.Crear());

    /// <summary>Con los clientes indicados (las pruebas pasan dobles; no hace falta servidor).</summary>
    public static async Task EjecutarAsync(IAutenticacionCliente autenticacionCliente,
        ITransaccionCliente transaccionCliente, IReporteCliente reporteCliente)
    {
        var sesion = new Sesion();
        var autenticacion = new AutenticacionControlador(new AutenticacionVista(),
            new AutenticacionServicio(autenticacionCliente, sesion));
        var menu = new MenuControlador(new MenuVista(), sesion);
        var cuenta = new CuentaControlador(new CuentaVista(), new CuentaServicio(transaccionCliente, sesion));
        var movimiento = new MovimientoControlador(new MovimientoVista(), new MovimientoServicio(reporteCliente, sesion));

        autenticacion.MostrarPortada();
        Pantalla pantalla = Pantalla.Inicio;
        while (pantalla != Pantalla.Fin)
        {
            try
            {
                pantalla = pantalla switch
                {
                    Pantalla.Inicio => Inicio(await autenticacion.IniciarAsync()),
                    Pantalla.Menu => await MenuAsync(menu.Elegir(), autenticacion, cuenta, movimiento),
                    _ => Pantalla.Fin
                };
            }
            catch (EndOfStreamException)
            {
                // entrada cerrada (Ctrl+Z / Ctrl+D o stdin agotado): fin del programa
                throw;
            }
            catch (Exception)
            {
                Console.Error.WriteLine(Textos.ErrorInesperado);
                sesion.Limpiar();
                pantalla = Pantalla.Inicio;
            }
        }
    }

    private static Pantalla Inicio(Resultado resultado) => resultado switch
    {
        Resultado.SesionIniciada => Pantalla.Menu,
        Resultado.Salir => Pantalla.Fin,
        _ => Pantalla.Inicio
    };

    private static async Task<Pantalla> MenuAsync(OpcionMenu opcion, AutenticacionControlador autenticacion,
        CuentaControlador cuenta, MovimientoControlador movimiento)
    {
        Resultado resultado = opcion switch
        {
            OpcionMenu.Deposito => await cuenta.DepositarAsync(),
            OpcionMenu.Retiro => await cuenta.RetirarAsync(),
            OpcionMenu.Transferencia => await cuenta.TransferirAsync(),
            OpcionMenu.Movimientos => await movimiento.ConsultarAsync(),
            _ => autenticacion.CerrarSesion()
        };
        if (resultado == Resultado.SesionInvalida)
        {
            resultado = autenticacion.SesionNoValida();
        }
        return resultado == Resultado.SesionCerrada ? Pantalla.Inicio : Pantalla.Menu;
    }
}
