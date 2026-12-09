using ec.edu.monster.modelo;
using ec.edu.monster.servicios;
using ec.edu.monster.api;

namespace ec.edu.monster.controlador;

/// <summary>
/// Todo lo que pertenece a <b>un</b> empleado conectado: su <see cref="Modelo.Sesion"/> (usuario y clave) y los servicios que
/// la reciben. Se crea una vez por sesión del servidor y vive solo allí (<see cref="ContextosEmpleado"/>), nunca en un
/// objeto compartido: de lo contrario el segundo empleado en entrar reemplazaría las credenciales del primero. Los clientes
/// REST, en cambio, son compartidos por toda la aplicación.
/// </summary>
public sealed class ContextoEmpleado
{
    private int _operacionEnCurso;

    public ContextoEmpleado(IAutenticacionCliente autenticacion, ITransaccionCliente transaccion, IReporteCliente reporte)
    {
        Sesion = new Sesion();
        Autenticacion = new AutenticacionServicio(autenticacion, Sesion);
        Cuentas = new CuentaServicio(transaccion, Sesion);
        Movimientos = new MovimientoServicio(reporte, Sesion);
    }

    public Sesion Sesion { get; }

    public AutenticacionServicio Autenticacion { get; }

    public CuentaServicio Cuentas { get; }

    public MovimientoServicio Movimientos { get; }

    /// <summary>
    /// Marca el inicio de una operación que cambia saldos. Devuelve <c>false</c> si ya hay otra en curso en esta sesión (un
    /// envío repetido): quien la recibe debe descartarla.
    /// </summary>
    public bool IniciarOperacion() => Interlocked.CompareExchange(ref _operacionEnCurso, 1, 0) == 0;

    public void TerminarOperacion() => Interlocked.Exchange(ref _operacionEnCurso, 0);
}
