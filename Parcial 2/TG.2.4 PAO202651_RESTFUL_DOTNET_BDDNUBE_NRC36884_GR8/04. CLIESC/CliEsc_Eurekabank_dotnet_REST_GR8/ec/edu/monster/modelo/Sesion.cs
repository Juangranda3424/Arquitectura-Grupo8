namespace ec.edu.monster.modelo;

/// <summary>
/// Sesión del empleado. El servidor no usa tokens ni guarda sesión: valida usuario y clave en cada operación, así que
/// el cliente los conserva mientras dura la sesión y los reenvía. Vive solo en memoria: nunca se guarda en disco ni se
/// imprime. Hay una sola para toda la ejecución.
/// </summary>
public class Sesion
{
    public string? Usuario { get; private set; }
    public string? Clave { get; private set; }
    public string? CodigoEmpleado { get; private set; }
    public string? Nombre { get; private set; }
    public string? Paterno { get; private set; }
    public string? Materno { get; private set; }

    /// <summary>Hay sesión mientras se conserva un usuario.</summary>
    public bool EstaActiva => Usuario is not null;

    public void Iniciar(string? usuario, string? clave, string? codigoEmpleado, string? nombre, string? paterno,
        string? materno)
    {
        Usuario = usuario;
        Clave = clave;
        CodigoEmpleado = codigoEmpleado;
        Nombre = nombre;
        Paterno = paterno;
        Materno = materno;
    }

    /// <summary>Borra todos los datos de la sesión.</summary>
    public void Limpiar() => Iniciar(null, null, null, null, null, null);
}
