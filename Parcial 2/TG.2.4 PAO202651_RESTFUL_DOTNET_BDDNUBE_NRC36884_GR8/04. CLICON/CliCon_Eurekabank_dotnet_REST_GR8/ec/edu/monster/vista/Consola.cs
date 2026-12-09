using System.Globalization;
using System.Text;
using System.Text.RegularExpressions;

namespace ec.edu.monster.vista;

/// <summary>
/// Dibujo de la interfaz de consola de EurekaBank (identidad compartida S8): recuadros con título, paneles, menús
/// numerados, tablas alineadas, fichas de resultado y mensajes de color, sobre la paleta indigo/violeta del
/// <see cref="Tema"/> en uso.
///
/// <para>Los colores y los recuadros Unicode se apagan solos cuando la terminal no los admite: con <c>NO_COLOR</c>
/// definida (cualquier valor) o con la salida redirigida (por ejemplo desde el IDE o al guardar la sesión en un
/// archivo) la interfaz se dibuja en texto plano ASCII. <c>EUREKA_COLOR=1</c> fuerza los colores cuando se sabe que la
/// terminal los soporta.</para>
///
/// <para>Las cajas se miden con <see cref="Limite"/>, que respeta <c>COLUMNS</c> para que la tabla de movimientos no se
/// parta en terminales angostas: las columnas más anchas se recortan con puntos suspensivos.</para>
/// </summary>
public static class Consola
{
    /// <summary>Una fila o celda ya preparada: su texto fija el ancho y el color con el que se pinta.</summary>
    /// <param name="Texto">Contenido; si <paramref name="Cruda"/> es verdadero puede venir ya pintado.</param>
    /// <param name="Codigo">Parámetros ANSI del color (<c>null</c>: color de contenido del tema).</param>
    /// <param name="Cruda">El texto ya viene pintado: no se vuelve a pintar (degradado del monograma).</param>
    public sealed record Celda(string Texto, string? Codigo, bool Cruda = false)
    {
        /// <summary>Celda con el color de contenido del tema.</summary>
        public static Celda De(string? texto) => new(texto ?? "", null);

        /// <summary>Celda pintada con un código ANSI de <see cref="Codigo(Tema.Rol)"/>.</summary>
        public static Celda Con(string? texto, string? codigo) => new(texto ?? "", codigo);

        /// <summary>Celda con el texto ya pintado: el panel no añade ni quita colores.</summary>
        public static Celda Pintada(string? texto) => new(texto ?? "", null, true);
    }

    private const string Escape = "\u001B[";
    private const string Reinicio = Escape + "0m";

    private static readonly Regex SecuenciasAnsi = new(@"\u001B\[[0-9;]*m", RegexOptions.Compiled);

    /// <summary>La terminal admite secuencias ANSI: colores y recuadros Unicode.</summary>
    public static bool Color { get; set; } =
        DebeUsarColor(Console.IsOutputRedirected, OperatingSystem.IsWindows(), Environment.GetEnvironmentVariable);

    /// <summary>Tema claro/oscuro en uso.</summary>
    public static Tema Activo { get; set; } = Tema.Inicial();

    /// <summary>Ancho de la terminal en columnas; si es <c>null</c> se toma de <c>COLUMNS</c>.</summary>
    public static int? Columnas { get; set; }

    /// <summary>
    /// Cómo se recuerda el tema al cambiarlo (por omisión, el archivo del perfil del usuario). Las pruebas lo
    /// sustituyen para no escribir fuera de su carpeta temporal y para comprobar que el cambio se guarda.
    /// </summary>
    public static Action<Tema> AlGuardarTema { get; set; } = tema => tema.Guardar();

    /// <summary>Los signos de recuadro Unicode solo se usan cuando la salida es ANSI (terminal moderna en UTF-8).</summary>
    public static bool Unicode => Color;

    /// <summary>Cambia al otro tema y lo recuerda para la próxima ejecución.</summary>
    public static void CambiarTema()
    {
        Activo = Activo.Opuesto;
        AlGuardarTema(Activo);
    }

    /// <summary>Código ANSI del papel pedido, o cadena vacía si la terminal no admite color.</summary>
    public static string Codigo(Tema.Rol rol) => Color ? Activo.Codigo(rol) : "";

