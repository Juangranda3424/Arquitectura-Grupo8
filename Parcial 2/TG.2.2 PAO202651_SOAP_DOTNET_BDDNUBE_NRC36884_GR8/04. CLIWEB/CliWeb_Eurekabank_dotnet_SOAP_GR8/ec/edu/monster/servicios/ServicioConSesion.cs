using ec.edu.monster.modelo;

namespace ec.edu.monster.servicios;

/// <summary>
/// Base de los servicios de EurekaBank: además de verificar la envoltura (<see cref="ServicioBase"/>), guardan la
/// <see cref="Sesion"/> del empleado y ofrecen la preparación de los datos de pantalla que es común a todos
/// (recorte de espacios y separador decimal).
/// </summary>
public abstract class ServicioConSesion : ServicioBase
{
    protected Sesion Sesion { get; }

    protected ServicioConSesion(Sesion sesion)
    {
        Sesion = sesion;
    }

    /// <summary>
    /// El servidor valida al empleado en cada operación, así que sin sesión no se puede llamar. Si ocurre es un
    /// error de programación (el controlador no debe llegar aquí sin sesión), no un error del usuario.
    /// </summary>
    protected void ExigirSesion()
    {
        if (!Sesion.EstaActiva)
        {
            throw new InvalidOperationException("No hay una sesión iniciada");
        }
    }

    /// <summary>Texto de pantalla recortado; un valor nulo se trata como vacío.</summary>
    protected static string Texto(string? valor) => valor is null ? "" : valor.Trim();

    /// <summary>Importe recortado y con punto decimal: el servidor rechaza la coma.</summary>
    protected static string Importe(string? valor) => Texto(valor).Replace(',', '.');
}
