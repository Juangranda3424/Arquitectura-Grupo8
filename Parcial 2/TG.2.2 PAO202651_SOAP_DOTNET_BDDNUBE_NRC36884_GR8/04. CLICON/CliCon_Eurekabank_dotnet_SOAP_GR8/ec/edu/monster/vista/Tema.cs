using System.Globalization;

namespace ec.edu.monster.vista;

/// <summary>Tema claro u oscuro de la interfaz de consola (identidad compartida S8).</summary>
public enum Tema
{
    Claro,
    Oscuro
}

/// <summary>Papeles de color que la interfaz le pide al tema: índigo, violeta, textos y semánticos.</summary>
public enum RolColor
{
    Primario,
    Acento,
    Texto,
    Apagado,
    Borde,
    Exito,
    Error,
    Aviso
}

/// <summary>Un color de la paleta S8 en componentes RGB: lo usan los códigos truecolor y el degradado de la marca.</summary>
public readonly record struct ColorRgb(int Rojo, int Verde, int Azul);

/// <summary>
/// Paleta y preferencia del tema de la consola de EurekaBank (identidad compartida S8: modo claro/oscuro).
/// <para>
/// El tema se elige en este orden: la variable de entorno <c>EUREKA_TEMA</c> (<c>claro</c>/<c>oscuro</c>), después el
/// tema guardado en el archivo de preferencias del usuario y, si no hay ninguno, el fondo que anuncia
/// <c>COLORFGBG</c> (oscuro por omisión). Los códigos son truecolor (índigo <c>#4F46E5</c>/<c>#818CF8</c> y violeta
/// <c>#7C3AED</c>/<c>#A78BFA</c>); <see cref="Consola"/> los ignora cuando la terminal no admite ANSI.
/// </para>
/// </summary>
public static class Temas
{
    /// <summary>Variable de entorno con la que se fija el tema sin tocar los archivos del usuario.</summary>
    public const string Variable = "EUREKA_TEMA";

    private const string Carpeta = "eurekabank";
    private const string Archivo = "tema-clicon.txt";

    private static readonly Dictionary<RolColor, ColorRgb> PaletaClara = new()
    {
        [RolColor.Primario] = new ColorRgb(79, 70, 229),    // #4F46E5
        [RolColor.Acento] = new ColorRgb(124, 58, 237),     // #7C3AED
        [RolColor.Texto] = new ColorRgb(15, 23, 42),        // #0F172A
        [RolColor.Apagado] = new ColorRgb(100, 116, 139),   // #64748B
        [RolColor.Borde] = new ColorRgb(148, 163, 184),     // #94A3B8
        [RolColor.Exito] = new ColorRgb(4, 120, 87),        // #047857
        [RolColor.Error] = new ColorRgb(185, 28, 28),       // #B91C1C
        [RolColor.Aviso] = new ColorRgb(180, 83, 9)         // #B45309
    };

    private static readonly Dictionary<RolColor, ColorRgb> PaletaOscura = new()
    {
        [RolColor.Primario] = new ColorRgb(129, 140, 248),  // #818CF8
        [RolColor.Acento] = new ColorRgb(167, 139, 250),    // #A78BFA
        [RolColor.Texto] = new ColorRgb(229, 231, 240),     // #E5E7F0
        [RolColor.Apagado] = new ColorRgb(148, 163, 184),   // #94A3B8
        [RolColor.Borde] = new ColorRgb(76, 84, 128),       // #4C5480
        [RolColor.Exito] = new ColorRgb(16, 185, 129),      // #10B981
        [RolColor.Error] = new ColorRgb(239, 68, 68),       // #EF4444
        [RolColor.Aviso] = new ColorRgb(245, 158, 11)       // #F59E0B
    };

    /// <summary>Solo para las pruebas: archivo de preferencias alterno para no tocar el del usuario.</summary>
    internal static string? ArchivoForzado { get; set; }

    /// <summary>Nombre del tema tal como lo ve el usuario: <c>claro</c> u <c>oscuro</c>.</summary>
    public static string Nombre(Tema tema) => tema == Tema.Claro ? "claro" : "oscuro";

