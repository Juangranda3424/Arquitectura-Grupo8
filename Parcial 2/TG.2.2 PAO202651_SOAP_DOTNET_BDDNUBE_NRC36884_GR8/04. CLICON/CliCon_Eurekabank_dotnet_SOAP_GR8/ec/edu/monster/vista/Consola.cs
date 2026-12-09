using System.Globalization;
using System.Text;

namespace ec.edu.monster.vista;

/// <summary>
/// Dibujo de la interfaz de consola de EurekaBank (identidad compartida S8): recuadros con título, paneles, menús
/// numerados, tablas alineadas, fichas de resultado y mensajes de color, sobre la paleta índigo/violeta del
/// <see cref="Temas"/> en uso.
/// <para>
/// Los colores y los recuadros Unicode se apagan solos cuando la terminal no los admite: con <c>NO_COLOR</c>
/// definida (cualquier valor) o con la salida redirigida la interfaz se dibuja en texto plano ASCII.
/// <c>EUREKA_COLOR=1</c> fuerza los colores cuando se sabe que la terminal los soporta.
/// </para>
/// <para>
/// Las cajas se miden con <see cref="Limite"/>, que respeta <c>COLUMNS</c> para que la tabla de movimientos no se
/// parta en terminales angostas: las columnas más anchas se recortan con puntos suspensivos. Los anchos se calculan
/// con <see cref="Largo"/>, que ignora las secuencias ANSI, para que un texto con degradado no descuadre el recuadro.
/// </para>
/// </summary>
public static class Consola
{
    /// <summary>Una fila o celda ya preparada: su texto fija el ancho y el color con el que se pinta.</summary>
    public readonly record struct Celda(string Texto, string? Color)
    {
        /// <summary>Texto con el color de contenido del tema.</summary>
        public static Celda De(string texto) => new(texto, null);

        /// <summary>Texto pintado con un código ANSI de <see cref="Consola.Codigo"/>; <c>null</c> deja el texto tal cual.</summary>
        public static Celda Con(string texto, string? color) => new(texto, color);
    }

    private const char Esc = '\u001b';
    private const string Prefijo = "\u001b[";
    private const string Reset = "\u001b[0m";

    private static bool? _colorForzado;
    private static Tema _tema = Temas.Inicial();

    /// <summary>La terminal admite secuencias ANSI (colores, recuadros y símbolos).</summary>
    public static bool Color => _colorForzado ?? DetectarColor();

    /// <summary>Los signos de recuadro Unicode solo se usan cuando la salida es ANSI (terminal moderna en UTF-8).</summary>
    public static bool Unicode => Color;

    /// <summary>Tema en uso.</summary>
    public static Tema TemaActual => _tema;

    /// <summary>Cambia al otro tema y lo recuerda para la próxima ejecución.</summary>
    public static void CambiarTema()
    {
        _tema = Temas.Opuesto(_tema);
        Temas.Guardar(_tema);
    }

    /// <summary>Código ANSI del papel pedido, o cadena vacía si la terminal no admite color.</summary>
    public static string Codigo(RolColor rol) => Color ? Temas.Codigo(_tema, rol) : "";

    /// <summary>Igual que <see cref="Codigo"/> pero en negrita (títulos y encabezados de tabla).</summary>
    public static string CodigoNegrita(RolColor rol) => Color ? "1;" + Temas.Codigo(_tema, rol) : "";

    /// <summary>Texto con el color indicado; sin color, el texto tal cual.</summary>
    public static string Pintar(string? texto, string? codigo)
    {
        string valor = Texto(texto);
        if (valor.Length == 0 || !Color || string.IsNullOrWhiteSpace(codigo))
        {
            return valor;
        }
        return Prefijo + codigo + "m" + valor + Reset;
    }

