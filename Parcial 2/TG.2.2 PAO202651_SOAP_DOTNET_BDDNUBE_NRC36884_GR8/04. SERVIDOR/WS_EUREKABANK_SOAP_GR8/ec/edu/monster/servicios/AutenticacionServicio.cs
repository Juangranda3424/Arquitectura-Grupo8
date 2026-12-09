using System.Data.Common;
using ec.edu.monster.db;
using ec.edu.monster.excepciones;
using ec.edu.monster.modelo;

namespace ec.edu.monster.servicios;

/// <summary>
/// Valida las credenciales de los empleados. El servidor no guarda sesión: cada operación
/// vuelve a autenticar al empleado que la ejecuta.
/// Los métodos públicos son <c>virtual</c> para poder sustituirlos con Moq en las pruebas.
/// </summary>
public class AutenticacionServicio
{
    private readonly AccesoDB _accesoDB;
    private readonly IEmpleadoRepositorio _empleadoRepositorio;

    public AutenticacionServicio(AccesoDB accesoDB, IEmpleadoRepositorio empleadoRepositorio)
    {
        _accesoDB = accesoDB;
        _empleadoRepositorio = empleadoRepositorio;
    }

    /// <summary>
    /// Operación de login: abre su propia conexión y transacción.
    /// </summary>
    public virtual Empleado Login(string usuario, string clave) =>
        Transaccional.Ejecutar(_accesoDB, transaccion => Autenticar(transaccion, usuario, clave));

    /// <summary>
    /// Autentica con una transacción ya abierta (la que usa la operación que lo invoca).
    /// </summary>
    /// <exception cref="ExcepcionMonster">AUTH-001 si el usuario o la clave no coinciden.</exception>
    public virtual Empleado Autenticar(DbTransaction transaccion, string usuario, string clave) =>
        _empleadoRepositorio.BuscarPorCredenciales(transaccion, usuario, clave)
            ?? throw new ExcepcionMonster(CodigoError.AUTH_001);
}
