using System.Text;
using ec.edu.monster.dto;
using ec.edu.monster.excepciones;

namespace ec.edu.monster.api;

public static class CredencialesBasic
{
    private const string Esquema = "Basic ";

    public record Credenciales(string Usuario, string Clave);
    
    public static Credenciales? Leer(string? cabecera)
    {
        if (cabecera is null)
        {
            return null;
        }
        string valor = cabecera.Trim();
        if (!valor.StartsWith(Esquema, StringComparison.OrdinalIgnoreCase))
        {
            return null;
        }
        string base64 = valor[Esquema.Length..].Trim();
        var bytes = new byte[base64.Length];
        if (!Convert.TryFromBase64String(base64, bytes, out int escritos))
        {
            return null;
        }
        string texto = Encoding.UTF8.GetString(bytes, 0, escritos);
        int separador = texto.IndexOf(':');
        if (separador < 0)
        {
            return null;
        }
        return new Credenciales(texto[..separador], texto[(separador + 1)..]);
    }

    /// <summary>
    /// Ejecuta la operación con las credenciales de la cabecera, o devuelve AUTH-001 sin ejecutarla
    /// si no hay credenciales utilizables.
    /// </summary>
    public static Resultado<T> ConCredenciales<T>(string? cabecera, Func<Credenciales, Resultado<T>> operacion)
    {
        Credenciales? credenciales = Leer(cabecera);
        return credenciales is null
            ? Resultado.Error<T>(CodigoError.AUTH_001.Codigo, CodigoError.AUTH_001.Mensaje)
            : operacion(credenciales);
    }
}