    /// <summary>
    /// Texto con el degradado índigo→violeta de la marca, carácter por carácter y en negrita. Es el recurso con el que
    /// la consola reproduce el degradado del logotipo cuando la terminal admite truecolor.
    /// </summary>
    public static string Degradado(string? texto)
    {
        string valor = Texto(texto);
        if (!Color || valor.Length == 0)
        {
            return valor;
        }
        ColorRgb desde = Temas.Rgb(_tema, RolColor.Primario);
        ColorRgb hasta = Temas.Rgb(_tema, RolColor.Acento);
        var linea = new StringBuilder(Prefijo + "1m", valor.Length * 20);
        for (int i = 0; i < valor.Length; i++)
        {
            double avance = valor.Length == 1 ? 0 : (double)i / (valor.Length - 1);
            int rojo = (int)Math.Round(desde.Rojo + (hasta.Rojo - desde.Rojo) * avance);
            int verde = (int)Math.Round(desde.Verde + (hasta.Verde - desde.Verde) * avance);
            int azul = (int)Math.Round(desde.Azul + (hasta.Azul - desde.Azul) * avance);
            linea.Append(Prefijo).Append("38;2;")
                .Append(rojo.ToString(CultureInfo.InvariantCulture)).Append(';')
                .Append(verde.ToString(CultureInfo.InvariantCulture)).Append(';')
                .Append(azul.ToString(CultureInfo.InvariantCulture)).Append('m')
                .Append(valor[i]);
        }
        return linea.Append(Reset).ToString();
    }

    /// <summary>Símbolo Unicode cuando la terminal lo admite; el alterno de texto plano en caso contrario.</summary>
    public static string Simbolo(string unicode, string alterno) => Unicode ? unicode : alterno;

    /// <summary>Ancho útil para recuadros y tablas: el de la terminal (<c>COLUMNS</c>) dentro de límites razonables.</summary>
    public static int Limite()
    {
        int columnas = 100;
        string? valor = Environment.GetEnvironmentVariable("COLUMNS");
        if (!string.IsNullOrWhiteSpace(valor)
            && int.TryParse(valor.Trim(), NumberStyles.Integer, CultureInfo.InvariantCulture, out int ancho))
        {
            columnas = ancho;
        }
        return Math.Max(40, Math.Min(120, columnas - 2));
    }

    /// <summary>Columnas que ocupa un texto en la pantalla, sin contar las secuencias ANSI.</summary>
    public static int Largo(string? texto)
    {
        string valor = Texto(texto);
        int largo = 0;
        for (int i = 0; i < valor.Length; i++)
        {
            if (valor[i] == Esc)
            {
                i = SaltarSecuencia(valor, i);
                continue;
            }
            largo++;
        }
        return largo;
    }

    /// <summary>Recorta con puntos suspensivos o rellena con espacios hasta el ancho exacto.</summary>
    public static string Ajustar(string? entrada, int ancho) => Ajustar(entrada, ancho, false);

    /// <summary>Igual que <see cref="Ajustar(string, int)"/> pero alineando a la derecha (importes).</summary>
    public static string Ajustar(string? entrada, int ancho, bool derecha)
    {
        if (ancho <= 0)
        {
            return "";
        }
        string valor = Recortar(Texto(entrada), ancho);
        int relleno = ancho - Largo(valor);
        string hueco = new string(' ', Math.Max(0, relleno));
        return derecha ? hueco + valor : valor + hueco;
    }

    /// <summary>Encabezado de pantalla: el título en índigo sobre una regla del ancho útil.</summary>
    public static void Titulo(string titulo)
    {
        string rotulo = Ajustar(Texto(titulo).Trim(), Limite() - 4).Trim();
        int relleno = Math.Max(0, Limite() - Largo(rotulo) - 4);
        Console.WriteLine();
        Console.WriteLine(Pintar(Horizontal() + Horizontal() + " ", Codigo(RolColor.Borde))
            + Pintar(rotulo, CodigoNegrita(RolColor.Primario))
            + Pintar(" " + Repetir(Horizontal(), relleno), Codigo(RolColor.Borde)));
    }

    /// <summary>Recuadro con título en el borde superior y una fila por línea.</summary>
    public static void Panel(string? titulo, IReadOnlyList<Celda> lineas) =>
        Panel(titulo, lineas, Codigo(RolColor.Primario));