    /// <summary>Igual que <see cref="Codigo"/> pero en negrita (títulos y encabezados de tabla).</summary>
    public static string CodigoNegrita(Tema.Rol rol) => Color ? "1;" + Activo.Codigo(rol) : "";

    /// <summary>Envuelve el texto en el código ANSI indicado; sin color devuelve el texto tal cual.</summary>
    public static string Pintar(string? texto, string? codigo)
    {
        if (!Color || string.IsNullOrEmpty(texto) || string.IsNullOrWhiteSpace(codigo))
        {
            return texto ?? "";
        }
        return Escape + codigo + "m" + texto + Reinicio;
    }

    /// <summary>
    /// Pinta el texto con un degradado indigo→violeta carácter a carácter: es el monograma "E" de la marca. Sin color
    /// devuelve el texto tal cual.
    /// </summary>
    public static string Gradiente(string? texto)
    {
        string valor = texto ?? "";
        if (!Color || valor.Length == 0)
        {
            return valor;
        }
        (int r1, int g1, int b1) = Activo.Rgb(Tema.Rol.Primario);
        (int r2, int g2, int b2) = Activo.Rgb(Tema.Rol.Acento);
        double total = Math.Max(1, valor.Length - 1);
        var pintado = new StringBuilder();
        for (int i = 0; i < valor.Length; i++)
        {
            if (valor[i] == ' ')
            {
                pintado.Append(' ');
                continue;
            }
            double paso = i / total;
            string codigo = "38;2;"
                + Mezclar(r1, r2, paso).ToString(CultureInfo.InvariantCulture) + ";"
                + Mezclar(g1, g2, paso).ToString(CultureInfo.InvariantCulture) + ";"
                + Mezclar(b1, b2, paso).ToString(CultureInfo.InvariantCulture);
            pintado.Append(Pintar(valor[i].ToString(), codigo));
        }
        return pintado.ToString();
    }

    /// <summary>Símbolo Unicode cuando la terminal lo admite; el alterno de texto plano en caso contrario.</summary>
    public static string Simbolo(string unicode, string alterno) => Unicode ? unicode : alterno;

    /// <summary>Texto sin las secuencias ANSI: es lo que se mide para alinear recuadros y tablas.</summary>
    public static string Plano(string? texto) => texto is null ? "" : SecuenciasAnsi.Replace(texto, "");

    /// <summary>Ancho útil para recuadros y tablas: el de la terminal (<c>COLUMNS</c>) dentro de límites razonables.</summary>
    public static int Limite()
    {
        int columnas = Columnas ?? AnchoDelEntorno();
        return Math.Max(40, Math.Min(120, columnas - 2));
    }

    /// <summary>Recorta con puntos suspensivos o rellena con espacios hasta el ancho exacto.</summary>
    public static string Ajustar(string? entrada, int ancho) => Ajustar(entrada, ancho, false);

    /// <summary>Igual que <see cref="Ajustar(string?, int)"/> pero alineando a la derecha (importes).</summary>
    public static string Ajustar(string? entrada, int ancho, bool derecha)
    {
        string valor = entrada ?? "";
        if (ancho <= 0)
        {
            return "";
        }
        int visible = Plano(valor).Length;
        if (visible > ancho)
        {
            valor = Plano(valor);
            string puntos = Unicode ? "…" : "...";
            valor = ancho <= puntos.Length ? valor[..ancho] : valor[..(ancho - puntos.Length)] + puntos;
            visible = valor.Length;
        }
        int relleno = ancho - visible;
        return derecha ? new string(' ', relleno) + valor : valor + new string(' ', relleno);
    }

    /// <summary>Encabezado de pantalla: una barra indigo y el título en negrita.</summary>
    public static void Titulo(string? titulo)
    {
        Console.WriteLine();
        Console.WriteLine(Pintar(Simbolo("▌", "|"), Codigo(Tema.Rol.Acento))
            + " " + Pintar((titulo ?? "").Trim(), CodigoNegrita(Tema.Rol.Primario)));
    }

    /// <summary>Recuadro con el título en el borde superior y una fila por línea.</summary>
    public static void Panel(string? titulo, IReadOnlyList<Celda> lineas) =>
        Panel(titulo, lineas, Codigo(Tema.Rol.Primario));

