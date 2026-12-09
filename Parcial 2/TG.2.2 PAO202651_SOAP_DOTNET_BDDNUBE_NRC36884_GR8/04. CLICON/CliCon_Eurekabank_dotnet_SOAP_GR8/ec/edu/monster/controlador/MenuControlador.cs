using ec.edu.monster.modelo;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>Menú principal: traduce la elección del usuario a una <see cref="OpcionMenu"/>.</summary>
public class MenuControlador
{
    private readonly MenuVista _vista;
    private readonly Sesion _sesion;

    public MenuControlador(MenuVista vista, Sesion sesion)
    {
        _vista = vista;
        _sesion = sesion;
    }

    public OpcionMenu Elegir()
    {
        string empleado = Textos.Saludo(_sesion.Nombre, _sesion.Paterno);
        return _vista.ElegirOperacion(empleado) switch
        {
            0 => OpcionMenu.Deposito,
            1 => OpcionMenu.Retiro,
            2 => OpcionMenu.Transferencia,
            3 => OpcionMenu.Movimientos,
            _ => OpcionMenu.CerrarSesion
        };
    }
}