    /// <summary>Recuadro con el color del título indicado (verde en los resultados con éxito).</summary>
    public static void Panel(string? titulo, IReadOnlyList<Celda> lineas, string? codigoTitulo)
    {
        int maximo = Math.Max(24, Limite() - 4);
        string rotulo = Ajustar(Texto(titulo).Trim(), maximo).Trim();

        int ancho = 0;
        foreach (Celda celda in lineas)
        {
            ancho = Math.Max(ancho, Largo(celda.Texto));
        }
        ancho = Math.Min(Math.Max(ancho, rotulo.Length), maximo);

        string borde = Pintar(Vertical(), Codigo(RolColor.Borde));
        Console.WriteLine(rotulo.Length == 0
            ? Pintar(SupIzq(), Codigo(RolColor.Borde))
                + Pintar(Repetir(Horizontal(), ancho + 2), Codigo(RolColor.Borde))
                + Pintar(SupDer(), Codigo(RolColor.Borde))
            : Pintar(SupIzq() + " ", Codigo(RolColor.Borde)) + Pintar(rotulo, codigoTitulo)
                + Pintar(" " + Repetir(Horizontal(), ancho - rotulo.Length), Codigo(RolColor.Borde))
                + Pintar(SupDer(), Codigo(RolColor.Borde)));
        foreach (Celda celda in lineas)
        {
            Console.WriteLine(borde + " " + Pintar(Ajustar(celda.Texto, ancho), ColorDe(celda)) + " " + borde);
        }
        Console.WriteLine(Pintar(InfIzq() + Repetir(Horizontal(), ancho + 2) + InfDer(), Codigo(RolColor.Borde)));
    }

    /// <summary>
    /// Menú numerado dentro de un recuadro, con las líneas de presentación arriba y la opción 0 al final.
    /// </summary>
    /// <param name="titulo">Rótulo del recuadro.</param>
    /// <param name="cabecera">Líneas de presentación (marca, integrantes, empleado en sesión).</param>
    /// <param name="opciones">Opciones numeradas desde 1.</param>
    /// <param name="textoCero">Texto de la opción 0 (cancelar, salir o cerrar sesión).</param>
    public static void Menu(string titulo, IReadOnlyList<Celda> cabecera, IReadOnlyList<string> opciones,
        string textoCero)
    {
        var filas = new List<Celda>(cabecera);
        for (int i = 0; i < opciones.Count; i++)
        {
            filas.Add(Celda.De((i + 1) + ". " + opciones[i]));
        }
        filas.Add(Celda.Con("0. " + textoCero, Codigo(RolColor.Apagado)));
        filas.Add(Celda.De(""));
        filas.Add(Celda.Con(Textos.AyudaMenu, Codigo(RolColor.Apagado)));
        Panel(titulo, filas);
    }

