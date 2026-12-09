using System.Windows.Input;
using ec.edu.monster.modelo;
using ec.edu.monster.servicios;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>Operaciones del menú, en el orden de la cuadrícula.</summary>
public enum Operacion
{
    Deposito,
    Retiro,
    Transferencia,
    Movimientos
}

/// <summary>
/// Menú principal. Saluda al empleado de la sesión y avisa qué operación se eligió o que se cerró la sesión; no sabe qué
/// pantalla sigue.
/// </summary>
public class MenuControlador : ControladorBase
{
    private readonly Sesion _sesion;
    private string _saludo = " ";

    public MenuControlador(Sesion sesion, AutenticacionServicio autenticacion, Action<Operacion> alElegir,
        Action alCerrarSesion)
    {
        _sesion = sesion;
        ElegirCommand = new Comando(parametro =>
        {
            if (parametro is Operacion operacion)
            {
                alElegir(operacion);
            }
        });
        CerrarSesionCommand = new Comando(() =>
        {
            autenticacion.CerrarSesion();
            alCerrarSesion();
        });
    }

    /// <summary>El parámetro del comando es la <see cref="Operacion"/> elegida.</summary>
    public ICommand ElegirCommand { get; }

    public ICommand CerrarSesionCommand { get; }

    /// <summary>Saludo permanente al empleado en sesión.</summary>
    public string Saludo
    {
        get => _saludo;
        private set => Asignar(ref _saludo, value);
    }

    /// <summary>Refresca el saludo con los datos de la sesión (se llama al entrar al menú).</summary>
    public override void AlMostrar()
    {
        base.AlMostrar();
        Saludo = Textos.Saludo(_sesion.Nombre, _sesion.Paterno);
    }
}
