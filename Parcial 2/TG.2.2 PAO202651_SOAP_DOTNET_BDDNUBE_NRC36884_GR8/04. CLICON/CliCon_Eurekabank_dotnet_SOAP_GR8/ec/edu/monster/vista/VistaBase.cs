namespace ec.edu.monster.vista;

/// <summary>
/// Única capa que lee el teclado y escribe en la consola. Dibuja la interfaz de EurekaBank (identidad compartida S8) a
/// través de <see cref="Consola"/> y <see cref="Marca"/> cuando la terminal admite color, y en texto plano cuando no.
/// Las subclases solo piden datos y deciden qué mostrar; los métodos públicos son <c>virtual</c> para que las pruebas
/// de los controladores los sustituyan con Moq.
/// </summary>
public abstract class VistaBase
{
    /// <summary>
    /// Pide un dato y lo devuelve recortado. Si la entrada se cierra (Ctrl+Z / Ctrl+D o <c>stdin</c> agotado) lanza
    /// <see cref="EndOfStreamException"/>: el bucle principal la trata como fin del programa en lugar de girar
    /// indefinidamente en un menú. Con la interfaz en color, escribir <c>/tema</c> cambia entre claro y oscuro y vuelve
    /// a pedir el dato.
    /// </summary>
    public virtual string Pedir(string etiqueta)
    {
        while (true)
        {
            Console.Write(Consola.Color ? Consola.Prompt(etiqueta) : etiqueta + ": ");
            string valor = LeerLinea().Trim();
            if (Consola.Color && valor.Equals("/tema", StringComparison.OrdinalIgnoreCase))
            {
                Consola.CambiarTema();
                Consola.Exito(Marca.TemaActual());
                continue;
            }
            return valor;
        }
    }

    /// <summary>Muestra una lista numerada y devuelve el índice elegido (base 0), o -1 si cancela.</summary>
    protected int Elegir(string titulo, IReadOnlyList<string> opciones) =>
        Elegir(titulo, opciones, Textos.Cancelar);

    /// <summary>
    /// Igual que la anterior, pero la opción «0» lleva el texto indicado (p. ej. «Salir» o «Cerrar sesión»).
    /// Devuelve el índice elegido (base 0) o -1 si elige «0». Un título vacío no se imprime.
    /// </summary>
    protected int Elegir(string titulo, IReadOnlyList<string> opciones, string textoCero) =>
        Elegir(titulo, [], opciones, textoCero);

    /// <summary>
    /// Igual que la anterior, con líneas de cabecera (marca, integrantes) dentro del recuadro del menú
    /// cuando la consola tiene color. En texto plano la cabecera no se imprime.
    /// </summary>
    protected int Elegir(string titulo, IReadOnlyList<Consola.Celda> cabecera, IReadOnlyList<string> opciones,
        string textoCero)
    {
        if (Consola.Color)
        {
            Consola.Menu(titulo.Length > 0 ? titulo : Textos.Opciones, cabecera, opciones, textoCero);
        }
        else if (titulo.Length > 0)
        {
            Console.WriteLine(titulo);
        }
        if (!Consola.Color)
        {
            for (int i = 0; i < opciones.Count; i++)
            {
                Console.WriteLine($"  {i + 1}. {opciones[i]}");
            }
            Console.WriteLine($"  0. {textoCero}");
        }

        while (true)
        {
            string entrada = Pedir(Textos.Opcion);
            if (int.TryParse(entrada, System.Globalization.NumberStyles.Integer,
                    System.Globalization.CultureInfo.InvariantCulture, out int n))
            {
                if (n == 0)
                {
                    return -1;
                }
                if (n >= 1 && n <= opciones.Count)
                {
                    return n - 1;
                }
            }
            MostrarError(Textos.OpcionInvalida);
        }
    }

    /// <summary>Detiene la pantalla hasta que el usuario pulse Enter.</summary>
    public virtual void Pausar()
    {
        Console.Write(Consola.Color ? Consola.Pausa(Textos.PulseEnter) : Textos.PulseEnter);
        LeerLinea();
    }

    /// <summary>Encabezado de la pantalla con su título (en color, la regla índigo del tema).</summary>
    public virtual void MostrarTitulo(string titulo)
    {
        if (Consola.Color)
        {
            Consola.Titulo(titulo);
            return;
        }
        Console.WriteLine();
        Console.WriteLine(titulo);
        Console.WriteLine(new string('-', titulo.Length));
    }

    /// <summary>Portada con el monograma y la identidad del Grupo 8 si tiene contenido.</summary>
    public virtual void MostrarPortada() => Marca.Portada();

    public virtual void Mostrar(string mensaje)
    {
        if (Consola.Color)
        {
            Consola.Linea(mensaje);
            return;
        }
        Console.WriteLine(mensaje);
    }

    /// <summary>Mensaje de error; en color va en rojo y en texto plano con el prefijo <c>[!]</c>.</summary>
    public virtual void MostrarError(string mensaje)
    {
        if (Consola.Color)
        {
            Consola.Error(mensaje);
            return;
        }
        Console.WriteLine("[!] " + mensaje);
    }

    /// <summary>Mensaje de confirmación en verde (solo en la interfaz en color).</summary>
    public virtual void MostrarExito(string mensaje) => Consola.Exito(mensaje);

    private static string LeerLinea() =>
        Console.ReadLine() ?? throw new EndOfStreamException("La entrada de la consola se cerró");
}
