using ec.edu.monster.mashup.db;
using ec.edu.monster.mashup.excepciones;
using ec.edu.monster.mashup.modelo;

namespace ec.edu.monster.mashup.servicios;

public class AutenticacionMashupServicio(IUsuarioMashupRepositorio usuarios, ControlIntentos intentos)
{
    public const string CredencialesInvalidas = "Usuario o contraseña incorrectos";
    public const string DemasiadosIntentos =
        "Demasiados intentos fallidos. Espere unos minutos e inténtelo de nuevo";
    public const string CamposVacios = "Ingrese el usuario y la contraseña";

    // Se verifica contra este hash cuando el usuario no existe, para que la respuesta tarde lo mismo.
    private static readonly string HashSenuelo = BCrypt.Net.BCrypt.HashPassword("sin-usuario", 12);

    public UsuarioSesion Autenticar(string? username, string? password, string origen)
    {
        if (string.IsNullOrWhiteSpace(username) || string.IsNullOrEmpty(password))
        {
            throw new ExcepcionNegocio(TipoError.Validacion, CamposVacios);
        }
        string nombre = username.Trim();
        // Longitudes máximas: columna username y límite de BCrypt.
        if (nombre.Length > 50 || password.Length > 72)
        {
            throw new ExcepcionNegocio(TipoError.Autenticacion, CredencialesInvalidas);
        }
        string clave = nombre.ToLowerInvariant() + "|" + origen;
        if (intentos.EstaBloqueado(clave))
        {
            throw new ExcepcionNegocio(TipoError.Bloqueo, DemasiadosIntentos);
        }
        Usuario? usuario = usuarios.BuscarPorUsername(nombre);
        bool coincide = BCrypt.Net.BCrypt.Verify(password, usuario?.PasswordHash ?? HashSenuelo);
        if (usuario is null || !coincide || !usuario.Activo)
        {
            intentos.RegistrarFallo(clave);
            throw new ExcepcionNegocio(TipoError.Autenticacion, CredencialesInvalidas);
        }
        intentos.Limpiar(clave);
        return new UsuarioSesion(usuario.IdCliente, usuario.Cliente!.NombreCompleto, usuario.Rol);
    }
}
