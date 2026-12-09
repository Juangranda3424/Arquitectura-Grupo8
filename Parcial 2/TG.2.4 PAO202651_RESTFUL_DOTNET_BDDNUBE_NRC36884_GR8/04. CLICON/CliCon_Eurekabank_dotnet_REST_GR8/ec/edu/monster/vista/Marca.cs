namespace ec.edu.monster.vista;

/// <summary>
/// Marca de EurekaBank en la consola: monograma "E" dentro de una tarjeta cuadrada con degradado indigo→violeta,
/// identidad del Grupo 8 y el tema en uso. Sustituye al arte ASCII de la portada anterior (identidad compartida S8).
/// </summary>
public static class Marca
{
    /// <summary>Portada (about): monograma, marca, subtítulo, integrantes, cliente y ayuda del color.</summary>
    public static void Portada()
    {
        var lineas = new List<Consola.Celda>();
        foreach (string linea in Monograma())
        {
            lineas.Add(Consola.Celda.Pintada(Consola.Gradiente(linea)));
        }
        lineas.Add(Consola.Celda.De(""));
        lineas.Add(Consola.Celda.Con(Textos.Subtitulo, Consola.Codigo(Tema.Rol.Acento)));
        lineas.Add(Consola.Celda.Con(Textos.Integrantes, Consola.Codigo(Tema.Rol.Texto)));
        lineas.Add(Consola.Celda.Con(Textos.Cliente, Consola.Codigo(Tema.Rol.Apagado)));
        lineas.Add(Consola.Celda.De(""));
        lineas.Add(Consola.Celda.Con(TemaActual(), Consola.Codigo(Tema.Rol.Apagado)));
        lineas.Add(Consola.Celda.Con(Textos.AyudaColor, Consola.Codigo(Tema.Rol.Apagado)));
        Consola.Panel(Textos.Cabecera, lineas);
    }

    /// <summary>Tarjeta del empleado en sesión que encabeza el menú principal.</summary>
    public static void Sesion(string empleado)
    {
        Consola.Panel(Textos.SesionActiva,
        [
            Consola.Celda.Con(empleado, Consola.CodigoNegrita(Tema.Rol.Texto)),
            Consola.Celda.Con(Textos.Cabecera + " · " + TemaActual(), Consola.Codigo(Tema.Rol.Apagado))
        ]);
    }

    /// <summary>Tema en uso tal como lo ve el usuario: <c>Tema: oscuro</c>.</summary>
    public static string TemaActual() => Textos.EtiquetaTema + ": " + Consola.Activo.Nombre;

    /// <summary>
    /// Monograma "E" dentro de una tarjeta cuadrada; en texto plano se dibuja con ASCII. Todas las líneas miden lo
    /// mismo para que la tarjeta quede cuadrada.
    /// </summary>
    public static IReadOnlyList<string> Monograma()
    {
        if (!Consola.Unicode)
        {
            return new[]
            {
                "+--------+",
                "|  ####  |",
                "|  #     |",
                "|  ###   |",
                "|  #     |",
                "|  ####  |",
                "+--------+"
            };
        }
        return new[]
        {
            "╭────────╮",
            "│  ████  │",
            "│  █     │",
            "│  ███   │",
            "│  █     │",
            "│  ████  │",
            "╰────────╯"
        };
    }

    /// <summary>Cabecera de marca (subtítulo, integrantes, cliente y tema) que acompaña al recuadro de acceso.</summary>
    public static IReadOnlyList<Consola.Celda> Cabecera() =>
    [
        Consola.Celda.Con(Textos.Subtitulo, Consola.Codigo(Tema.Rol.Acento)),
        Consola.Celda.Con(Textos.Integrantes, Consola.Codigo(Tema.Rol.Apagado)),
        Consola.Celda.Con(Textos.Cliente, Consola.Codigo(Tema.Rol.Apagado)),
        Consola.Celda.Con(Textos.NombreAplicacion + " · " + TemaActual(), Consola.Codigo(Tema.Rol.Apagado)),
        Consola.Celda.De("")
    ];
}
