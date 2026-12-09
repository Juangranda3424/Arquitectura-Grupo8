using System.Globalization;

namespace ec.edu.monster.vista;

/// <summary>
/// Tema de la interfaz de consola de EurekaBank: los colores de la paleta compartida (identidad S8, modo claro/oscuro)
/// y cómo se recuerda la elección entre ejecuciones.
///
/// <para>El tema se elige en este orden: la variable de entorno <c>EUREKA_TEMA</c> (<c>claro</c>/<c>oscuro</c>), el tema
/// guardado en <c>~/.eurekabank/tema-clicon-rest-dotnet.txt</c> (cada cliente de consola recuerda el suyo) y, si no hay
/// ninguno, el fondo que anuncia <c>COLORFGBG</c> (oscuro por omisión). Los colores son de 24 bits (truecolor), los que
/// entienden las terminales actuales; <see cref="Consola"/> los ignora cuando la terminal no admite ANSI.</para>
/// </summary>
public sealed class Tema
{
    /// <summary>Papeles de color que la interfaz le pide al tema (indigo, violeta, textos y semánticos).</summary>
    public enum Rol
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

    /// <summary>Variable de entorno con la que se fija el tema sin tocar los archivos del usuario.</summary>
    public const string Variable = "EUREKA_TEMA";

    private const string Carpeta = ".eurekabank";
    private const string Archivo = "tema-clicon-rest-dotnet.txt";

    /// <summary>Modo claro: fondo claro de la terminal (paleta clara de S8).</summary>
    public static readonly Tema Claro = new("claro", new Dictionary<Rol, (int R, int G, int B)>
    {
        [Rol.Primario] = (79, 70, 229),    // #4F46E5
        [Rol.Acento] = (124, 58, 237),     // #7C3AED
        [Rol.Texto] = (15, 23, 42),        // #0F172A
        [Rol.Apagado] = (100, 116, 139),   // #64748B
        [Rol.Borde] = (148, 163, 184),     // #94A3B8: el #E2E8F0 de S8 no se lee en una terminal clara
        [Rol.Exito] = (16, 185, 129),      // #10B981
        [Rol.Error] = (239, 68, 68),       // #EF4444
        [Rol.Aviso] = (245, 158, 11)       // #F59E0B
    });

    /// <summary>Modo oscuro: fondo oscuro de la terminal (paleta oscura de S8).</summary>
    public static readonly Tema Oscuro = new("oscuro", new Dictionary<Rol, (int R, int G, int B)>
    {
        [Rol.Primario] = (129, 140, 248),  // #818CF8
        [Rol.Acento] = (167, 139, 250),    // #A78BFA
        [Rol.Texto] = (229, 231, 240),     // #E5E7F0
        [Rol.Apagado] = (148, 163, 184),   // #94A3B8
        [Rol.Borde] = (57, 69, 110),       // #263056 aclarado para que el recuadro se vea
        [Rol.Exito] = (16, 185, 129),      // #10B981
        [Rol.Error] = (239, 68, 68),       // #EF4444
        [Rol.Aviso] = (245, 158, 11)       // #F59E0B
    });

    private readonly Dictionary<Rol, (int R, int G, int B)> _colores;

    private Tema(string nombre, Dictionary<Rol, (int R, int G, int B)> colores)
    {
        Nombre = nombre;
        _colores = colores;
    }

    /// <summary>Nombre del tema tal como lo ve el usuario: <c>claro</c> u <c>oscuro</c>.</summary>
    public string Nombre { get; }

    /// <summary>El otro tema, para el interruptor claro/oscuro.</summary>
    public Tema Opuesto => ReferenceEquals(this, Claro) ? Oscuro : Claro;

    /// <summary>Color del papel pedido como componentes RGB (0-255).</summary>
    public (int R, int G, int B) Rgb(Rol rol) => _colores[rol];

    /// <summary>Código ANSI (parámetros de <c>ESC[...m</c>) del papel pedido, en truecolor.</summary>
    public string Codigo(Rol rol)
    {
        (int r, int g, int b) = _colores[rol];
        return "38;2;" + r.ToString(CultureInfo.InvariantCulture) + ";"
            + g.ToString(CultureInfo.InvariantCulture) + ";"
            + b.ToString(CultureInfo.InvariantCulture);
    }

    /// <summary>Tema que corresponde al nombre escrito; <c>null</c> si no se reconoce.</summary>
    public static Tema? PorNombre(string? valor)
    {
        if (valor is null)
        {
            return null;
        }
        return valor.Trim().ToLowerInvariant() switch
        {
            "claro" or "light" or "dia" or "día" => Claro,
            "oscuro" or "dark" or "noche" => Oscuro,
            _ => null
        };
    }

    /// <summary>Tema con el que arranca la aplicación (entorno, tema guardado y, si no hay, el fondo de la terminal).</summary>
    public static Tema Inicial() =>
        Tema.PorNombre(Environment.GetEnvironmentVariable(Variable))
        ?? LeerArchivo(RutaPredefinida())
        ?? PorFondo(Environment.GetEnvironmentVariable("COLORFGBG"));

    /// <summary>Fondo claro u oscuro según <c>COLORFGBG</c>; oscuro si la terminal no lo dice.</summary>
    public static Tema PorFondo(string? colorFgbg)
    {
        if (colorFgbg is not null)
        {
            string[] partes = colorFgbg.Split(';');
            if (int.TryParse(partes[^1].Trim(), NumberStyles.Integer, CultureInfo.InvariantCulture, out int fondo))
            {
                return fondo >= 7 ? Claro : Oscuro;
            }
        }
        return Oscuro;
    }

    /// <summary>Guarda este tema para la próxima ejecución; si no se puede escribir, vale solo para esta sesión.</summary>
    public void Guardar() => GuardarArchivo(RutaPredefinida());

    /// <summary>Guarda este tema en el archivo indicado.</summary>
    public void GuardarArchivo(string ruta)
    {
        try
        {
            string? carpeta = Path.GetDirectoryName(ruta);
            if (!string.IsNullOrEmpty(carpeta))
            {
                Directory.CreateDirectory(carpeta);
            }
            File.WriteAllText(ruta, Nombre + Environment.NewLine);
        }
        catch (Exception e) when (e is IOException or UnauthorizedAccessException or NotSupportedException
            or ArgumentException)
        {
            // sin permiso de escritura: el tema se queda solo en memoria
        }
    }

    /// <summary>Tema guardado en el archivo indicado, o <c>null</c> si no existe o no se reconoce.</summary>
    public static Tema? LeerArchivo(string ruta)
    {
        try
        {
            return File.Exists(ruta) ? PorNombre(File.ReadAllText(ruta)) : null;
        }
        catch (Exception e) when (e is IOException or UnauthorizedAccessException or NotSupportedException
            or ArgumentException)
        {
            return null;
        }
    }

    /// <summary>Archivo donde cada cliente de consola recuerda su tema (fuera del repositorio, en el perfil).</summary>
    public static string RutaPredefinida() => Path.Combine(
        Environment.GetFolderPath(Environment.SpecialFolder.UserProfile), Carpeta, Archivo);

    public override bool Equals(object? otro) => otro is Tema tema && tema.Nombre == Nombre;

    public override int GetHashCode() => Nombre.GetHashCode(StringComparison.Ordinal);

    public override string ToString() => Nombre;
}
