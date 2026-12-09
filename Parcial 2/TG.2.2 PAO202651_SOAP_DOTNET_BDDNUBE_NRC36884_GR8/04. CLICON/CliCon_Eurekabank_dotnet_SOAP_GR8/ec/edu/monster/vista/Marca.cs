namespace ec.edu.monster.vista;

/// <summary>
/// Marca de EurekaBank en la consola: monograma "E" de vectores en un recuadro con degradado índigo→violeta, identidad
/// del Grupo 8 y el tema en uso. Con la interfaz en color sustituye al arte ASCII de la portada anterior (identidad
/// compartida S8); en texto plano la portada conserva el arte junto a la misma identidad.
/// </summary>
public static class Marca
{
    /// <summary>Portada (about): monograma, marca, subtítulo, integrantes, cliente y ayuda del tema.</summary>
    public static void Portada()
    {
        if (!Consola.Color)
        {
            Console.WriteLine(Textos.PortadaConIdentidad);
            return;
        }

        var lineas = new List<Consola.Celda>();
        int fila = 0;
        foreach (string trazo in Monograma())
        {
            lineas.Add(Consola.Celda.Con(trazo,
                Consola.Codigo(fila == 1 ? RolColor.Acento : RolColor.Primario)));
            fila++;
        }
        lineas.Add(Consola.Celda.De(""));
        lineas.Add(Consola.Celda.Con(Consola.Degradado(Textos.MarcaCabecera), null));
        lineas.Add(Consola.Celda.Con(Textos.Subtitulo, Consola.Codigo(RolColor.Acento)));
        lineas.Add(Consola.Celda.Con(Textos.Integrantes, Consola.Codigo(RolColor.Texto)));
        lineas.Add(Consola.Celda.Con(Textos.Cliente, Consola.Codigo(RolColor.Apagado)));
        lineas.Add(Consola.Celda.De(""));
        lineas.Add(Consola.Celda.Con(TemaActual(), Consola.Codigo(RolColor.Apagado)));
        lineas.Add(Consola.Celda.Con(Textos.AyudaTema, Consola.Codigo(RolColor.Apagado)));
        lineas.Add(Consola.Celda.Con(Textos.AyudaColor, Consola.Codigo(RolColor.Apagado)));
        Consola.Panel("", lineas);
    }

    /// <summary>Tarjeta del empleado en sesión que encabeza el menú principal.</summary>
    public static void Sesion(string empleado)
    {
        Consola.Panel(Textos.SesionActiva, new List<Consola.Celda>
        {
            Consola.Celda.Con(empleado, Consola.CodigoNegrita(RolColor.Texto)),
            Consola.Celda.Con(Consola.Degradado(Textos.MarcaCabecera), null),
            Consola.Celda.Con(Textos.Cliente + " · " + TemaActual(), Consola.Codigo(RolColor.Apagado))
        });
    }

    /// <summary>Marca y subtítulo con los que se encabeza la pantalla de acceso.</summary>
    public static IReadOnlyList<Consola.Celda> Acceso() =>
    [
        Consola.Celda.Con(Consola.Degradado(Textos.MarcaCabecera), null),
        Consola.Celda.Con(Textos.Subtitulo, Consola.Codigo(RolColor.Acento)),
        Consola.Celda.Con(Textos.Integrantes, Consola.Codigo(RolColor.Apagado)),
        Consola.Celda.Con(Textos.Cliente, Consola.Codigo(RolColor.Apagado)),
        Consola.Celda.De("")
    ];

    /// <summary>Tema en uso tal como lo ve el usuario: <c>Tema: oscuro</c>.</summary>
    public static string TemaActual() => Textos.Tema + ": " + Temas.Nombre(Consola.TemaActual);

    /// <summary>Monograma "E" dentro de una tarjeta cuadrada; sin Unicode se dibuja con ASCII.</summary>
    private static IReadOnlyList<string> Monograma()
    {
        if (!Consola.Unicode)
        {
            return ["+------+", "|  E   |", "+------+"];
        }
        return ["▟▀▀▀▀▀▀▙", "█   E  █", "▙▄▄▄▄▄▄▟"];
    }
}
