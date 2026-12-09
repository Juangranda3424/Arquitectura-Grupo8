namespace ec.edu.monster.mashup.modelo;

/// <summary>Datos que devuelve el acceso del Mashup.</summary>
public record UsuarioMashup(string ClienteId, string Nombre, string Rol);

public record PerfilCliente(string NombreCompleto, string Identificacion, string Correo, string? Telefono);

/// <summary>Sesión del Mashup: solo en memoria e independiente de la sesión de la ventanilla.</summary>
public class SesionMashup
{
    public UsuarioMashup? Usuario { get; private set; }
    public string NombreUsuario { get; private set; } = "";
    public string Clave { get; private set; } = "";

    public bool EstaActiva => Usuario is not null;
    public bool EsAdmin => Usuario?.Rol == "ADMIN";

    public void Iniciar(string nombreUsuario, string clave, UsuarioMashup usuario)
    {
        NombreUsuario = nombreUsuario;
        Clave = clave;
        Usuario = usuario;
    }

    public void Limpiar()
    {
        NombreUsuario = "";
        Clave = "";
        Usuario = null;
    }
}