    /// <summary>El otro tema: el que aplica el cambio claro/oscuro de la interfaz.</summary>
    public static Tema Opuesto(Tema tema) => tema == Tema.Claro ? Tema.Oscuro : Tema.Claro;

    /// <summary>Tema que corresponde al nombre escrito; <c>null</c> si no se reconoce.</summary>
    public static Tema? PorNombre(string? valor)
    {
        if (valor is null)
        {
            return null;
        }
        return valor.Trim().ToLower(CultureInfo.InvariantCulture) switch
        {
            "claro" or "light" or "dia" or "día" => Tema.Claro,
            "oscuro" or "dark" or "noche" => Tema.Oscuro,
            _ => null
        };
    }

    /// <summary>Tema con el que arranca la aplicación: entorno, preferencia guardada y, si no, el fondo de la terminal.</summary>
    public static Tema Inicial()
    {
        Tema? configurado = PorNombre(Environment.GetEnvironmentVariable(Variable));
        if (configurado is not null)
        {
            return configurado.Value;
        }
        Tema? guardado = LeerPreferencia();
        if (guardado is not null)
        {
            return guardado.Value;
        }
        return PorFondo();
    }

    /// <summary>Guarda el tema para la próxima ejecución; si no se puede escribir, vale solo para esta sesión.</summary>
    public static void Guardar(Tema tema)
    {
        try
        {
            string archivo = RutaArchivo();
            string? carpeta = Path.GetDirectoryName(archivo);
            if (!string.IsNullOrEmpty(carpeta))
            {
                Directory.CreateDirectory(carpeta);
            }
            File.WriteAllText(archivo, Nombre(tema) + Environment.NewLine);
        }
        catch (IOException)
        {
            // sin permiso de escritura: el tema se queda solo en memoria
        }
        catch (UnauthorizedAccessException)
        {
            // idem
        }
    }

    /// <summary>Color del papel pedido en el tema pedido (lo usan el degradado y los códigos ANSI).</summary>
    public static ColorRgb Rgb(Tema tema, RolColor rol)
    {
        Dictionary<RolColor, ColorRgb> paleta = tema == Tema.Claro ? PaletaClara : PaletaOscura;
        return paleta[rol];
    }

    /// <summary>Código ANSI (parámetros de <c>ESC[...m</c>) del papel pedido.</summary>
    public static string Codigo(Tema tema, RolColor rol)
    {
        ColorRgb color = Rgb(tema, rol);
        return "38;2;" + color.Rojo.ToString(CultureInfo.InvariantCulture)
            + ";" + color.Verde.ToString(CultureInfo.InvariantCulture)
            + ";" + color.Azul.ToString(CultureInfo.InvariantCulture);
    }

    /// <summary>Tema guardado por el usuario, o <c>null</c> si no hay ninguno legible.</summary>
    internal static Tema? LeerPreferencia()
    {
        try
        {
            string archivo = RutaArchivo();
            if (!File.Exists(archivo))
            {
                return null;
            }
            return PorNombre(File.ReadAllText(archivo));
        }
        catch (IOException)
        {
            return null;
        }
        catch (UnauthorizedAccessException)
        {
            return null;
        }
    }

    /// <summary>Fondo claro u oscuro según <c>COLORFGBG</c>; oscuro si la terminal no lo dice.</summary>
    private static Tema PorFondo()
    {
        string? colorFgbg = Environment.GetEnvironmentVariable("COLORFGBG");
        if (!string.IsNullOrWhiteSpace(colorFgbg))
        {
            string[] partes = colorFgbg.Split(';');
            if (int.TryParse(partes[^1].Trim(), NumberStyles.Integer, CultureInfo.InvariantCulture, out int fondo))
            {
                return fondo >= 7 ? Tema.Claro : Tema.Oscuro;
            }
        }
        return Tema.Oscuro;
    }

    private static string RutaArchivo()
    {
        string carpeta = Environment.GetEnvironmentVariable("XDG_CONFIG_HOME")
            ?? Environment.GetFolderPath(Environment.SpecialFolder.ApplicationData);
        if (string.IsNullOrWhiteSpace(carpeta))
        {
            carpeta = ".";
        }
        return ArchivoForzado ?? Path.Combine(carpeta, Carpeta, Archivo);
    }
}
