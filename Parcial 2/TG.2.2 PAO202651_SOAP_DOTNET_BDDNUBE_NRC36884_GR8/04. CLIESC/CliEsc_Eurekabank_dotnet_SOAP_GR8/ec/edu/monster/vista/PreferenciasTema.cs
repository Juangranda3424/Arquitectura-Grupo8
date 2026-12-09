using System.IO;

namespace ec.edu.monster.vista;

/// <summary>
/// Único dato que el cliente guarda en disco: el tema elegido, en
/// <c>%APPDATA%\EurekaBank\cliesc-tema.txt</c>. Nada de la sesión (usuario, clave) se escribe nunca.
/// Si el equipo no deja leer o escribir ahí, se sigue trabajando con el tema claro sin avisar al usuario.
/// </summary>
public static class PreferenciasTema
{
    private const string Carpeta = "EurekaBank";
    private const string Archivo = "cliesc-tema.txt";

    /// <summary>Ruta completa del archivo de preferencias.</summary>
    public static string Ruta => Path.Combine(
        Environment.GetFolderPath(Environment.SpecialFolder.ApplicationData), Carpeta, Archivo);

    /// <summary>Lee el modo guardado; ante cualquier problema devuelve <see cref="ModoTema.Claro"/>.</summary>
    public static ModoTema Leer()
    {
        try
        {
            string ruta = Ruta;
            if (!File.Exists(ruta))
            {
                return ModoTema.Claro;
            }
            string texto = File.ReadAllText(ruta).Trim();
            return Enum.TryParse(texto, true, out ModoTema modo) ? modo : ModoTema.Claro;
        }
        catch (Exception)
        {
            // Sin permisos, archivo bloqueado o texto ilegible: el tema claro siempre está disponible.
            return ModoTema.Claro;
        }
    }

    /// <summary>Guarda el modo elegido; si no se puede, el cambio de tema sigue funcionando en esta ejecución.</summary>
    public static void Guardar(ModoTema modo)
    {
        try
        {
            string ruta = Ruta;
            string? carpeta = Path.GetDirectoryName(ruta);
            if (carpeta is not null)
            {
                Directory.CreateDirectory(carpeta);
            }
            File.WriteAllText(ruta, modo.ToString());
        }
        catch (Exception)
        {
            // Best effort: la preferencia es una comodidad, nunca un requisito para usar la aplicación.
        }
    }
}
