using System.Globalization;

namespace ec.edu.monster.vista;

/// <summary>
/// Única capa que lee el teclado y escribe en la consola. Dibuja la interfaz de EurekaBank (identidad compartida S8) a
/// través de <see cref="Consola"/> y <see cref="Marca"/>; las subclases solo piden datos y deciden qué mostrar.
/// Los métodos públicos son <c>virtual</c> para que las pruebas de los controladores los sustituyan con Moq.
/// </summary>
public abstract class VistaBase
{
    /// <summary>
    /// Pide un dato y lo devuelve recortado. Si la entrada se cierra (Ctrl+Z / Ctrl+D o <c>stdin</c> agotado) lanza
    /// <see cref="EndOfStreamException"/>: el bucle principal la trata como fin del programa en lugar de girar
    /// indefinidamente en un menú.
    /// </summary>
    public virtual string Pedir(string etiqueta)
    {
        Console.Write(Consola.Prompt(etiqueta));
        return LeerLinea().Trim();
    }

    /// <summary>Muestra una lista numerada y devuelve el índice elegido (base 0), o -1 si cancela.</summary>
    protected int Elegir(string titulo, IReadOnlyList<string> opciones) =>
        Elegir(titulo, opciones, Textos.Cancelar);

    /// <summary>
    /// Igual que la anterior, pero la opción «0» lleva el texto indicado (p. ej. «Salir» o «Cerrar sesión»).
    /// Devuelve el índice elegido (base 0) o -1 si elige «0». Un título vacío muestra «Opciones».
    /// </summary>
    protected int Elegir(string titulo, IReadOnlyList<string> opciones, string textoCero) =>
        Elegir(titulo, Array.Empty<Consola.Celda>(), opciones, textoCero);

    /// <summary>
    /// Igual que la anterior con una cabecera de presentación dentro del recuadro (marca, integrantes, empleado en
    /// sesión). El recuadro es el menú numerado de la identidad S8.
    /// </summary>
    protected int Elegir(string titulo, IReadOnlyList<Consola.Celda> cabecera, IReadOnlyList<string> opciones,
        string textoCero)
    {
        Consola.Menu(string.IsNullOrWhiteSpace(titulo) ? Textos.Opciones : titulo, cabecera, opciones, textoCero);
        while (true)
        {
            string entrada = Pedir(Textos.Opcion);
            if (int.TryParse(entrada, NumberStyles.Integer, CultureInfo.InvariantCulture, out int n))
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
        Console.Write(Consola.Pausa(Textos.PulseEnter));
        LeerLinea();
    }

    /// <summary>Encabezado de la pantalla: barra indigo y título.</summary>
    public virtual void MostrarTitulo(string titulo) => Consola.Titulo(titulo);

    /// <summary>Portada con el monograma y la identidad del Grupo 8.</summary>
    public virtual void MostrarPortada() => Marca.Portada();

    /// <summary>Línea de contenido con la sangría de la interfaz.</summary>
    public virtual void Mostrar(string mensaje) => Consola.Linea(mensaje);

    /// <summary>Confirmación en verde (por ejemplo, el tema que quedó activo).</summary>
    public virtual void MostrarExito(string mensaje) => Consola.Exito(mensaje);

    /// <summary>Error en rojo, con el prefijo que lo distingue de los mensajes de contenido.</summary>
    public virtual void MostrarError(string mensaje) => Consola.Error(mensaje);

    private static string LeerLinea() =>
        Console.ReadLine() ?? throw new EndOfStreamException("La entrada de la consola se cerró");
}
