using System.IO;
using System.Windows;

namespace ec.edu.monster.vista;

/// <summary>Modo de presentación de la aplicación (§S8: modo claro/oscuro).</summary>
public enum ModoTema
{
    Claro,
    Oscuro
}

/// <summary>
/// Cambia la presentación de la aplicación entre los dos diccionarios de la identidad Grupo 8
/// (<c>estilos/temaClaro.xaml</c> y <c>estilos/temaOscuro.xaml</c>) y recuerda la elección del usuario.
/// El intercambio se hace en caliente sobre <see cref="Application.Resources"/>: como las vistas piden sus pinceles con
/// <c>DynamicResource</c>, todas se repintan sin recargarse. La preferencia se guarda en un archivo de ajustes pequeño
/// bajo <c>%APPDATA%\EurekaBank</c>; si no se puede leer o escribir, la aplicación sigue funcionando con el valor por
/// defecto (claro) y no se muestra ningún error al usuario.
/// </summary>
public static class Tema
{
    private const string ArchivoClaro = "temaClaro.xaml";
    private const string ArchivoOscuro = "temaOscuro.xaml";

    private static readonly string CarpetaAjustes = Path.Combine(
        Environment.GetFolderPath(Environment.SpecialFolder.ApplicationData), "EurekaBank");

    private static readonly string ArchivoAjustes = Path.Combine(CarpetaAjustes, "apariencia.txt");

    /// <summary>Modo que está aplicado ahora mismo.</summary>
    public static ModoTema Actual { get; private set; } = ModoTema.Claro;

    /// <summary>Avisa a la ventana para que actualice el rótulo del botón de tema.</summary>
    public static event Action<ModoTema>? Cambiado;

    /// <summary>Modo guardado por el usuario, o <see cref="ModoTema.Claro"/> si todavía no eligió ninguno.</summary>
    public static ModoTema LeerGuardado()
    {
        try
        {
            if (File.Exists(ArchivoAjustes)
                && string.Equals(File.ReadAllText(ArchivoAjustes).Trim(), nameof(ModoTema.Oscuro),
                    StringComparison.OrdinalIgnoreCase))
            {
                return ModoTema.Oscuro;
            }
        }
        catch (Exception)
        {
            // Sin permisos o archivo ilegible: se usa el modo por defecto.
        }
        return ModoTema.Claro;
    }

    /// <summary>Deja el modo guardado y guarda la elección.</summary>
    public static ModoTema Alternar()
    {
        ModoTema siguiente = Actual == ModoTema.Claro ? ModoTema.Oscuro : ModoTema.Claro;
        Aplicar(siguiente);
        Guardar(siguiente);
        return siguiente;
    }

    /// <summary>Intercambia el diccionario de tema dentro de los recursos de la aplicación.</summary>
    public static void Aplicar(ModoTema modo)
    {
        Application? aplicacion = Application.Current;
        if (aplicacion is null)
        {
            Actual = modo;
            Cambiado?.Invoke(modo);
            return;
        }

        try
        {
            var diccionarios = aplicacion.Resources.MergedDictionaries;
            var nuevo = new ResourceDictionary { Source = new Uri(Direccion(modo), UriKind.Absolute) };

            int indice = -1;
            for (int i = 0; i < diccionarios.Count; i++)
            {
                string? origen = diccionarios[i].Source?.OriginalString;
                if (origen is not null
                    && (origen.EndsWith(ArchivoClaro, StringComparison.OrdinalIgnoreCase)
                        || origen.EndsWith(ArchivoOscuro, StringComparison.OrdinalIgnoreCase)))
                {
                    indice = i;
                    break;
                }
            }

            // Quitar y volver a insertar en el mismo lugar: así los recursos avisan del cambio (DynamicResource).
            if (indice >= 0)
            {
                diccionarios.RemoveAt(indice);
                diccionarios.Insert(indice, nuevo);
            }
            else
            {
                diccionarios.Insert(0, nuevo);
            }
        }
        catch (Exception)
        {
            // Si el diccionario no se puede cargar se conserva el tema actual: la ventana nunca se queda sin recursos.
            return;
        }

        Actual = modo;
        Cambiado?.Invoke(modo);
    }

    /// <summary>
    /// Dirección del diccionario del modo pedido. Se escribe como URI pack con el nombre del ensamblado
    /// (<c>;component</c>) para que se resuelva igual desde la aplicación y desde las pruebas.
    /// </summary>
    private static string Direccion(ModoTema modo)
    {
        string ensamblado = typeof(Tema).Assembly.GetName().Name ?? "CliEsc_Eurekabank_dotnet_REST_GR8";
        string archivo = modo == ModoTema.Oscuro ? ArchivoOscuro : ArchivoClaro;
        return $"pack://application:,,,/{ensamblado};component/estilos/{archivo}";
    }

    private static void Guardar(ModoTema modo)
    {
        try
        {
            Directory.CreateDirectory(CarpetaAjustes);
            File.WriteAllText(ArchivoAjustes, modo.ToString());
        }
        catch (Exception)
        {
            // La preferencia no es indispensable: si no se puede guardar, el cambio de modo sigue aplicado.
        }
    }
}