    /// <summary>Recuadro con el color del título indicado (verde en los resultados con éxito).</summary>
    public static void Panel(string? titulo, IReadOnlyList<Celda> lineas, string? codigoTitulo)
    {
        IReadOnlyList<Celda> filas = lineas ?? Array.Empty<Celda>();
        int maximo = Math.Max(24, Limite() - 4);
        string rotulo = Ajustar((titulo ?? "").Trim(), maximo).Trim();

        int ancho = 0;
        foreach (Celda celda in filas)
        {
            ancho = Math.Max(ancho, Plano(celda.Texto).Length);
        }
        ancho = Math.Min(Math.Max(ancho, rotulo.Length), maximo);

        string borde = Pintar(Vertical(), Codigo(Tema.Rol.Borde));
        Console.WriteLine(rotulo.Length == 0
            ? Pintar(SupIzq(), Codigo(Tema.Rol.Borde))
                + Pintar(Horizontal(ancho + 2), Codigo(Tema.Rol.Borde))
                + Pintar(SupDer(), Codigo(Tema.Rol.Borde))
            : Pintar(SupIzq() + " ", Codigo(Tema.Rol.Borde))
                + Pintar(rotulo, codigoTitulo)
                + Pintar(" " + Horizontal(ancho - rotulo.Length), Codigo(Tema.Rol.Borde))
                + Pintar(SupDer(), Codigo(Tema.Rol.Borde)));
        foreach (Celda celda in filas)
        {
            string valor = Ajustar(celda.Texto, ancho);
            Console.WriteLine(borde + " "
                + (celda.Cruda ? valor : Pintar(valor, celda.Codigo ?? Codigo(Tema.Rol.Texto)))
                + " " + borde);
        }
        Console.WriteLine(Pintar(InfIzq() + Horizontal(ancho + 2) + InfDer(), Codigo(Tema.Rol.Borde)));
    }

    /// <summary>
    /// Menú numerado dentro de un recuadro, con la marca del grupo arriba y la opción 0 al final.
    /// </summary>
    /// <param name="titulo">Rótulo del recuadro.</param>
    /// <param name="opciones">Opciones numeradas desde 1.</param>
    /// <param name="textoCero">Texto de la opción 0 (cancelar, salir o cerrar sesión).</param>
    public static void Menu(string titulo, IReadOnlyList<string> opciones, string textoCero) =>
        Menu(titulo, Array.Empty<Celda>(), opciones, textoCero);

    /// <summary>Igual que el anterior con una cabecera de presentación (marca, integrantes, empleado en sesión).</summary>
    public static void Menu(string titulo, IReadOnlyList<Celda> cabecera, IReadOnlyList<string> opciones,
        string textoCero)
    {
        var filas = new List<Celda>();
        if (cabecera is not null)
        {
            filas.AddRange(cabecera);
        }
        for (int i = 0; i < opciones.Count; i++)
        {
            filas.Add(Celda.De((i + 1).ToString(CultureInfo.InvariantCulture) + ". " + opciones[i]));
        }
        filas.Add(Celda.Con("0. " + textoCero, Codigo(Tema.Rol.Apagado)));
        filas.Add(Celda.De(""));
        filas.Add(Celda.Con(Textos.AyudaMenu, Codigo(Tema.Rol.Apagado)));
        Panel(titulo, filas);
    }

