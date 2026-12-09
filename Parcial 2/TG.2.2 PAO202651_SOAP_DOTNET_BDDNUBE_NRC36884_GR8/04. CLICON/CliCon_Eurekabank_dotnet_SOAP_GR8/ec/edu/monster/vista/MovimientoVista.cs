using System.Text;

namespace ec.edu.monster.vista;

/// <summary>
/// Consulta de movimientos: pide la cuenta y dibuja la lista como una tabla de texto cuyas columnas se ajustan al
/// contenido. Con la interfaz en color la tabla lleva recuadro, encabezado índigo, la acción destacada como etiqueta
/// verde (ingreso) o roja (salida) y el importe en negrita. Recibe filas de texto ya formateadas por el controlador.
/// </summary>
public class MovimientoVista : VistaBase
{
    public virtual string PedirCodigoCuenta() => Pedir(Textos.CodigoCuenta);

    /// <param name="encabezado">Texto sobre la tabla.</param>
    /// <param name="cantidad">Texto con la cantidad de movimientos.</param>
    /// <param name="columnas">Títulos de las columnas.</param>
    /// <param name="filas">Una fila por movimiento, en el orden en que debe mostrarse.</param>
    /// <param name="columnaDerecha">Índice de la columna que se alinea a la derecha (los importes), o -1.</param>
    public virtual void MostrarMovimientos(string encabezado, string cantidad, string[] columnas,
        IReadOnlyList<string[]> filas, int columnaDerecha)
    {
        if (Consola.Color)
        {
            MostrarTabla(encabezado, cantidad, columnas, filas, columnaDerecha);
            return;
        }

        var anchos = new int[columnas.Length];
        for (int c = 0; c < columnas.Length; c++)
        {
            anchos[c] = columnas[c].Length;
            foreach (string[] fila in filas)
            {
                anchos[c] = Math.Max(anchos[c], (fila[c] ?? "").Length);
            }
        }

        string titulos = Formatear(columnas, anchos, columnaDerecha);
        Mostrar("");
        Mostrar(encabezado);
        Mostrar(cantidad);
        Mostrar("");
        Mostrar(titulos);
        Mostrar(new string('-', titulos.Length));
        foreach (string[] fila in filas)
        {
            Mostrar(Formatear(fila, anchos, columnaDerecha));
        }
        Mostrar("");
    }

    /// <summary>Tabla enmarcada con las columnas ajustadas al contenido y las celdas con su color semántico.</summary>
    private void MostrarTabla(string encabezado, string cantidad, string[] columnas, IReadOnlyList<string[]> filas,
        int columnaDerecha)
    {
        Consola.Titulo(encabezado);
        Consola.Linea(cantidad);
        var celdas = new List<Consola.Celda[]>(filas.Count);
        foreach (string[] fila in filas)
        {
            var celdasFila = new Consola.Celda[columnas.Length];
            for (int c = 0; c < columnas.Length; c++)
            {
                celdasFila[c] = CeldaDe(c < fila.Length ? fila[c] : "", columnas[c]);
            }
            celdas.Add(celdasFila);
        }
        Consola.Tabla(columnas, celdas, columnaDerecha);
    }

    /// <summary>La acción se muestra como etiqueta de color y el importe destacado; el resto, con el color de contenido.</summary>
    private static Consola.Celda CeldaDe(string? valor, string columna)
    {
        string texto = valor ?? "";
        if (Textos.Accion == columna)
        {
            if (string.Equals(texto.Trim(), Textos.AccionIngreso, StringComparison.OrdinalIgnoreCase))
            {
                return Consola.Celda.Con(" " + texto.Trim() + " ", Consola.Codigo(RolColor.Exito));
            }
            if (string.Equals(texto.Trim(), Textos.AccionSalida, StringComparison.OrdinalIgnoreCase))
            {
                return Consola.Celda.Con(" " + texto.Trim() + " ", Consola.Codigo(RolColor.Error));
            }
        }
        if (Textos.Importe == columna)
        {
            return Consola.Celda.Con(texto, Consola.CodigoNegrita(RolColor.Texto));
        }
        return Consola.Celda.De(texto);
    }

    private static string Formatear(string[] celdas, int[] anchos, int columnaDerecha)
    {
        var linea = new StringBuilder();
        for (int c = 0; c < celdas.Length; c++)
        {
            string celda = celdas[c] ?? "";
            linea.Append(c == columnaDerecha ? celda.PadLeft(anchos[c]) : celda.PadRight(anchos[c]));
            if (c < celdas.Length - 1)
            {
                linea.Append("  ");
            }
        }
        return linea.ToString().TrimEnd();
    }
}