    /// <summary>Menú sin cabecera de presentación.</summary>
    public static void Menu(string titulo, IReadOnlyList<string> opciones, string textoCero) =>
        Menu(titulo, [], opciones, textoCero);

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
            anchos[c] = Largo(columnas[c]);
        }
        foreach (Celda[] fila in filas)
        {
            for (int c = 0; c < n; c++)
            {
                anchos[c] = Math.Max(anchos[c], Largo(Texto(fila, c)));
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
            encabezado[c] = Celda.De(Texto(columnas[c]));
        }
        Console.WriteLine(BordeTabla(anchos, SupIzq(), CruzSup(), SupDer()));
        Console.WriteLine(FilaTabla(encabezado, anchos, columnaDerecha, CodigoNegrita(RolColor.Primario)));
        Console.WriteLine(BordeTabla(anchos, CruzIzq(), Cruz(), CruzDer()));
        foreach (Celda[] fila in filas)
        {
            Console.WriteLine(FilaTabla(fila, anchos, columnaDerecha, null));
        }
        Console.WriteLine(BordeTabla(anchos, InfIzq(), CruzInf(), InfDer()));
        Console.WriteLine();
    }

    /// <summary>
    /// Ficha de resultado: recuadro verde con las líneas <c>etiqueta: valor</c> alineadas. Una línea vacía separa
    /// bloques y una línea sin dos puntos se muestra tal cual.
    /// </summary>
    public static void Ficha(string titulo, IReadOnlyList<string> lineas)
    {
        var pares = new List<string[]?>();
        int corte = 0;
        foreach (string linea in lineas)
        {
            string valor = Texto(linea);
            if (string.IsNullOrWhiteSpace(valor))
            {
                pares.Add(null);
                continue;
            }
            int indice = valor.IndexOf(':');
            if (indice <= 0)
            {
                pares.Add(new[] { "", valor.Trim() });
                continue;
            }
            string etiqueta = valor.Substring(0, indice).TrimEnd();
            pares.Add(new[] { etiqueta, valor.Substring(indice + 1).Trim() });
            corte = Math.Max(corte, etiqueta.Length);
        }

        var filas = new List<Celda>(pares.Count);
        foreach (string[]? par in pares)
        {
            if (par is null)
            {
                filas.Add(Celda.De(""));
            }
            else if (par[0].Length == 0)
            {
                filas.Add(Celda.De(par[1]));
            }
            else
            {
                filas.Add(Celda.De(Ajustar(par[0] + ":", corte + 1) + "  " + par[1]));
            }
        }
        Console.WriteLine();
        Panel(titulo, filas, CodigoNegrita(RolColor.Exito));
    }

    /// <summary>Línea de contenido con la sangría de la interfaz.</summary>
    public static void Linea(string? mensaje)
    {
        if (string.IsNullOrWhiteSpace(mensaje))
        {
            Console.WriteLine();
            return;
        }
        Console.WriteLine("  " + Pintar(mensaje, Codigo(RolColor.Texto)));
    }

    /// <summary>Mensaje de confirmación en verde.</summary>
    public static void Exito(string mensaje) =>
        Console.WriteLine("  " + Pintar(Simbolo("✔", "[OK]") + " " + Texto(mensaje), Codigo(RolColor.Exito)));

    /// <summary>Mensaje de error en rojo.</summary>
    public static void Error(string mensaje) =>
        Console.WriteLine("  " + Pintar(Simbolo("✖", "[!]") + " " + Texto(mensaje), Codigo(RolColor.Error)));

    /// <summary>Aviso en ámbar.</summary>
    public static void Aviso(string mensaje) =>
        Console.WriteLine("  " + Pintar(Simbolo("▲", "[!]") + " " + Texto(mensaje), Codigo(RolColor.Aviso)));

    /// <summary>Indicador de entrada de datos, sin salto de línea: la respuesta del usuario va en la misma línea.</summary>
    public static string Prompt(string etiqueta) =>
        "  " + Pintar(Simbolo("❯", ">"), Codigo(RolColor.Acento)) + " "
        + Pintar(Texto(etiqueta) + ": ", CodigoNegrita(RolColor.Primario));

    /// <summary>Indicador de pausa (Enter para continuar), sin salto de línea.</summary>
    public static string Pausa(string mensaje) =>
        "  " + Pintar(Simbolo("⏎", ">"), Codigo(RolColor.Acento)) + " "
        + Pintar(Texto(mensaje) + " ", Codigo(RolColor.Apagado));

    /// <summary>Solo para las pruebas: fija el modo de color (o lo devuelve a la detección con <c>null</c>).</summary>
    internal static void Forzar(bool? color) => _colorForzado = color;

    /// <summary>Solo para las pruebas: fija el tema en uso sin guardarlo en el archivo de preferencias.</summary>
    internal static void FijarTema(Tema tema) => _tema = tema;

    /// <summary>Solo para las pruebas: devuelve la detección de color, el tema y la preferencia a su estado inicial.</summary>
    internal static void Restablecer()
    {
        _colorForzado = null;
        _tema = Temas.Inicial();
        Temas.ArchivoForzado = null;
    }

    // ------------------------------------------------------------------ recuadros y colores de apoyo

    /// <summary>
    /// Recorta el texto hasta el ancho pedido. Un texto con color y demasiado largo se recorta en texto plano para que
    /// la columna siga cuadrando (las secuencias ANSI no ocupan lugar pero sí se intercalan en la cadena).
    /// </summary>
    private static string Recortar(string valor, int ancho)
    {
        int largo = Largo(valor);
        if (largo <= ancho)
        {
            return valor;
        }
        string plano = SinSecuencias(valor);
        string puntos = Unicode ? "…" : "...";
        if (ancho <= puntos.Length)
        {
            return plano.Substring(0, ancho);
        }
        return plano.Substring(0, ancho - puntos.Length) + puntos;
    }

    private static string FilaTabla(Celda[]? fila, int[] anchos, int columnaDerecha, string? codigoForzado)
    {
        var linea = new StringBuilder(Pintar(Vertical(), Codigo(RolColor.Borde)));
        for (int c = 0; c < anchos.Length; c++)
        {
            Celda celda = fila is not null && c < fila.Length ? fila[c] : Celda.De("");
            string valor = Ajustar(celda.Texto, anchos[c], c == columnaDerecha);
            string? color = codigoForzado ?? ColorDe(celda);
            linea.Append(' ').Append(Pintar(valor, color)).Append(' ')
                .Append(Pintar(Vertical(), Codigo(RolColor.Borde)));
        }
        return linea.ToString();
    }

    private static string BordeTabla(int[] anchos, string izquierda, string medio, string derecha)
    {
        var linea = new StringBuilder(Pintar(izquierda, Codigo(RolColor.Borde)));
        for (int c = 0; c < anchos.Length; c++)
        {
            linea.Append(Pintar(Repetir(Horizontal(), anchos[c] + 2), Codigo(RolColor.Borde)));
            linea.Append(Pintar(c == anchos.Length - 1 ? derecha : medio, Codigo(RolColor.Borde)));
        }
        return linea.ToString();
    }

    /// <summary>Color de la celda: el suyo, ninguno si ya viene pintada (degradado) y el del contenido si no.</summary>
    private static string? ColorDe(Celda celda) =>
        celda.Color ?? (celda.Texto.Contains(Esc) ? null : Codigo(RolColor.Texto));

    private static string Texto(string? valor) => valor ?? "";

    private static string Texto(Celda[] fila, int columna) =>
        fila is not null && columna >= 0 && columna < fila.Length ? Texto(fila[columna].Texto) : "";

    /// <summary>Posición del último carácter de la secuencia ANSI que empieza en <paramref name="inicio"/>.</summary>
    private static int SaltarSecuencia(string valor, int inicio)
    {
        int i = inicio + 1;
        if (i >= valor.Length || valor[i] != '[')
        {
            return inicio;
        }
        i++;
        while (i < valor.Length && valor[i] != 'm')
        {
            i++;
        }
        return Math.Min(i, valor.Length - 1);
    }

    private static string SinSecuencias(string valor)
    {
        var linea = new StringBuilder(valor.Length);
        for (int i = 0; i < valor.Length; i++)
        {
            if (valor[i] == Esc)
            {
                i = SaltarSecuencia(valor, i);
                continue;
            }
            linea.Append(valor[i]);
        }
        return linea.ToString();
    }

    private static string Repetir(string patron, int veces)
    {
        if (veces <= 0)
        {
            return "";
        }
        var linea = new StringBuilder(patron.Length * veces);
        for (int i = 0; i < veces; i++)
        {
            linea.Append(patron);
        }
        return linea.ToString();
    }

    private static string SupIzq() => Unicode ? "╭" : "+";

    private static string SupDer() => Unicode ? "╮" : "+";

    private static string InfIzq() => Unicode ? "╰" : "+";

    private static string InfDer() => Unicode ? "╯" : "+";

    private static string Vertical() => Unicode ? "│" : "|";

    private static string Horizontal() => Unicode ? "─" : "-";

    private static string CruzSup() => Unicode ? "┬" : "+";

    private static string CruzInf() => Unicode ? "┴" : "+";

    private static string CruzIzq() => Unicode ? "├" : "+";

    private static string CruzDer() => Unicode ? "┤" : "+";

    private static string Cruz() => Unicode ? "┼" : "+";

    /// <summary><c>NO_COLOR</c> desactiva los colores; <c>EUREKA_COLOR</c> los fuerza; sin terminal no hay.</summary>
    private static bool DetectarColor()
    {
        if (Environment.GetEnvironmentVariable("NO_COLOR") is { Length: > 0 })
        {
            return false;
        }
        string? forzado = Environment.GetEnvironmentVariable("EUREKA_COLOR");
        if (!string.IsNullOrWhiteSpace(forzado))
        {
            string valor = forzado.Trim().ToLower(CultureInfo.InvariantCulture);
            if (valor is "1" or "si" or "sí" or "true" or "yes" or "on")
            {
                return true;
            }
            if (valor is "0" or "no" or "false" or "off")
            {
                return false;
            }
        }
        if (string.Equals(Environment.GetEnvironmentVariable("TERM"), "dumb", StringComparison.OrdinalIgnoreCase))
        {
            return false;
        }
        try
        {
            if (Console.IsOutputRedirected)
            {
                return false;
            }
        }
        catch (IOException)
        {
            return false;
        }
        if (OperatingSystem.IsWindows())
        {
            return Environment.GetEnvironmentVariable("WT_SESSION") is not null
                || Environment.GetEnvironmentVariable("ANSICON") is not null
                || Environment.GetEnvironmentVariable("TERM_PROGRAM") is not null
                || Environment.GetEnvironmentVariable("COLORTERM") is not null
                || Environment.GetEnvironmentVariable("CONEMUANSI") is not null
                || Environment.GetEnvironmentVariable("TERM") is not null;
        }
        return true;
    }
}