    /// <summary>
    /// Tabla con encabezado, filas alineadas y recuadro completo. La columna indicada se alinea a la derecha (los
    /// importes) y las columnas se recortan si no caben en el ancho de la terminal.
    /// </summary>
    public static void Tabla(IReadOnlyList<string> columnas, IReadOnlyList<Celda[]> filas, int columnaDerecha)
    {
        int n = columnas.Count;
        if (n == 0)
        {
            return;
        }
        var anchos = new int[n];
        for (int c = 0; c < n; c++)
        {
            anchos[c] = Plano(columnas[c]).Length;
        }
        foreach (Celda[] fila in filas)
        {
            for (int c = 0; c < n; c++)
            {
                anchos[c] = Math.Max(anchos[c], Plano(Texto(fila, c)).Length);
            }
        }
        int total = 1;
        foreach (int ancho in anchos)
        {
            total += ancho + 3;
        }
        int maximo = Limite();
        while (total > maximo)
        {
            int mayor = 0;
            for (int c = 1; c < n; c++)
            {
                if (anchos[c] > anchos[mayor])
                {
                    mayor = c;
                }
            }
            if (anchos[mayor] <= 4)
            {
                break;
            }
            anchos[mayor]--;
            total--;
        }

        var encabezado = new Celda[n];
        for (int c = 0; c < n; c++)
        {
            encabezado[c] = Celda.De(columnas[c]);
        }
        Console.WriteLine(Borde(anchos, SupIzq(), CruzSup(), SupDer()));
        Console.WriteLine(Fila(encabezado, anchos, columnaDerecha, CodigoNegrita(Tema.Rol.Primario)));
        Console.WriteLine(Borde(anchos, CruzIzq(), Cruz(), CruzDer()));
        foreach (Celda[] fila in filas)
        {
            Console.WriteLine(Fila(fila, anchos, columnaDerecha, null));
        }
        Console.WriteLine(Borde(anchos, InfIzq(), CruzInf(), InfDer()));
        Console.WriteLine();
    }

    /// <summary>
    /// Ficha de resultado: recuadro verde con las líneas <c>etiqueta: valor</c> alineadas. Una línea vacía separa
    /// bloques y una línea sin dos puntos se muestra tal cual.
    /// </summary>
    public static void Ficha(string titulo, IReadOnlyList<string> lineas)
    {
        var pares = new List<(string? Etiqueta, string Valor)>();
        int corte = 0;
        foreach (string linea in lineas ?? Array.Empty<string>())
        {
            string valor = linea ?? "";
            if (string.IsNullOrWhiteSpace(valor))
            {
                pares.Add((null, ""));
                continue;
            }
            int indice = valor.IndexOf(':');
            if (indice <= 0)
            {
                pares.Add(("", valor.Trim()));
                continue;
            }
            string etiqueta = valor[..indice].TrimEnd();
            pares.Add((etiqueta, valor[(indice + 1)..].Trim()));
            corte = Math.Max(corte, etiqueta.Length);
        }

        var filas = new List<Celda>();
        foreach ((string? etiqueta, string valor) in pares)
        {
            if (etiqueta is null)
            {
                filas.Add(Celda.De(""));
            }
            else if (etiqueta.Length == 0)
            {
                filas.Add(Celda.De(valor));
            }
            else
            {
                filas.Add(Celda.De(Ajustar(etiqueta, corte) + "   " + valor));
            }
        }
        Console.WriteLine();
        Panel(titulo, filas, CodigoNegrita(Tema.Rol.Exito));
    }

    /// <summary>Línea de contenido con la sangría de la interfaz.</summary>
    public static void Linea(string? mensaje)
    {
        if (string.IsNullOrWhiteSpace(mensaje))
        {
            Console.WriteLine();
            return;
        }
        Console.WriteLine("  " + Pintar(mensaje, Codigo(Tema.Rol.Texto)));
    }

    /// <summary>Mensaje de éxito en verde.</summary>
    public static void Exito(string? mensaje) =>
        Console.WriteLine("  " + Pintar(Simbolo("✔", "[OK]") + " " + (mensaje ?? ""), Codigo(Tema.Rol.Exito)));

    /// <summary>Mensaje de error en rojo.</summary>
    public static void Error(string? mensaje) =>
        Console.WriteLine("  " + Pintar(Simbolo("✖", "[!]") + " " + (mensaje ?? ""), Codigo(Tema.Rol.Error)));

    /// <summary>Aviso en ámbar.</summary>
    public static void Aviso(string? mensaje) =>
        Console.WriteLine("  " + Pintar(Simbolo("▲", "[!]") + " " + (mensaje ?? ""), Codigo(Tema.Rol.Aviso)));

    /// <summary>Indicador de entrada de datos, sin salto de línea: la respuesta del usuario va en la misma línea.</summary>
    public static string Prompt(string? etiqueta) =>
        "  " + Pintar(Simbolo("❯", ">"), Codigo(Tema.Rol.Acento)) + " "
        + Pintar((etiqueta ?? "") + ": ", CodigoNegrita(Tema.Rol.Primario));

