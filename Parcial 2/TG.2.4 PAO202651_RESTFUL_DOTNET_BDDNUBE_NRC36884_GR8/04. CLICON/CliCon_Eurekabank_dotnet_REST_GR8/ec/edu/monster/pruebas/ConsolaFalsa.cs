using ec.edu.monster.vista;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>
/// La consola es global del proceso: todas las pruebas que la reemplazan van en esta colección, que no se ejecuta en
/// paralelo. Las demás pruebas no usan la consola (las vistas se sustituyen con Moq).
/// </summary>
[CollectionDefinition(Nombre, DisableParallelization = true)]
public sealed class ColeccionConsola
{
    public const string Nombre = "Consola";
}

/// <summary>
/// Reemplaza la entrada, la salida y el error estándar mientras vive y los restaura al terminar. La entrada son líneas
/// separadas por salto de línea; al agotarse, la lectura devuelve <c>null</c> (como un <c>stdin</c> cerrado).
///
/// <para>Fija además las condiciones de la interfaz para que el texto esperado no dependa del equipo: 100 columnas,
/// texto plano (sin ANSI), tema oscuro y el guardado del tema en memoria (nunca en el perfil del usuario).</para>
/// </summary>
internal sealed class ConsolaFalsa : IDisposable
{
    private const int Ancho = 100;

    private readonly TextReader _entradaOriginal = Console.In;
    private readonly TextWriter _salidaOriginal = Console.Out;
    private readonly TextWriter _errorOriginal = Console.Error;
    private readonly StringWriter _salida = new();
    private readonly StringWriter _error = new();
    private readonly Tema _temaOriginal = Consola.Activo;
    private readonly bool _colorOriginal = Consola.Color;
    private readonly int? _columnasOriginales = Consola.Columnas;
    private readonly Action<Tema> _guardarOriginal = Consola.AlGuardarTema;

    public ConsolaFalsa(params string[] lineasDeEntrada)
    {
        Consola.Columnas = Ancho;
        Consola.Color = false;
        Consola.Activo = Tema.Oscuro;
        Consola.AlGuardarTema = TemasGuardados.Add;

        Console.SetIn(new StringReader(lineasDeEntrada.Length == 0 ? "" : string.Join("\n", lineasDeEntrada) + "\n"));
        Console.SetOut(_salida);
        Console.SetError(_error);
    }

    /// <summary>Temas que la interfaz mandó guardar (el archivo del perfil no se toca en las pruebas).</summary>
    public List<Tema> TemasGuardados { get; } = new();

    /// <summary>Lo escrito en la salida, con los fines de línea normalizados a LF.</summary>
    public string Salida => _salida.ToString().Replace("\r\n", "\n");

    public string Error => _error.ToString().Replace("\r\n", "\n");

    public void Dispose()
    {
        Console.SetIn(_entradaOriginal);
        Console.SetOut(_salidaOriginal);
        Console.SetError(_errorOriginal);
        Consola.Columnas = _columnasOriginales;
        Consola.Color = _colorOriginal;
        Consola.Activo = _temaOriginal;
        Consola.AlGuardarTema = _guardarOriginal;
    }
}