    /// <summary>Indicador de pausa (Enter para continuar), sin salto de línea.</summary>
    public static string Pausa(string? mensaje) =>
        "  " + Pintar(Simbolo("⏎", ">"), Codigo(Tema.Rol.Acento)) + " "
        + Pintar((mensaje ?? "") + " ", Codigo(Tema.Rol.Apagado));

    /// <summary>Detección de color de la terminal: <c>NO_COLOR</c> apaga, <c>EUREKA_COLOR</c> fuerza.</summary>
    internal static bool DebeUsarColor(bool salidaRedirigida, bool windows, Func<string, string?> variable)
    {
        if (variable("NO_COLOR") is not null)
        {
            return false;
        }
        string? forzado = variable("EUREKA_COLOR");
        if (!string.IsNullOrWhiteSpace(forzado))
        {
            string valor = forzado.Trim().ToLowerInvariant();
            return valor is "1" or "si" or "sí" or "true" or "yes" or "on";
        }
        if (salidaRedirigida)
        {
            return false;
        }
        string? term = variable("TERM");
        if (term is not null && term.Trim().Equals("dumb", StringComparison.OrdinalIgnoreCase))
        {
            return false;
        }
        if (windows)
        {
            return variable("WT_SESSION") is not null || variable("ANSICON") is not null
                || variable("TERM_PROGRAM") is not null || variable("COLORTERM") is not null
                || variable("CONEMUANSI") is not null || term is not null;
        }
        return true;
    }

    // ------------------------------------------------------------------ apoyo del dibujo

    private static string Fila(Celda[] fila, int[] anchos, int columnaDerecha, string? codigoForzado)
    {
        var linea = new StringBuilder(Pintar(Vertical(), Codigo(Tema.Rol.Borde)));
        for (int c = 0; c < anchos.Length; c++)
        {
            Celda celda = fila is not null && c < fila.Length && fila[c] is not null ? fila[c] : Celda.De("");
            string valor = Ajustar(celda.Texto, anchos[c], c == columnaDerecha);
            string color = codigoForzado ?? celda.Codigo ?? Codigo(Tema.Rol.Texto);
            linea.Append(' ').Append(celda.Cruda ? valor : Pintar(valor, color))
                .Append(' ').Append(Pintar(Vertical(), Codigo(Tema.Rol.Borde)));
        }
        return linea.ToString();
    }

    private static string Borde(int[] anchos, string izquierda, string medio, string derecha)
    {
        var linea = new StringBuilder(Pintar(izquierda, Codigo(Tema.Rol.Borde)));
        for (int c = 0; c < anchos.Length; c++)
        {
            linea.Append(Pintar(Horizontal(anchos[c] + 2), Codigo(Tema.Rol.Borde)));
            linea.Append(Pintar(c == anchos.Length - 1 ? derecha : medio, Codigo(Tema.Rol.Borde)));
        }
        return linea.ToString();
    }

    private static string Texto(Celda[] fila, int columna) =>
        fila is not null && columna >= 0 && columna < fila.Length && fila[columna] is not null
            ? fila[columna].Texto
            : "";

    private static int Mezclar(int desde, int hasta, double paso) =>
        (int)Math.Round(desde + (hasta - desde) * paso, MidpointRounding.AwayFromZero);

    private static int AnchoDelEntorno()
    {
        string? valor = Environment.GetEnvironmentVariable("COLUMNS");
        if (valor is not null
            && int.TryParse(valor.Trim(), NumberStyles.Integer, CultureInfo.InvariantCulture, out int columnas)
            && columnas > 0)
        {
            return columnas;
        }
        return 100;
    }

    private static string Horizontal(int cantidad) => cantidad <= 0 ? "" : new string(Horizontal(), cantidad);

    private static char Horizontal() => Unicode ? '─' : '-';

    private static string SupIzq() => Unicode ? "╭" : "+";

    private static string SupDer() => Unicode ? "╮" : "+";

    private static string InfIzq() => Unicode ? "╰" : "+";

    private static string InfDer() => Unicode ? "╯" : "+";

    private static string Vertical() => Unicode ? "│" : "|";

    private static string CruzSup() => Unicode ? "┬" : "+";

    private static string CruzInf() => Unicode ? "┴" : "+";

    private static string CruzIzq() => Unicode ? "├" : "+";

    private static string CruzDer() => Unicode ? "┤" : "+";

    private static string Cruz() => Unicode ? "┼" : "+";
}
